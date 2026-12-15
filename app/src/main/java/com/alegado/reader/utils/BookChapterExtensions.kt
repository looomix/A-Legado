package com.alegado.reader.utils

import com.alegado.reader.data.entities.BookChapter

fun BookChapter.internString() {
    title = title.intern()
    bookUrl = bookUrl.intern()
}
