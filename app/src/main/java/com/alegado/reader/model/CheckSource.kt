package com.alegado.reader.model

import android.content.Context
import com.alegado.reader.R
import com.alegado.reader.constant.IntentAction
import com.alegado.reader.data.appDb
import com.alegado.reader.data.entities.BookSource
import com.alegado.reader.data.entities.BookSourcePart
import com.alegado.reader.help.CacheManager
import com.alegado.reader.help.IntentData
import com.alegado.reader.service.CheckSourceService
import com.alegado.reader.utils.startService
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.withContext
import splitties.init.appCtx

object CheckSource {
    var keyword = "我的"

    //校验设置
    var timeout = CacheManager.getLong("checkSourceTimeout") ?: 180000L
    var wSourceComment = CacheManager.get("wSourceComment")?.toBoolean() ?: true
    var checkDomain = CacheManager.get("checkDomain")?.toBoolean() ?: false
    var checkSearch = CacheManager.get("checkSearch")?.toBoolean() ?: true
    var checkDiscovery = CacheManager.get("checkDiscovery")?.toBoolean() ?: true
    var checkInfo = CacheManager.get("checkInfo")?.toBoolean() ?: true
    var checkCategory = CacheManager.get("checkCategory")?.toBoolean() ?: true
    var checkContent = CacheManager.get("checkContent")?.toBoolean() ?: true
    //校验失败后提示是否删除失效书源
    var promptDeleteInvalid = CacheManager.get("promptDeleteInvalid")?.toBoolean() ?: false
    val summary get() = upSummary()

    //本轮校验失败的书源,校验结束后由界面取出并询问是否删除
    @Volatile
    var failedSources: List<CheckFailedSource> = emptyList()
        private set

    //最近一次删除的失效书源,用于撤销
    @Volatile
    private var lastDeletedSources: List<BookSource> = emptyList()

    //最近一次停用的失效书源,用于撤销
    @Volatile
    private var lastDisabledSources: List<BookSource> = emptyList()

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
    }

    fun putFailedSources(sources: List<CheckFailedSource>) {
        failedSources = sources
    }

    /**
     * 取出校验失败的书源并清空,避免重复提示
     */
    fun takeFailedSources(): List<CheckFailedSource> {
        val sources = failedSources
        failedSources = emptyList()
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
        lastDeletedSources = deleted
        deleted
    }

    /**
     * 撤销上一次删除,恢复书源并清除失效标记
     */
    suspend fun undoDelete(): Int = withContext(IO) {
        val sources = lastDeletedSources
        if (sources.isEmpty()) {
            return@withContext 0
        }
        sources.forEach { source ->
            source.removeInvalidGroups()
            source.removeErrorComment()
            appDb.bookSourceDao.insert(source)
        }
        lastDeletedSources = emptyList()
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
        lastDisabledSources = disabled
        disabled.size
    }

    /**
     * 撤销上一次停用
     */
    suspend fun undoDisable(): Int = withContext(IO) {
        val sources = lastDisabledSources
        if (sources.isEmpty()) {
            return@withContext 0
        }
        sources.forEach { source ->
            source.enabled = true
            appDb.bookSourceDao.update(source)
        }
        lastDisabledSources = emptyList()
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
