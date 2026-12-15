package com.alegado.reader

import com.alegado.reader.utils.MD5Utils
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * 摘要工具回归:书源/书架的缓存键依赖固定长度的稳定摘要,变动会直接导致缓存失效
 */
class MD5UtilsTest {

    @Test
    fun md5OfKnownString() {
        assertEquals("e10adc3949ba59abbe56e057f20f883e", MD5Utils.md5Encode("123456"))
    }

    @Test
    fun md5LengthIs32() {
        assertEquals(32, MD5Utils.md5Encode("A-Legado").length)
    }

    @Test
    fun md5OfEmptyString() {
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", MD5Utils.md5Encode(""))
    }

    @Test
    fun md5Of16IsMiddleSlice() {
        val full = MD5Utils.md5Encode("A-Legado")
        assertEquals(full.substring(8, 24), MD5Utils.md5Encode16("A-Legado"))
        assertEquals(16, MD5Utils.md5Encode16("A-Legado").length)
    }

    @Test
    fun sameInputGivesSameDigest() {
        assertEquals(MD5Utils.md5Encode("书源"), MD5Utils.md5Encode("书源"))
    }
}
