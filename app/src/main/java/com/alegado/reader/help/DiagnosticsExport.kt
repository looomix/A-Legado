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
    // 单个诊断包上限:日志最多 30 份、总大小 8MB,避免异常堆积时生成超大附件
    private const val MAX_LOG_COUNT = 30
    private const val MAX_LOG_BYTES = 8L * 1024 * 1024

    suspend fun export(context: Context): File? = withContext(IO) {
        val cacheDir = context.externalCacheDir ?: context.cacheDir
        val crashDir = File(cacheDir, "crash")
        val logs = collectLogs(crashDir)

        val outDir = File(cacheDir, "diagnostics").apply { mkdirs() }
        // 清掉上一次导出的旧包,避免缓存目录堆积
        outDir.listFiles { file -> file.isFile && file.name.endsWith(".zip") }?.forEach { it.delete() }
        val stamp = SimpleDateFormat(TIMESTAMP_PATTERN, Locale.US).format(Date())
        val zipFile = File(outDir, "A-Legado-diagnostics-$stamp.zip")

        runCatching {
            ZipOutputStream(zipFile.outputStream().buffered()).use { zip ->
                zip.putNextEntry(ZipEntry("environment.txt"))
                zip.write(buildEnvironment(context).toByteArray(Charsets.UTF_8))
                zip.closeEntry()

                logs.forEach { log ->
                    zip.putNextEntry(ZipEntry("crash/${log.name}"))
                    zip.write(sanitize(readLogText(log)).toByteArray(Charsets.UTF_8))
                    zip.closeEntry()
                }
            }
        }.onFailure {
            zipFile.delete()
            return@withContext null
        }
        zipFile
    }

    private fun readLogText(file: File): String {
        return runCatching { file.readText(Charsets.UTF_8) }.getOrDefault("")
    }

    private val headerPattern = Regex(
        "(?i)(?<![A-Za-z0-9_-])((?:set-)?cookie|authorization|proxy-authorization|x-auth(?:[a-z-]*)?|token|access[_-]?token|refresh[_-]?token)\\s*:\\s*([^\\r\\n]+)"
    )
    private val paramPattern = Regex(
        "(?i)\\b(password|passwd|pwd|secret|token|access[_-]?key|api[_-]?key|sign)\\s*=\\s*([^&\\s\"']+)"
    )

    /**
     * 导出前对日志中的敏感信息脱敏:Cookie / Authorization / token / 密码等一律替换为 ***
     */
    fun sanitize(text: String): String {
        if (text.isEmpty()) return text
        var result = headerPattern.replace(text) { m -> "${m.groupValues[1]}: ***" }
        result = paramPattern.replace(result) { m -> "${m.groupValues[1]}=***" }
        return result
    }

    /**
     * 取最近的日志文件:按时间倒序,受份数与总大小双重限制
     */
    private fun collectLogs(crashDir: File): List<File> {
        val all = crashDir.listFiles { file -> file.isFile }
            ?.sortedByDescending { it.name }
            ?: return emptyList()
        var total = 0L
        return all.take(MAX_LOG_COUNT).takeWhile { log ->
            total += log.length()
            total <= MAX_LOG_BYTES
        }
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
