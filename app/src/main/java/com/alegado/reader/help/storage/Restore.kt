package com.alegado.reader.help.storage

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.room.withTransaction
import com.alegado.reader.BuildConfig
import com.alegado.reader.R
import com.alegado.reader.constant.AppConst.androidId
import com.alegado.reader.constant.AppLog
import com.alegado.reader.constant.PreferKey
import com.alegado.reader.data.appDb
import com.alegado.reader.data.entities.Book
import com.alegado.reader.data.entities.BookGroup
import com.alegado.reader.data.entities.BookSource
import com.alegado.reader.data.entities.Bookmark
import com.alegado.reader.data.entities.DictRule
import com.alegado.reader.data.entities.HttpTTS
import com.alegado.reader.data.entities.KeyboardAssist
import com.alegado.reader.data.entities.ReadDailyRecord
import com.alegado.reader.data.entities.ReadNote
import com.alegado.reader.data.entities.ReadRecord
import com.alegado.reader.data.entities.ReplaceRule
import com.alegado.reader.data.entities.RssSource
import com.alegado.reader.data.entities.RssStar
import com.alegado.reader.data.entities.RuleSub
import com.alegado.reader.data.entities.SearchKeyword
import com.alegado.reader.data.entities.Server
import com.alegado.reader.data.entities.TxtTocRule
import com.alegado.reader.help.DirectLinkUpload
import com.alegado.reader.help.LauncherIconHelp
import com.alegado.reader.help.book.isLocal
import com.alegado.reader.help.book.upType
import com.alegado.reader.help.config.LocalConfig
import com.alegado.reader.help.config.ReadBookConfig
import com.alegado.reader.help.config.ThemeConfig
import com.alegado.reader.model.BookCover
import com.alegado.reader.model.VideoPlay.VIDEO_PREF_NAME
import com.alegado.reader.model.localBook.LocalBook
import com.alegado.reader.utils.ACache
import com.alegado.reader.utils.FileUtils
import com.alegado.reader.utils.GSON
import com.alegado.reader.utils.LogUtils
import com.alegado.reader.utils.compress.ZipUtils
import com.alegado.reader.utils.defaultSharedPreferences
import com.alegado.reader.utils.fromJsonArray
import com.alegado.reader.utils.getPrefBoolean
import com.alegado.reader.utils.getPrefInt
import com.alegado.reader.utils.getPrefString
import com.alegado.reader.utils.getSharedPreferences
import com.alegado.reader.utils.isContentScheme
import com.alegado.reader.utils.isJsonArray
import com.alegado.reader.utils.openInputStream
import com.alegado.reader.utils.toastOnUi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.Dispatchers.Main
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import splitties.init.appCtx
import java.io.File
import java.io.FileInputStream

/**
 * 恢复
 */
object Restore {

    private val mutex = Mutex()

    private const val TAG = "Restore"

    data class RestoreResult(
        val success: Boolean,
        val failedFiles: List<String> = emptyList(),
        val error: String? = null
    )

    /**
     * 预览时已解压好的目录,确认恢复后直接复用,避免重复解压大备份包
     */
    @Volatile
    private var preparedPath: String? = null

    suspend fun restore(context: Context, uri: Uri): RestoreResult {
        LogUtils.d(TAG, "开始恢复备份 uri:$uri")
        val prepared = preparedPath?.takeIf { File(it).isDirectory }
        val path: String
        if (prepared != null) {
            path = prepared
        } else {
            val unzip = kotlin.runCatching {
                FileUtils.delete(Backup.backupPath)
                if (uri.isContentScheme()) {
                    DocumentFile.fromSingleUri(context, uri)!!.openInputStream()!!.use {
                        ZipUtils.unZipToPath(it, Backup.backupPath)
                    }
                } else {
                    ZipUtils.unZipToPath(File(uri.path!!), Backup.backupPath)
                }
            }
            if (unzip.isFailure) {
                val e = unzip.exceptionOrNull()
                if (e is CancellationException) throw e
                //清理可能已解压一半的临时目录，避免占用空间
                FileUtils.delete(Backup.backupPath)
                AppLog.put("复制解压文件出错\n${e?.localizedMessage}", e)
                appCtx.toastOnUi(
                    appCtx.getString(R.string.restore_failed, e?.localizedMessage.orEmpty())
                )
                return RestoreResult(false, error = e?.localizedMessage)
            }
            path = Backup.backupPath
        }
        return try {
            restorePath(path)
        } finally {
            FileUtils.delete(Backup.backupPath)
            if (prepared != null) {
                FileUtils.delete(prepared)
                preparedPath = null
            }
        }
    }

