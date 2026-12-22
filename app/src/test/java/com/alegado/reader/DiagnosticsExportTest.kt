package com.alegado.reader

import com.alegado.reader.help.DiagnosticsExport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 诊断日志脱敏回归：导出日志前不能泄露 Cookie / 密码 / token。
 */
class DiagnosticsExportTest {

    @Test
    fun sanitizeMasksHeadersAndQuerySecrets() {
        val input = "Cookie: uid=123; token=abc\nAuthorization: Bearer secret\n" +
            "url=https://example.com/?password=123456&token=xyz&safe=1"
        val output = DiagnosticsExport.sanitize(input)

        assertFalse(output.contains("uid=123"))
        assertFalse(output.contains("Bearer secret"))
        assertFalse(output.contains("123456"))
        assertFalse(output.contains("xyz"))
        assertTrue(output.contains("Cookie: ***"))
        assertTrue(output.contains("Authorization: ***"))
        assertTrue(output.contains("password=***"))
        assertTrue(output.contains("token=***"))
        assertTrue(output.contains("safe=1"))
    }

    @Test
    fun sanitizeLeavesPlainTextUntouched() {
        val input = "普通日志内容，没有敏感信息"
        assertEquals(input, DiagnosticsExport.sanitize(input))
        assertEquals("", DiagnosticsExport.sanitize(""))
    }
}
