package com.alegado.reader.ui.about

import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.annotation.StringRes
import androidx.lifecycle.lifecycleScope
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import com.alegado.reader.R
import com.alegado.reader.constant.AppConst.appInfo
import com.alegado.reader.constant.AppLog
import com.alegado.reader.help.CrashHandler
import com.alegado.reader.help.config.AppConfig
import com.alegado.reader.help.coroutine.Coroutine
import com.alegado.reader.help.update.AppUpdate
import com.alegado.reader.ui.widget.dialog.TextDialog
import com.alegado.reader.ui.widget.dialog.WaitDialog
import com.alegado.reader.utils.FileDoc
import com.alegado.reader.utils.toastOnUi
import com.alegado.reader.utils.compress.ZipUtils
import com.alegado.reader.utils.createFileIfNotExist
import com.alegado.reader.utils.createFolderIfNotExist
import com.alegado.reader.utils.delete
import com.alegado.reader.utils.externalCache
import com.alegado.reader.utils.find
import com.alegado.reader.utils.list
import com.alegado.reader.utils.openInputStream
import com.alegado.reader.utils.openOutputStream
import com.alegado.reader.utils.openUrl
import com.alegado.reader.utils.sendMail
import com.alegado.reader.utils.sendToClip
import com.alegado.reader.utils.showDialogFragment
import kotlinx.coroutines.delay
import splitties.init.appCtx
import java.io.File

class AboutFragment : PreferenceFragmentCompat() {

    private val waitDialog by lazy {
        WaitDialog(requireContext())
    }

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        addPreferencesFromResource(R.xml.about)
        findPreference<Preference>("update_log")?.summary =
            "${getString(R.string.version)} ${appInfo.versionName}"
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        listView.overScrollMode = View.OVER_SCROLL_NEVER
        // 长按复制链接 / 邮箱，点击分别打开浏览器与邮件客户端
        (findPreference<Preference>("github_releases") as? com.alegado.reader.lib.prefs.Preference)?.onLongClick {
            requireContext().sendToClip(getString(R.string.official_releases_url))
            true
        }
        (findPreference<Preference>("mail") as? com.alegado.reader.lib.prefs.Preference)?.onLongClick {
            requireContext().sendToClip(getString(R.string.email))
            true
        }
    }

    override fun onPreferenceTreeClick(preference: Preference): Boolean {
        when (preference.key) {
            "github_releases" -> openUrl(R.string.official_releases_url)
            "contributors" -> openUrl(R.string.contributors_url)
            "update_log" -> showMdFile(getString(R.string.update_log), "updateLog.md")
            "check_update" -> checkUpdate()
            "mail" -> requireContext().sendMail(getString(R.string.email))
            "license" -> showMdFile(getString(R.string.license), "LICENSE.md")
            "disclaimer" -> showMdFile(getString(R.string.disclaimer), "disclaimer.md")
            "privacyPolicy" -> showMdFile(getString(R.string.privacy_policy), "privacyPolicy.md")
            // 复制项目发布页地址，避免复制占位文本
            "gzGzh" -> requireContext().sendToClip(getString(R.string.official_releases_url))
            "crashLog" -> showDialogFragment<CrashLogsDialog>()
            "saveLog" -> saveLog()
            "createHeapDump" -> createHeapDump()
        }
        return super.onPreferenceTreeClick(preference)
    }

    @Suppress("SameParameterValue")
    private fun openUrl(@StringRes addressID: Int) {
        requireContext().openUrl(getString(addressID))
    }

    /**
     * 显示md文件
     */
    private fun showMdFile(title: String, fileName: String) {
        val mdText = String(requireContext().assets.open(fileName).readBytes())
        showDialogFragment(TextDialog(title, mdText, TextDialog.Mode.MD))
    }

    /**
     * 检测更新
     */
    private fun checkUpdate() {
        waitDialog.show()
        AppUpdate.gitHubUpdate.run {
            check(viewLifecycleOwner.lifecycleScope)
                .onSuccess {
                    showDialogFragment(
                        UpdateDialog(it)
                    )
                }.onError {
                    appCtx.toastOnUi("${getString(R.string.check_update)}\n${it.localizedMessage}")
                }.onFinally {
                    waitDialog.dismiss()
                }
        }
    }


    private fun saveLog() {
        Coroutine.async {
            val backupPath = AppConfig.backupPath ?: let {
                appCtx.toastOnUi(R.string.about_no_backup_dir)
                return@async
            }
            if (!AppConfig.recordLog) {
                appCtx.toastOnUi(R.string.about_log_disabled)
                delay(3000)
            }
            val doc = FileDoc.fromUri(Uri.parse(backupPath), true)
            copyLogs(doc)
            copyHeapDump(doc)
            appCtx.toastOnUi(R.string.about_saved_to_backup)
        }.onError {
            AppLog.put("保存日志出错\n${it.localizedMessage}", it, true)
        }
    }

    private fun createHeapDump() {
        Coroutine.async {
            val backupPath = AppConfig.backupPath ?: let {
                appCtx.toastOnUi(R.string.about_no_backup_dir)
                return@async
            }
            if (!AppConfig.recordHeapDump) {
                appCtx.toastOnUi(R.string.about_heap_disabled)
                delay(3000)
            }
            appCtx.toastOnUi(R.string.about_heap_start)
            System.gc()
            CrashHandler.doHeapDump(true)
            val doc = FileDoc.fromUri(Uri.parse(backupPath), true)
            if (!copyHeapDump(doc)) {
                appCtx.toastOnUi(R.string.about_heap_not_found)
            } else {
                appCtx.toastOnUi(R.string.about_saved_to_backup)
            }
        }.onError {
            AppLog.put("保存堆转储失败\n${it.localizedMessage}", it)
        }
    }

    private fun copyLogs(doc: FileDoc) {
        val cacheDir = appCtx.externalCache
        val logFiles = File(cacheDir, "logs")
        val crashFiles = File(cacheDir, "crash")
        val logcatFile = File(cacheDir, "logcat.txt")

        dumpLogcat(logcatFile)

        val zipFile = File(cacheDir, "logs.zip")
        ZipUtils.zipFiles(arrayListOf(logFiles, crashFiles, logcatFile), zipFile)

        doc.find("logs.zip")?.delete()

        zipFile.inputStream().use { input ->
            doc.createFileIfNotExist("logs.zip").openOutputStream().getOrNull()
                ?.use {
                    input.copyTo(it)
                }
        }
        zipFile.delete()
    }

    private fun copyHeapDump(doc: FileDoc): Boolean {
        val heapFile = FileDoc.fromFile(File(appCtx.externalCache, "heapDump")).list()
            ?.firstOrNull() ?: return false
        doc.find("heapDump")?.delete()
        val heapDumpDoc = doc.createFolderIfNotExist("heapDump")
        heapFile.openInputStream().getOrNull()?.use { input ->
            heapDumpDoc.createFileIfNotExist(heapFile.name).openOutputStream().getOrNull()
                ?.use {
                    input.copyTo(it)
                }
        }
        return true
    }

    private fun dumpLogcat(file: File) {
        try {
            val process = Runtime.getRuntime().exec("logcat -d")
            file.outputStream().use {
                process.inputStream.copyTo(it)
            }
        } catch (e: Exception) {
            AppLog.put("保存Logcat失败\n$e", e)
        }
    }

}