    suspend fun restoreLocked(path: String): RestoreResult = mutex.withLock {
        restorePath(path)
    }

    private suspend fun restorePath(path: String): RestoreResult {
        val failedFiles = ArrayList<String>()
        try {
            restoreInternal(path, failedFiles)
        } catch (e: Throwable) {
            if (e is CancellationException) throw e
            AppLog.put("恢复备份出错\n${e.localizedMessage}", e)
            appCtx.toastOnUi(appCtx.getString(R.string.restore_failed, e.localizedMessage.orEmpty()))
            return RestoreResult(false, failedFiles, e.localizedMessage)
        }
        LocalConfig.lastBackup = System.currentTimeMillis()
        if (failedFiles.isEmpty()) {
            appCtx.toastOnUi(R.string.restore_success)
        } else {
            appCtx.toastOnUi(
                appCtx.getString(
                    R.string.restore_partial_failed,
                    failedFiles.size,
                    failedFiles.joinToString(", ")
                )
            )
        }
        return RestoreResult(true, failedFiles)
    }

    data class RestorePreview(
        val bookCount: Int,
        val bookSourceCount: Int,
        val bookmarkCount: Int,
        val replaceRuleCount: Int,
        val readRecordCount: Int,
        val noteCount: Int
    )

    /**
     * 恢复前预览:解压到临时目录并统计各类数据条数,不写入任何用户数据。
     * 解压目录会保留到 restore() 复用,下一次预览时自动清理覆盖。
     */
    suspend fun preview(context: Context, uri: Uri): RestorePreview? = withContext(IO) {
        preparedPath = null
        val previewPath = File(appCtx.cacheDir, "restore_preview").apply {
            deleteRecursively()
            mkdirs()
        }
        val unzipResult = runCatching {
            if (uri.isContentScheme()) {
                DocumentFile.fromSingleUri(context, uri)!!.openInputStream()!!.use {
                    ZipUtils.unZipToPath(it, previewPath.absolutePath)
                }
            } else {
                ZipUtils.unZipToPath(File(uri.path!!), previewPath.absolutePath)
            }
        }
        if (unzipResult.isFailure) {
            previewPath.deleteRecursively()
            return@withContext null
        }
        fun count(name: String): Int {
            val file = File(previewPath, name)
            if (!file.exists()) return 0
            return runCatching { GSON.fromJsonArray<Any>(file.readText()).getOrThrow().size }.getOrDefault(0)
        }
        val preview = RestorePreview(
            bookCount = count("bookshelf.json"),
            bookSourceCount = count("bookSource.json"),
            bookmarkCount = count("bookmark.json"),
            replaceRuleCount = count("replaceRule.json"),
            readRecordCount = count("readRecord.json"),
            noteCount = count("readNote.json")
        )
        preparedPath = previewPath.absolutePath
        preview
    }

