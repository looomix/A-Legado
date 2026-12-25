package com.alegado.reader.help.storage

import android.content.Context
import android.net.Uri
import androidx.core.net.toUri
import androidx.documentfile.provider.DocumentFile
import com.alegado.reader.constant.AppLog
import com.alegado.reader.constant.PreferKey
import com.alegado.reader.data.appDb
import com.alegado.reader.exception.NoStackTraceException
import com.alegado.reader.help.AppWebDav
import com.alegado.reader.help.DirectLinkUpload
import com.alegado.reader.help.config.AppConfig
import com.alegado.reader.help.config.LocalConfig
import com.alegado.reader.help.config.ReadBookConfig
import com.alegado.reader.help.config.ThemeConfig
import com.alegado.reader.help.coroutine.Coroutine
import com.alegado.reader.model.BookCover
import com.alegado.reader.utils.FileUtils
import com.alegado.reader.utils.GSON
import com.alegado.reader.utils.LogUtils
import com.alegado.reader.utils.compress.ZipUtils
import com.alegado.reader.utils.createFolderIfNotExist
import com.alegado.reader.utils.defaultSharedPreferences
import com.alegado.reader.utils.externalFiles
import com.alegado.reader.utils.getFile
import com.alegado.reader.utils.getSharedPreferences
import com.alegado.reader.utils.isContentScheme
import com.alegado.reader.utils.normalizeFileName
import com.alegado.reader.utils.openOutputStream
import com.alegado.reader.utils.outputStream
import com.alegado.reader.utils.writeToOutputStream
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import splitties.init.appCtx
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import androidx.core.content.edit
import com.alegado.reader.model.VideoPlay.VIDEO_PREF_NAME
import kotlinx.coroutines.CancellationException

/**
 * 备份
 */
object Backup {

    val backupPath: String by lazy {
        appCtx.filesDir.getFile("backup").createFolderIfNotExist().absolutePath
    }
    val zipFilePath = "${appCtx.externalFiles.absolutePath}${File.separator}tmp_backup.zip"

    private const val TAG = "Backup"

    private val mutex = Mutex()

    private val backupFileNames by lazy {
        arrayOf(
            "bookshelf.json",
            "bookmark.json",
            "bookGroup.json",
            "bookSource.json",
            "rssSources.json",
            "rssStar.json",
            "replaceRule.json",
            "readRecord.json",
            "readDailyRecord.json",
            "readNote.json",
            "searchHistory.json",
            "sourceSub.json",
            "txtTocRule.json",
            "httpTTS.json",
            "keyboardAssists.json",
            "dictRule.json",
            "servers.json",
            DirectLinkUpload.ruleFileName,
            ReadBookConfig.configFileName,
            ReadBookConfig.shareConfigFileName,
            ThemeConfig.configFileName,
            BookCover.configFileName,
            "config.xml",
            "videoConfig.xml"
        )
    }

    private fun getNowZipFileName(): String {
        val backupDate = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            .format(Date(System.currentTimeMillis()))
        val deviceName = AppConfig.webDavDeviceName
        return if (deviceName?.isNotBlank() == true) {
            "backup${backupDate}-${deviceName}.zip"
        } else {
            "backup${backupDate}.zip"
        }.normalizeFileName()
    }

    private fun shouldBackup(): Boolean {
        val lastBackup = LocalConfig.lastBackup
        return lastBackup + TimeUnit.DAYS.toMillis(1) < System.currentTimeMillis()
    }

    fun autoBack(context: Context) {
        if (shouldBackup()) {
            Coroutine.async {
                mutex.withLock {
                    if (shouldBackup()) {
                        val backupZipFileName = getNowZipFileName()
                        if (!AppWebDav.hasBackUp(backupZipFileName)) {
                            backup(context, AppConfig.backupPath)
                        } else {
                            LocalConfig.lastBackup = System.currentTimeMillis()
                        }
                    }
                }
            }.onError {
                if (it is CancellationException) return@onError
                AppLog.put("自动备份失败\n${it.localizedMessage}")
                LocalConfig.markBackupFailed(it.localizedMessage ?: it.javaClass.simpleName)
            }
        }
    }

    suspend fun backupLocked(context: Context, path: String?) {
        mutex.withLock {
            withContext(IO) {
                try {
                    backup(context, path)
                } catch (e: CancellationException) {
                    //用户主动取消不算备份失败
                    throw e
                } catch (e: Throwable) {
                    LocalConfig.markBackupFailed(e.localizedMessage ?: e.javaClass.simpleName)
                    throw e
                }
            }
        }
    }

