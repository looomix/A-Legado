package com.alegado.reader

import com.alegado.reader.utils.AlphanumComparator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 自然排序回归:章节号、卷号混合时不能出现 "第10章 排在 第2章 前面" 这类错序
 */
class AlphanumComparatorTest {

    private fun sort(list: List<String>): List<String> = list.sortedWith(AlphanumComparator)

    @Test
    fun sortsChapterNumbersNaturally() {
        val input = listOf("第10章", "第2章", "第1章", "第20章")
        assertEquals(listOf("第1章", "第2章", "第10章", "第20章"), sort(input))
    }

    @Test
    fun sortsMixedLatinAndDigits() {
        val input = listOf("book12", "book2", "book1")
        assertEquals(listOf("book1", "book2", "book12"), sort(input))
    }

    @Test
    fun keepsPureTextOrder() {
        val input = listOf("beta", "alpha", "gamma")
        assertEquals(listOf("alpha", "beta", "gamma"), sort(input))
    }

    @Test
    fun equalStringsCompareToZero() {
        assertEquals(0, AlphanumComparator.compare("第1章", "第1章"))
    }

    @Test
    fun emptyStringIsHandled() {
        // 不抛异常即视为通过,具体顺序由比较器规则决定
        val result = sort(listOf("", "a"))
        assertTrue(result.size == 2)
    }
}
