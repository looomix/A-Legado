package com.alegado.reader.ui.book.source.manage

/**
 * 判断搜索词是否为「失效」类筛选。
 *
 * 书源校验失败会把「网站失效」「搜索失效」「js失效」「校验超时」等写入书源分组，
 * 失效筛选只按分组匹配（见 BookSourceDao.flowSearchInvalid / searchInvalid），
 * 这里的两个关键字需与 BookSource.getInvalidGroupNames() 保持一致。
 */
internal fun isInvalidSearchKey(key: String): Boolean {
    return key.contains("失效") || key.contains("校验超时")
}