    private suspend fun restoreInternal(path: String, failedFiles: MutableList<String>) {
        val aes = BackupAES()
        appDb.withTransaction {
        fileToListT<Book>(path, "bookshelf.json", failedFiles)?.let {
            it.forEach { book ->
                book.upType()
            }
            it.filter { book -> book.isLocal }
                .forEach { book ->
                    book.coverUrl = LocalBook.getCoverPath(book)
                }
            val newBooks = arrayListOf<Book>()
            val ignoreLocalBook = BackupConfig.ignoreLocalBook
            it.forEach { book ->
                if (ignoreLocalBook && book.isLocal) {
                    return@forEach
                }
                if (appDb.bookDao.has(book.bookUrl)) {
                    try {
                        appDb.bookDao.update(book)
                    } catch (_: SQLiteConstraintException) {
                        appDb.bookDao.insert(book)
                    }
                } else {
                    newBooks.add(book)
                }
            }
            appDb.bookDao.insert(*newBooks.toTypedArray())
        }
        fileToListT<Bookmark>(path, "bookmark.json", failedFiles)?.let {
            appDb.bookmarkDao.insert(*it.toTypedArray())
        }
        fileToListT<BookGroup>(path, "bookGroup.json", failedFiles)?.let {
            appDb.bookGroupDao.insert(*it.toTypedArray())
        }
        val bookSourceList = fileToListT<BookSource>(path, "bookSource.json", failedFiles)
        if (bookSourceList != null) {
            appDb.bookSourceDao.insert(*bookSourceList.toTypedArray())
        } else {
            val bookSourceFile = File(path, "bookSource.json")
            if (bookSourceFile.exists()) {
                //兼容旧版备份格式：解析失败只标记该文件失败，不能中断整个恢复事务
                runCatching {
                    ImportOldData.importOldSource(bookSourceFile.readText())
                }.onSuccess { count ->
                    if (count > 0) failedFiles.remove("bookSource.json")
                }.onFailure {
                    AppLog.put("导入旧版书源备份出错\n${it.localizedMessage}", it)
                }
            }
        }
        fileToListT<RssSource>(path, "rssSources.json", failedFiles)?.let {
            appDb.rssSourceDao.insert(*it.toTypedArray())
        }
        fileToListT<RssStar>(path, "rssStar.json", failedFiles)?.let {
            appDb.rssStarDao.insert(*it.toTypedArray())
        }
        fileToListT<ReplaceRule>(path, "replaceRule.json", failedFiles)?.let {
            appDb.replaceRuleDao.insert(*it.toTypedArray())
        }
        fileToListT<SearchKeyword>(path, "searchHistory.json", failedFiles)?.let {
            appDb.searchKeywordDao.insert(*it.toTypedArray())
        }
        fileToListT<RuleSub>(path, "sourceSub.json", failedFiles)?.let {
            appDb.ruleSubDao.insert(*it.toTypedArray())
        }
        fileToListT<TxtTocRule>(path, "txtTocRule.json", failedFiles)?.let {
            appDb.txtTocRuleDao.insert(*it.toTypedArray())
        }
        fileToListT<HttpTTS>(path, "httpTTS.json", failedFiles)?.let {
            appDb.httpTTSDao.insert(*it.toTypedArray())
        }
        fileToListT<DictRule>(path, "dictRule.json", failedFiles)?.let {
            appDb.dictRuleDao.insert(*it.toTypedArray())
        }
        fileToListT<KeyboardAssist>(path, "keyboardAssists.json", failedFiles)?.let {
            appDb.keyboardAssistsDao.deleteAll() //先删除所有,保证和备份数据一样
            appDb.keyboardAssistsDao.insert(*it.toTypedArray())
        }
        fileToListT<ReadRecord>(path, "readRecord.json", failedFiles)?.let {
            it.forEach { readRecord ->
                //判断是不是本机记录
                if (readRecord.deviceId != androidId) {
                    appDb.readRecordDao.insert(readRecord)
                } else {
                    val time = appDb.readRecordDao
                        .getReadTime(readRecord.deviceId, readRecord.bookName)
                    if (time == null || time < readRecord.readTime) {
                        appDb.readRecordDao.insert(readRecord)
                    }
                }
            }
        }
        fileToListT<ReadDailyRecord>(path, "readDailyRecord.json", failedFiles)?.let {
            it.forEach { record -> appDb.readDailyRecordDao.insert(record) }
        }
        fileToListT<ReadNote>(path, "readNote.json", failedFiles)?.let {
            it.forEach { note ->
                //按原主键 REPLACE 写入，避免同一设备重复恢复时笔记翻倍
                appDb.readNoteDao.insert(note)
            }
        }
        File(path, "servers.json").takeIf {
            it.exists()
        }?.runCatching {
            var json = readText()
            if (!json.isJsonArray()) {
                json = aes.decryptStr(json)
            }
            GSON.fromJsonArray<Server>(json).getOrNull()?.let {
                appDb.serverDao.insert(*it.toTypedArray())
            }
        }?.onFailure {
            failedFiles.add("servers.json")
            AppLog.put("恢复服务器配置出错\n${it.localizedMessage}", it)
        }
        }
        File(path, DirectLinkUpload.ruleFileName).takeIf {
            it.exists()
        }?.runCatching {
            val json = readText()
            ACache.get(cacheDir = false).put(DirectLinkUpload.ruleFileName, json)
        }?.onFailure {
            AppLog.put("恢复直链上传出错\n${it.localizedMessage}", it)
        }
        //恢复主题配置
        File(path, ThemeConfig.configFileName).takeIf {
            it.exists()
        }?.runCatching {
            FileUtils.delete(ThemeConfig.configFilePath)
            copyTo(File(ThemeConfig.configFilePath))
            ThemeConfig.upConfig()
        }?.onFailure {
            AppLog.put("恢复主题出错\n${it.localizedMessage}", it)
        }
        File(path, BookCover.configFileName).takeIf {
            it.exists()
        }?.runCatching {
            val json = readText()
            BookCover.saveCoverRule(json)
        }?.onFailure {
            AppLog.put("恢复封面规则出错\n${it.localizedMessage}", it)
        }
        if (!BackupConfig.ignoreReadConfig) {
            //恢复阅读界面配置
            File(path, ReadBookConfig.configFileName).takeIf {
                it.exists()
            }?.runCatching {
                FileUtils.delete(ReadBookConfig.configFilePath)
                copyTo(File(ReadBookConfig.configFilePath))
                ReadBookConfig.initConfigs()
            }?.onFailure {
                AppLog.put("恢复阅读界面出错\n${it.localizedMessage}", it)
            }
            File(path, ReadBookConfig.shareConfigFileName).takeIf {
                it.exists()
            }?.runCatching {
                FileUtils.delete(ReadBookConfig.shareConfigFilePath)
                copyTo(File(ReadBookConfig.shareConfigFilePath))
                ReadBookConfig.initShareConfig()
            }?.onFailure {
                AppLog.put("恢复阅读界面出错\n${it.localizedMessage}", it)
            }
        }
        //AppWebDav.downBgs()
        appCtx.getSharedPreferences(path, "config")?.all?.let { map ->
            val edit = appCtx.defaultSharedPreferences.edit()

            map.forEach { (key, value) ->
                if (BackupConfig.keyIsNotIgnore(key)) {
                    when (key) {
                        PreferKey.webDavPassword -> {
                            kotlin.runCatching {
                                aes.decryptStr(value.toString())
                            }.getOrNull()?.let {
                                edit.putString(key, it)
                            } ?: let {
                                if (appCtx.getPrefString(PreferKey.webDavPassword)
                                        .isNullOrBlank()
                                ) {
                                    edit.putString(key, value.toString())
                                }
                            }
                        }

                        else -> when (value) {
                            is Int -> edit.putInt(key, value)
                            is Boolean -> edit.putBoolean(key, value)
                            is Long -> edit.putLong(key, value)
                            is Float -> edit.putFloat(key, value)
                            is String -> edit.putString(key, value)
                        }
                    }
                }
            }
            edit.apply()
        }
        appCtx.getSharedPreferences(path, "videoConfig")?.all?.let { map ->
            appCtx.getSharedPreferences(VIDEO_PREF_NAME, Context.MODE_PRIVATE).edit().apply {
                map.forEach { (key, value) ->
                    when (value) {
                        is Int -> putInt(key, value)
                        is Boolean -> putBoolean(key, value)
                        is Long -> putLong(key, value)
                        is Float -> putFloat(key, value)
                        is String -> putString(key, value)
                    }
                }
                apply()
            }
        }
        ReadBookConfig.apply {
            comicStyleSelect = appCtx.getPrefInt(PreferKey.comicStyleSelect)
            readStyleSelect = appCtx.getPrefInt(PreferKey.readStyleSelect)
            shareLayout = appCtx.getPrefBoolean(PreferKey.shareLayout)
            hideStatusBar = appCtx.getPrefBoolean(PreferKey.hideStatusBar)
            hideNavigationBar = appCtx.getPrefBoolean(PreferKey.hideNavigationBar)
            autoReadSpeed = appCtx.getPrefInt(PreferKey.autoReadSpeed, 46)
        }
        withContext(Main) {
            delay(100)
            if (!BuildConfig.DEBUG) {
                LauncherIconHelp.changeIcon(appCtx.getPrefString(PreferKey.launcherIcon))
            }
            ThemeConfig.applyDayNight(appCtx)
        }
    }

    private inline fun <reified T> fileToListT(
        path: String,
        fileName: String,
        failedFiles: MutableList<String>
    ): List<T>? {
        try {
            val file = File(path, fileName)
            if (file.exists()) {
                LogUtils.d(TAG, "阅读恢复备份 $fileName 文件大小 ${file.length()}")
                FileInputStream(file).use {
                    return GSON.fromJsonArray<T>(it).getOrThrow().also { list ->
                        LogUtils.d(TAG, "阅读恢复备份 $fileName 列表大小 ${list.size}")
                    }
                }
            } else {
                LogUtils.d(TAG, "阅读恢复备份 $fileName 文件不存在")
            }
        } catch (e: Exception) {
            AppLog.put("$fileName\n读取解析出错\n${e.localizedMessage}", e)
            failedFiles.add(fileName)
        }
        return null
    }

}