    private suspend fun backup(context: Context, path: String?) {
        LogUtils.d(TAG, "开始备份 path:$path")
        val aes = BackupAES()
        FileUtils.delete(backupPath)
        writeListToJson(appDb.bookDao.all, "bookshelf.json", backupPath)
        writeListToJson(appDb.bookmarkDao.all, "bookmark.json", backupPath)
        writeListToJson(appDb.bookGroupDao.all, "bookGroup.json", backupPath)
        writeListToJson(appDb.bookSourceDao.all, "bookSource.json", backupPath)
        writeListToJson(appDb.rssSourceDao.all, "rssSources.json", backupPath)
        writeListToJson(appDb.rssStarDao.all, "rssStar.json", backupPath)
        writeListToJson(appDb.replaceRuleDao.all, "replaceRule.json", backupPath)
        writeListToJson(appDb.readRecordDao.all, "readRecord.json", backupPath)
        writeListToJson(appDb.readDailyRecordDao.all(), "readDailyRecord.json", backupPath)
        writeListToJson(appDb.readNoteDao.all(), "readNote.json", backupPath)
        writeListToJson(appDb.searchKeywordDao.all, "searchHistory.json", backupPath)
        writeListToJson(appDb.ruleSubDao.all, "sourceSub.json", backupPath)
        writeListToJson(appDb.txtTocRuleDao.all, "txtTocRule.json", backupPath)
        writeListToJson(appDb.httpTTSDao.all, "httpTTS.json", backupPath)
        writeListToJson(appDb.keyboardAssistsDao.all, "keyboardAssists.json", backupPath)
        writeListToJson(appDb.dictRuleDao.all, "dictRule.json", backupPath)
        GSON.toJson(appDb.serverDao.all).let { json ->
            aes.runCatching {
                encryptBase64(json)
            }.getOrDefault(json).let {
                FileUtils.createFileIfNotExist(backupPath + File.separator + "servers.json")
                    .writeText(it)
            }
        }
        currentCoroutineContext().ensureActive()
        GSON.toJson(ReadBookConfig.configList).let {
            FileUtils.createFileIfNotExist(backupPath + File.separator + ReadBookConfig.configFileName)
                .writeText(it)
        }
        GSON.toJson(ReadBookConfig.shareConfig).let {
            FileUtils.createFileIfNotExist(backupPath + File.separator + ReadBookConfig.shareConfigFileName)
                .writeText(it)
        }
        GSON.toJson(ThemeConfig.configList).let {
            FileUtils.createFileIfNotExist(backupPath + File.separator + ThemeConfig.configFileName)
                .writeText(it)
        }
        DirectLinkUpload.getConfig()?.let {
            FileUtils.createFileIfNotExist(backupPath + File.separator + DirectLinkUpload.ruleFileName)
                .writeText(GSON.toJson(it))
        }
        BookCover.getConfig()?.let {
            FileUtils.createFileIfNotExist(backupPath + File.separator + BookCover.configFileName)
                .writeText(GSON.toJson(it))
        }
        currentCoroutineContext().ensureActive()
        appCtx.getSharedPreferences(backupPath, "config")?.let { sp ->
            val edit = sp.edit()
            appCtx.defaultSharedPreferences.all.forEach { (key, value) ->
                if (BackupConfig.keyIsNotIgnore(key)) {
                    when (key) {
                        PreferKey.webDavPassword -> {
                            edit.putString(key, aes.runCatching {
                                encryptBase64(value.toString())
                            }.getOrDefault(value.toString()))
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
            edit.commit()
        }
        currentCoroutineContext().ensureActive()
        appCtx.getSharedPreferences(backupPath, "videoConfig")?.let { sp ->
            sp.edit(commit = true) {
                appCtx.getSharedPreferences(VIDEO_PREF_NAME, Context.MODE_PRIVATE).all.forEach { (key, value) ->
                    when (value) {
                        is Int -> putInt(key, value)
                        is Boolean -> putBoolean(key, value)
                        is Long -> putLong(key, value)
                        is Float -> putFloat(key, value)
                        is String -> putString(key, value)
                    }
                }
            }
        }
        currentCoroutineContext().ensureActive()
        val zipFileName = getNowZipFileName()
        // 空列表不会写入文件，仅打包实际存在的文件，避免 zip 因缺少条目失败
        val paths = backupFileNames
            .map { backupPath + File.separator + it }
            .filter { File(it).exists() }
        FileUtils.delete(zipFilePath)
        FileUtils.delete(zipFilePath.replace("tmp_", ""))
        val backupFileName = if (AppConfig.onlyLatestBackup) {
            "backup.zip"
        } else {
            zipFileName
        }
        // 原子写入：先写临时文件，校验成功后再重命名为正式备份包，避免中途失败留下损坏的 zip
        val tmpZipPath = "$zipFilePath.tmp"
        FileUtils.delete(tmpZipPath)
        val zipSuccess = ZipUtils.zipFiles(paths, tmpZipPath) &&
            File(tmpZipPath).let { it.exists() && it.length() > 0 }
        if (!zipSuccess) {
            FileUtils.delete(tmpZipPath)
            FileUtils.delete(backupPath)
            throw NoStackTraceException("打包备份文件失败")
        }
        FileUtils.delete(zipFilePath)
        if (!File(tmpZipPath).renameTo(File(zipFilePath))) {
            FileUtils.delete(zipFilePath)
            FileInputStream(tmpZipPath).use { input ->
                FileOutputStream(zipFilePath).use { output -> input.copyTo(output) }
            }
        }
        FileUtils.delete(tmpZipPath)
        when {
            path.isNullOrBlank() -> {
                copyBackup(context.getExternalFilesDir(null)!!, backupFileName)
            }

            path.isContentScheme() -> {
                copyBackup(context, path.toUri(), backupFileName)
            }

            else -> {
                copyBackup(File(path), backupFileName)
            }
        }
        try {
            AppWebDav.backUpWebDav(zipFileName)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            //WebDAV 上传失败必须让本次备份判定为失败，不能静默记为成功
            AppLog.put("上传备份至webdav失败\n$e", e)
            FileUtils.delete(backupPath)
            FileUtils.delete(zipFilePath)
            throw e
        }
        FileUtils.delete(tmpZipPath)
        FileUtils.delete(backupPath)
        FileUtils.delete(zipFilePath)
        currentCoroutineContext().ensureActive()
        ReadBookConfig.getAllPicBgStr().map {
            if (it.contains(File.separator)) {
                File(it)
            } else {
                appCtx.externalFiles.getFile("bg", it)
            }
        }.let {
            AppWebDav.upBgs(it.toTypedArray())
        }
        LocalConfig.markBackupSuccess()
    }

    private suspend fun writeListToJson(list: List<Any>, fileName: String, path: String) {
        currentCoroutineContext().ensureActive()
        withContext(IO) {
            if (list.isNotEmpty()) {
                LogUtils.d(TAG, "阅读备份 $fileName 列表大小 ${list.size}")
                val file = FileUtils.createFileIfNotExist(path + File.separator + fileName)
                file.outputStream().buffered().use {
                    GSON.writeToOutputStream(it, list)
                }
                LogUtils.d(TAG, "阅读备份 $fileName 写入大小 ${file.length()}")
            } else {
                LogUtils.d(TAG, "阅读备份 $fileName 列表为空")
            }
        }
    }

    @Throws(Exception::class)
    @Suppress("SameParameterValue")
    private fun copyBackup(context: Context, uri: Uri, fileName: String) {
        val treeDoc = DocumentFile.fromTreeUri(context, uri)!!
        treeDoc.findFile(fileName)?.delete()
        val fileDoc = treeDoc.createFile("", fileName)
            ?: throw NoStackTraceException("创建文件失败")
        val outputS = fileDoc.openOutputStream()
            ?: throw NoStackTraceException("打开OutputStream失败")
        outputS.use {
            FileInputStream(zipFilePath).use { inputS ->
                inputS.copyTo(outputS)
            }
        }
    }

    @Throws(Exception::class)
    @Suppress("SameParameterValue")
    private fun copyBackup(rootFile: File, fileName: String) {
        val file = FileUtils.createFileIfNotExist(rootFile, fileName)
        val tmpFile = File(rootFile, "$fileName.tmp")
        try {
            FileInputStream(File(zipFilePath)).use { inputS ->
                FileOutputStream(tmpFile).use { outputS ->
                    inputS.copyTo(outputS)
                    outputS.fd.sync()
                }
            }
            if (tmpFile.length() <= 0L) throw NoStackTraceException("备份文件写入为空")
            // 同目录 rename 是原子操作，失败时保留旧备份不受影响
            if (!tmpFile.renameTo(file)) {
                FileUtils.delete(file)
                if (!tmpFile.renameTo(file)) {
                    tmpFile.copyTo(file, overwrite = true)
                    tmpFile.delete()
                }
            }
        } finally {
            if (tmpFile.exists()) tmpFile.delete()
        }
    }

    fun clearCache() {
        FileUtils.delete(backupPath)
        FileUtils.delete(zipFilePath)
    }
}
