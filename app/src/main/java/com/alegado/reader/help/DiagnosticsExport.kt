package com.alegado.reader.help

import android.content.Context
import android.os.Build
import com.alegado.reader.BuildConfig
import com.alegado.reader.constant.AppLog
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
 * 诊断包导出:把崩溃日志、运行日志、logcat 与环境信息打包成一个 zip,方便离线反馈问题。
 * 只包含日志与设备/版本信息,不涉及书源内容、书架数据与账号信息。
 */
object DiagnosticsExport {

    private const val TIMESTAMP_PATTERN = "yyyyMMdd-HHmmss"
    // 单个诊断包上限:日志总大小 8MB,避免异常堆积时生成超大附件
    private const val MAX_LOG_COUNT = 60
    private const val MAX_LOG_BYTES = 8L * 1024 * 1024

    suspend fun export(context: Context): File? = withContext(IO) {
        val externalCache = context.externalCacheDir ?: context.cacheDir
        val internalCache = context.cacheDir
        //收集所有可能的日志目录:崩溃日志、应用日志、logcat,外置与内置缓存都覆盖
        val entries = ArrayList<Pair<String, String>>()
        var usedBytes = 0L

        fun addDir(dir: File, zipPrefix: String) {
            val files = dir.listFiles { file -> file.isFile }
                ?.sortedByDescending { it.lastModified() }
                ?: return
            files.take(MAX_LOG_COUNT).forEach { file ->
                if (entries.size >= MAX_LOG_COUNT) return
                val len = file.length()
                if (usedBytes + len > MAX_LOG_BYTES) return@forEach
                usedBytes += len
                entries.add("$zipPrefix/${file.name}" to readLogText(file))
            }
        }

        val visited = HashSet<String>()
        listOf(
            File(externalCache, "crash") to "crash",
            File(internalCache, "crash") to "crash_internal",
            File(externalCache, "logs") to "logs",
            File(internalCache, "logs") to "logs_internal",
            File(externalCache, "logcat.txt") to "",
            File(internalCache, "logcat.txt") to "logcat_internal"
        ).forEach { (file, prefix) ->
            if (!file.exists()) return@forEach
            val key = runCatching { file.canonicalPath }.getOrDefault(file.absolutePath)
            if (!visited.add(key)) return@forEach
            if (file.isDirectory) {
                addDir(file, prefix)
            } else {
                val len = file.length()
                if (usedBytes + len <= MAX_LOG_BYTES) {
                    usedBytes += len
                    //内外置缓存各有一份 logcat 时使用不同条目名，避免 zip 重复条目异常
                    val entryName = if (prefix.isEmpty()) "logcat.txt" else "$prefix.txt"
                    entries.add(entryName to readLogText(file))
                }
            }
        }

        //内存中最近的应用日志(最多 100 条)
        val appLogText = buildString {
            AppLog.logs.forEach { (time, message, throwable) ->
                append(SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(Date(time)))
                append(" ")
                append(message)
                if (throwable != null) {
                    append("\n")
                    append(throwable.stackTraceToString())
                }
                append("\n")
            }
        }

        val outDir = File(internalCache, "diagnostics").apply { mkdirs() }
        // 清掉上一次导出的旧包,避免缓存目录堆积
        outDir.listFiles { file -> file.isFile && file.name.endsWith(".zip") }?.forEach { it.delete() }
        val stamp = SimpleDateFormat(TIMESTAMP_PATTERN, Locale.US).format(Date())
        val zipFile = File(outDir, "A-Legado-diagnostics-$stamp.zip")

        runCatching {
            ZipOutputStream(zipFile.outputStream().buffered()).use { zip ->
                zip.putNextEntry(ZipEntry("environment.txt"))
                zip.write(buildEnvironment(context).toByteArray(Charsets.UTF_8))
                zip.closeEntry()

                entries.forEach { (name, content) ->
                    zip.putNextEntry(ZipEntry(name))
                    zip.write(sanitize(content).toByteArray(Charsets.UTF_8))
                    zip.closeEntry()
                }

                zip.putNextEntry(ZipEntry("applog.txt"))
                zip.write(sanitize(appLogText).toByteArray(Charsets.UTF_8))
                zip.closeEntry()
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
    //URL 中的 user:pass@ 形式
    private val urlCredentialPattern = Regex("(?i)([a-z][a-z0-9+.-]*://)([^/\\s:@]+):([^/\\s@]+)@")
    //JSON 中的敏感字段,如 "password":"xxx"
    private val jsonSecretPattern = Regex(
        "(?i)\"((?:password|passwd|pwd|secret|token|access[_-]?token|refresh[_-]?token|cookie|authorization|api[_-]?key|webDavPassword|web_dav_password))\"\\s*:\\s*\"([^\"]*)\""
    )

    /**
     * 导出前对日志中的敏感信息脱敏:Cookie / Authorization / token / 密码 / URL 凭据等一律替换为 ***
     */
    fun sanitize(text: String): String {
        if (text.isEmpty()) return text
        var result = headerPattern.replace(text) { m -> "${m.groupValues[1]}: ***" }
        result = paramPattern.replace(result) { m -> "${m.groupValues[1]}=***" }
        result = urlCredentialPattern.replace(result) { m -> "${m.groupValues[1]}***:***@" }
        result = jsonSecretPattern.replace(result) { m -> "\"${m.groupValues[1]}\":\"***\"" }
        return result
    }

    private fun buildEnvironment(context: Context): String {
        val configuration = context.resources.configuration
        return buildString {
            appendLine("A-Legado diagnostics")
            appendLine("generatedAt: " + SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date()))
            appendLine("timezone: " + TimeZone.getDefault().id)
            appendLine()
            appendLine("[app]")
            appendLine("version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            appendLine("package: ${BuildConfig.APPLICATION_ID}")
            appendLine("buildType: ${BuildConfig.BUILD_TYPE}")
            appendLine()
            appendLine("[device]")
            appendLine("android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            appendLine("manufacturer/model: ${Build.MANUFACTURER} ${Build.MODEL}")
            appendLine("abis: ${Build.SUPPORTED_ABIS.joinToString()}")
            appendLine("locale: ${Locale.getDefault()}")
            appendLine(
                "screen: ${configuration.screenWidthDp}x${configuration.screenHeightDp}dp, " +
                        "densityDpi=${configuration.densityDpi}, fontScale=${configuration.fontScale}"
            )
            appendLine("nightMode: ${configuration.uiMode and 0x30 == 0x20}")
        }
    }
}