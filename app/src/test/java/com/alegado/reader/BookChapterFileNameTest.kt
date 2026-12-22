package com.alegado.reader

import com.alegado.reader.data.entities.BookChapter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

/**
 * 章节缓存文件名回归：切换应用语言（含非拉丁数字的 Locale）时文件名必须保持一致。
 */
class BookChapterFileNameTest {

    @Test
    fun fileNameIsStableAcrossLocales() {
        val original = Locale.getDefault()
        try {
            Locale.setDefault(Locale.US)
            val chapter = BookChapter(index = 1, title = "第一章 测试")
            val usName = chapter.getFileName()
            val usFont = chapter.getFontName()

            assertTrue(usName.startsWith("00001-"))
            assertTrue(usName.endsWith(".nb"))
            assertTrue(usFont.endsWith(".ttf"))

            for (locale in listOf(Locale("hi", "IN"), Locale("ar", "EG"), Locale("ru", "RU"))) {
                Locale.setDefault(locale)
                assertEquals(usName, chapter.getFileName())
                assertEquals(usFont, chapter.getFontName())
            }
        } finally {
            Locale.setDefault(original)
        }
    }
}
