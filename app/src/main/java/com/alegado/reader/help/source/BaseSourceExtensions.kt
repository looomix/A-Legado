package com.alegado.reader.help.source

import com.alegado.reader.constant.SourceType
import com.alegado.reader.data.entities.BaseSource
import com.alegado.reader.data.entities.BookSource
import com.alegado.reader.data.entities.RssSource
import com.alegado.reader.model.SharedJsScope
import org.mozilla.javascript.Scriptable
import kotlin.coroutines.CoroutineContext

fun BaseSource.getShareScope(coroutineContext: CoroutineContext? = null): Scriptable? {
    return SharedJsScope.getScope(jsLib, coroutineContext)
}

fun BaseSource.getSourceType(): Int {
    return when (this) {
        is BookSource -> SourceType.book
        is RssSource -> SourceType.rss
        else -> error("unknown source type: ${this::class.simpleName}.")
    }
}
