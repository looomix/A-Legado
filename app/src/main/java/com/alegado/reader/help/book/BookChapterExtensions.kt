@file:Suppress("unused")

package com.alegado.reader.help.book

import com.alegado.reader.data.entities.BookChapter
import com.alegado.reader.help.RuleBigDataHelp.getDanmakuFile

fun BookChapter.getDanmaku(): Any? { //读取弹幕数据
    return variableMap["danmaku"] ?: getDanmakuFile(bookUrl, url)
}