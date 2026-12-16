package com.alegado.reader.ui.book.source.debug

import android.app.Application
import com.alegado.reader.base.BaseViewModel
import com.alegado.reader.data.appDb
import com.alegado.reader.data.entities.BookSource
import com.alegado.reader.model.Debug

class BookSourceDebugModel(application: Application) : BaseViewModel(application),
    Debug.Callback {

    var bookSource: BookSource? = null
    private var callback: ((Int, String) -> Unit)? = null
    var searchSrc: String? = null
    var bookSrc: String? = null
    var tocSrc: String? = null
    var contentSrc: String? = null

    fun init(sourceUrl: String?, finally: () -> Unit) {
        sourceUrl?.let {
            //优先使用这个，不会抛出异常
            execute {
                bookSource = appDb.bookSourceDao.getBookSource(sourceUrl)
            }.onFinally {
                finally.invoke()
            }
        }
    }

    fun observe(callback: (Int, String) -> Unit) {
        this.callback = callback
    }

    fun startDebug(key: String, start: (() -> Unit)? = null, error: (() -> Unit)? = null) {
        execute {
            Debug.callback = this@BookSourceDebugModel
            Debug.startDebug(this, bookSource!!, key)
        }.onStart {
            start?.invoke()
        }.onError {
            error?.invoke()
        }
    }

    val logLines = arrayListOf<String>()

    fun rawResponses(): List<Pair<String, String>> {
        val list = arrayListOf<Pair<String, String>>()
        searchSrc?.takeIf { it.isNotBlank() }?.let { list.add("搜索页" to it) }
        bookSrc?.takeIf { it.isNotBlank() }?.let { list.add("详情页" to it) }
        tocSrc?.takeIf { it.isNotBlank() }?.let { list.add("目录页" to it) }
        contentSrc?.takeIf { it.isNotBlank() }?.let { list.add("正文页" to it) }
        return list
    }

    fun clearLogs() {
        logLines.clear()
    }

    override fun printLog(state: Int, msg: String) {
        logLines.add(msg)
        when (state) {
            10 -> searchSrc = msg
            20 -> bookSrc = msg
            30 -> tocSrc = msg
            40 -> contentSrc = msg
            else -> callback?.invoke(state, msg)
        }
    }

    override fun onCleared() {
        super.onCleared()
        Debug.cancelDebug(true)
    }

}
