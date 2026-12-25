package com.alegado.reader

import com.alegado.reader.help.update.AppReleaseInfo
import com.alegado.reader.help.update.AppUpdate
import com.alegado.reader.help.update.AppVariant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateTest {

    private fun asset(name: String) = AppReleaseInfo(
        appVariant = AppVariant.OFFICIAL,
        createdAt = 0,
        note = "",
        name = name,
        downloadUrl = "https://example.com/$name",
        assetUrl = ""
    )

    @Test
    fun parseVersionFromAssetName() {
        assertEquals("3.6.2", asset("A-Legado_app_3.6.2_arm64-v8a.apk").versionName)
        assertEquals("3.6.2", asset("A-Legado_app_3.6.2_universal.apk").versionName)
        assertEquals("3.10.0", asset("A-Legado_app_3.10.0_x86_64.apk").versionName)
        assertEquals("", asset("SHA256SUMS.txt").versionName)
    }

    @Test
    fun parseAbiFromAssetName() {
        assertEquals("arm64-v8a", asset("A-Legado_app_3.6.2_arm64-v8a.apk").abi)
        assertEquals("armeabi-v7a", asset("A-Legado_app_3.6.2_armeabi-v7a.apk").abi)
        assertEquals("x86_64", asset("A-Legado_app_3.6.2_x86_64.apk").abi)
        assertEquals("x86", asset("A-Legado_app_3.6.2_x86.apk").abi)
        assertEquals("universal", asset("A-Legado_app_3.6.2_universal.apk").abi)
    }

    @Test
    fun compareVersionSemantically() {
        assertTrue(AppUpdate.isNewerVersion("3.10.0", "3.6.2"))
        assertTrue(AppUpdate.isNewerVersion("3.6.10", "3.6.2"))
        assertTrue(AppUpdate.isNewerVersion("3.6.2", "3.6.1"))
        assertTrue(AppUpdate.isNewerVersion("3.6.3", "3.6.2debug"))
        assertEquals(0, AppUpdate.compareVersion("3.6.2", "v3.6.2"))
        assertEquals(0, AppUpdate.compareVersion("3.6.2debug", "3.6.2"))
    }

    @Test
    fun selectAssetByDeviceAbi() {
        val assets = listOf(
            asset("A-Legado_app_3.6.2_universal.apk"),
            asset("A-Legado_app_3.6.2_arm64-v8a.apk"),
            asset("A-Legado_app_3.6.2_x86_64.apk")
        )
        val arm64 = AppUpdate.selectAssetForDevice(assets, listOf("arm64-v8a", "armeabi-v7a"))
        assertNotNull(arm64)
        assertEquals("arm64-v8a", arm64?.abi)
        val x86 = AppUpdate.selectAssetForDevice(assets, listOf("x86_64"))
        assertEquals("x86_64", x86?.abi)
        val fallback = AppUpdate.selectAssetForDevice(assets, listOf("armeabi-v7a"))
        assertEquals("universal", fallback?.abi)
    }
}