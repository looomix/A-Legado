package com.alegado.reader.model

import android.content.Context
import com.alegado.reader.R
import com.alegado.reader.constant.AppLog
import com.alegado.reader.constant.IntentAction
import com.alegado.reader.data.appDb
import com.alegado.reader.data.entities.BookSource
import com.alegado.reader.data.entities.BookSourcePart
import com.alegado.reader.help.CacheManager
import com.alegado.reader.help.IntentData
import com.alegado.reader.service.CheckSourceService
import com.alegado.reader.utils.GSON
import com.alegado.reader.utils.fromJsonObject
import com.alegado.reader.utils.startService
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.withContext
import splitties.init.appCtx

object CheckSource {
    var keyword = "我的"

    //校验设置
    var timeout = CacheManager.getLong("checkSourceTimeout") ?: 60000L
    var wSourceComment = CacheManager.get("wSourceComment")?.toBoolean() ?: true
    var checkDomain = CacheManager.get("checkDomain")?.toBoolean() ?: false
    var checkSearch = CacheManager.get("checkSearch")?.toBoolean() ?: true
    var checkDiscovery = CacheManager.get("checkDiscovery")?.toBoolean() ?: true
    var checkInfo = CacheManager.get("checkInfo")?.toBoolean() ?: true
    var checkCategory = CacheManager.get("checkCategory")?.toBoolean() ?: true
    var checkContent = CacheManager.get("checkContent")?.toBoolean() ?: true
    //校验失败后提示是否删除失效书源
    var promptDeleteInvalid = CacheManager.get("promptDeleteInvalid")?.toBoolean() ?: false
    //校验时遇到需要人工网页验证的书源直接跳过
    var skipWebVerification = CacheManager.get("skipWebVerification")?.toBoolean() ?: true
    val summary get() = upSummary()

    //是否正在校验(供 JS 扩展判断是否需要跳过网页验证)
    @Volatile
    var isChecking = false

    //本次校验是否被用户主动取消(取消后不弹失败结果、不自动筛选)
    @Volatile
    private var cancelledRun: Boolean = false

    fun markCancelled() {
        cancelledRun = true
    }

    fun clearCancelled() {
        cancelledRun = false
    }

    /**
     * 取出并清除取消标记
     */
    fun consumeCancelledRun(): Boolean {
        val value = cancelledRun
        cancelledRun = false
        return value
    }

    private const val STATE_FILE_NAME = "check_source_state.json"

    /**
     * 持久化的体检报告与撤销栈,重启应用后仍可查看报告并撤销上次操作
     */
    private data class PersistedState(
        val failed: List<CheckFailedSource> = emptyList(),
        val deleted: List<BookSource> = emptyList(),
        val disabled: List<BookSource> = emptyList()
    )

    private val stateLock = Any()

    @Volatile
    private var cachedState: PersistedState? = null

    private fun state(): PersistedState {
        cachedState?.let { return it }
        synchronized(stateLock) {
            cachedState?.let { return it }
            val loaded = runCatching {
                val file = java.io.File(appCtx.cacheDir, STATE_FILE_NAME)
                if (!file.exists()) return@runCatching null
                GSON.fromJsonObject<PersistedState>(file.readText()).getOrNull()
            }.getOrNull() ?: PersistedState()
            cachedState = loaded
            return loaded
        }
    }

    private fun updateState(transform: (PersistedState) -> PersistedState) {
        synchronized(stateLock) {
            val newState = transform(state())
            cachedState = newState
            runCatching {
                java.io.File(appCtx.cacheDir, STATE_FILE_NAME).writeText(GSON.toJson(newState))
            }.onFailure {
                AppLog.put("保存书源体检状态失败\n${it.localizedMessage}", it)
            }
        }
    }

    fun rememberFailedSources(sources: List<CheckFailedSource>) {
        updateState { it.copy(failed = sources) }
    }

    fun lastReportSources(): List<CheckFailedSource> = state().failed

    /**
     * 从最近一次报告中移除已处理的书源
     */
    fun removeFromLastReport(urls: Collection<String>) {
        if (urls.isEmpty()) return
        val urlSet = urls.toSet()
        updateState { s ->
            s.copy(failed = s.failed.filterNot { it.bookSourceUrl in urlSet })
        }
    }

    fun shouldSkipWebVerification(): Boolean = isChecking && skipWebVerification

    data class CheckFailedSource(
        val bookSourceUrl: String,
        val bookSourceName: String,
        val reason: String
    )

    fun start(context: Context, sources: List<BookSourcePart>) {
        val selectedIds = sources.map {
            it.bookSourceUrl
        }
        IntentData.put("checkSourceSelectedIds", selectedIds)
        context.startService<CheckSourceService> {
            action = IntentAction.start
        }
    }

    fun stop(context: Context) {
        context.startService<CheckSourceService> {
            action = IntentAction.stop
        }
    }

    fun resume(context: Context) {
        context.startService<CheckSourceService> {
            action = IntentAction.resume
        }
    }

    fun putConfig() {
        CacheManager.put("checkSourceTimeout", timeout)
        CacheManager.put("wSourceComment", wSourceComment)
        CacheManager.put("checkDomain", checkDomain)
        CacheManager.put("checkSearch", checkSearch)
        CacheManager.put("checkDiscovery", checkDiscovery)
        CacheManager.put("checkInfo", checkInfo)
        CacheManager.put("checkCategory", checkCategory)
        CacheManager.put("checkContent", checkContent)
        CacheManager.put("promptDeleteInvalid", promptDeleteInvalid)
        CacheManager.put("skipWebVerification", skipWebVerification)
    }

