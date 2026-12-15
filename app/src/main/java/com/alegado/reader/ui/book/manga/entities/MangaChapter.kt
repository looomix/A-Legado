package com.alegado.reader.ui.book.manga.entities

import com.alegado.reader.data.entities.BookChapter

data class MangaChapter(
    val chapter: BookChapter,
    val pages: List<BaseMangaPage>,
    val imageCount: Int
)
