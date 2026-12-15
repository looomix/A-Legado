package com.alegado.reader.help

import android.content.Context
import android.os.Build
import com.alegado.reader.BuildConfig
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * 诊断包导出:把崩溃日志与环境信息打包成一个 zip,方便离线反馈问题。
 * 只包含日志与设备/版本信息,不涉及书源内容、书架数据与账号信息。
 */
object DiagnosticsExport {

    private const val TIMESTAMP_PATTERN = "yyyyMMdd-HHmmss"

    suspend fun export(context: Context): File? = withContext(IO) {
        val cacheDir = context.externalCacheDir ?: context.cacheDir
        val crashDir = File(cacheDir, "crash")
        val logs = crashDir.listFiles { file -> file.isFile }?.sortedByDescending { it.name }.orEmpty()

        val outDir = File(cacheDir, "diagnostics").apply { mkdirs() }
        val stamp = SimpleDateFormat(TIMESTAMP_PATTERN, Locale.US).format(Date())
        val zipFile = File(outDir, "A-Legado-diagnostics-$stamp.zip")

        runCatching {
            ZipOutputStream(zipFile.outputStream().buffered()).use { zip ->
                zip.putNextEntry(ZipEntry("environment.txt"))
                zip.write(buildEnvironment(context).toByteArray(Charsets.UTF_8))
                zip.closeEntry()

                logs.forEach { log ->
                    zip.putNextEntry(ZipEntry("crash/${log.name}"))
                    log.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
            }
        }.onFailure {
            zipFile.delete()
            return@withContext null
        }
        zipFile
    }

    private fun buildEnvironment(context: Context): String {
        val configuration = context.resources.configuration
        val sb = StringBuilder()
        sb.appendLine("A-Legado 诊断信息")
        sb.appendLine("生成时间: " + SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date()))
        sb.appendLine("时区: " + TimeZone.getDefault().id)
        sb.appendLine()
        sb.appendLine("[应用]")
        sb.appendLine("版本: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
        sb.appendLine("包名: ${BuildConfig.APPLICATION_ID}")
        sb.appendLine("构建类型: ${BuildConfig.BUILD_TYPE}")
        sb.appendLine()
        sb.appendLine("[系统]")
        sb.appendLine("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        sb.appendLine("厂商/机型: ${Build.MANUFACTURER} ${Build.MODEL}")
        sb.appendLine("ABI: ${Build.SUPPORTED_ABIS.joinToString()}")
        sb.appendLine("语言: ${Locale.getDefault()}")
        sb.appendLine(
            "屏幕: ${configuration.screenWidthDp}x${configuration.screenHeightDp}dp, " +
                    "densityDpi=${configuration.densityDpi}, fontScale=${configuration.fontScale}"
        )
        sb.appendLine("夜间模式: ${configuration.uiMode and 0x30 == 0x20}")
        return sb.toString()
    }
}