    fun putFailedSources(sources: List<CheckFailedSource>) {
        //缓存于内存即可,进程被杀后不再提示旧结果
        pendingFailedSources = sources
    }

    @Volatile
    private var pendingFailedSources: List<CheckFailedSource> = emptyList()

    /**
     * 取出校验失败的书源并清空,避免重复提示
     */
    fun takeFailedSources(): List<CheckFailedSource> {
        val sources = pendingFailedSources
        pendingFailedSources = emptyList()
        return sources
    }

    /**
     * 删除指定书源,返回被删除的书源以便撤销
     */
    suspend fun deleteFailedSources(urls: List<String>): List<BookSource> = withContext(IO) {
        val deleted = ArrayList<BookSource>(urls.size)
        urls.forEach { url ->
            appDb.bookSourceDao.getBookSource(url)?.let { source ->
                deleted.add(source)
                appDb.bookSourceDao.delete(source)
            }
        }
        updateState { it.copy(deleted = deleted, failed = it.failed.filterNot { f -> f.bookSourceUrl in urls }) }
        deleted
    }

    /**
     * 撤销上一次删除,恢复书源并清除失效标记
     */
    suspend fun undoDelete(): Int = withContext(IO) {
        val sources = state().deleted
        if (sources.isEmpty()) {
            return@withContext 0
        }
        sources.forEach { source ->
            source.removeInvalidGroups()
            source.removeErrorComment()
            appDb.bookSourceDao.insert(source)
        }
        updateState { it.copy(deleted = emptyList()) }
        sources.size
    }

    /**
     * 停用指定的失效书源,数据与规则完整保留,仅关闭启用开关
     */
    suspend fun disableFailedSources(urls: List<String>): Int = withContext(IO) {
        val disabled = ArrayList<BookSource>(urls.size)
        urls.forEach { url ->
            appDb.bookSourceDao.getBookSource(url)?.let { source ->
                if (source.enabled) {
                    source.enabled = false
                    appDb.bookSourceDao.update(source)
                    disabled.add(source)
                }
            }
        }
        updateState { it.copy(disabled = disabled) }
        disabled.size
    }

    /**
     * 撤销上一次停用
     */
    suspend fun undoDisable(): Int = withContext(IO) {
        val sources = state().disabled
        if (sources.isEmpty()) {
            return@withContext 0
        }
        sources.forEach { source ->
            source.enabled = true
            appDb.bookSourceDao.update(source)
        }
        updateState { it.copy(disabled = emptyList()) }
        sources.size
    }

    /**
     * 体检报告:按失败原因归类计数,数量多的排在前面
     */
    fun buildReport(failed: List<CheckFailedSource>): List<Pair<String, Int>> {
        if (failed.isEmpty()) {
            return emptyList()
        }
        return failed.groupingBy { it.reason }.eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }
    }

    /**
     * 可读文本报告:供复制/保存
     */
    fun buildReportText(failed: List<CheckFailedSource>, time: Long = System.currentTimeMillis()): String {
        val sb = StringBuilder()
        val timeText = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(time))
        sb.append(appCtx.getString(R.string.check_report_title)).append("\n")
        sb.append(timeText).append("\n")
        sb.append(appCtx.getString(R.string.check_failed_prompt_title))
            .append(": ").append(failed.size).append("\n")
        buildReport(failed).forEach {
            sb.append("  ").append(it.first).append(" × ").append(it.second).append("\n")
        }
        if (failed.isNotEmpty()) {
            sb.append("\n")
            failed.forEach {
                sb.append("· ").append(it.bookSourceName)
                    .append(" [").append(it.reason).append("] ")
                    .append(it.bookSourceUrl).append("\n")
            }
        }
        return sb.toString()
    }

    /**
     * JSON 报告:供保存/分析
     */
    fun buildReportJson(failed: List<CheckFailedSource>, time: Long = System.currentTimeMillis()): String {
        val timeText = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(time))
        val list = failed.map {
            mapOf("name" to it.bookSourceName, "url" to it.bookSourceUrl, "reason" to it.reason)
        }
        val groups = buildReport(failed).map { mapOf("reason" to it.first, "count" to it.second) }
        return GSON.toJson(
            mapOf(
                "time" to timeText,
                "total" to failed.size,
                "groups" to groups,
                "failed" to list
            )
        )
    }

    private fun upSummary(): String {
        var checkItem = ""
        if (checkDomain) checkItem = "$checkItem ${appCtx.getString(R.string.domain)}"
        if (checkSearch) checkItem = "$checkItem ${appCtx.getString(R.string.search)}"
        if (checkDiscovery) checkItem = "$checkItem ${appCtx.getString(R.string.discovery)}"
        if (checkInfo) checkItem = "$checkItem ${appCtx.getString(R.string.source_tab_info)}"
        if (checkCategory) checkItem = "$checkItem ${appCtx.getString(R.string.chapter_list)}"
        if (checkContent) checkItem = "$checkItem ${appCtx.getString(R.string.main_body)}"
        val deleteHint = if (promptDeleteInvalid) {
            "\n" + appCtx.getString(R.string.check_prompt_delete_invalid)
        } else {
            ""
        }
        return appCtx.getString(
            R.string.check_source_config_summary,
            (timeout / 1000).toString(),
            checkItem
        ) + deleteHint
    }
}
