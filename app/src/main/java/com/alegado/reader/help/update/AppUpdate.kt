package com.alegado.reader.help.update

import com.alegado.reader.help.coroutine.Coroutine
import kotlinx.coroutines.CoroutineScope

object AppUpdate {

    val gitHubUpdate: AppUpdateInterface by lazy {
        AppUpdateGitHub
    }

    data class UpdateInfo(
        val tagName: String,
        val updateLog: String,
        val downloadUrl: String,
        val fileName: String
    )

    interface AppUpdateInterface {

        fun check(scope: CoroutineScope): Coroutine<UpdateInfo>

    }

    /**
     * 解析版本号为数字分段，忽略前缀 v 与后缀（如 3.6.2debug -> [3, 6, 2]）
     */
    fun versionParts(version: String): List<Int> {
        return version.trim()
            .trimStart('v', 'V')
            .split('.', '-', ' ', '_')
            .map { part -> Regex("^\\d+").find(part)?.value?.toIntOrNull() ?: 0 }
    }

    /**
     * 语义化比较两个版本号：a > b 返回正数，相等返回 0，a < b 返回负数
     */
    fun compareVersion(a: String, b: String): Int {
        val pa = versionParts(a)
        val pb = versionParts(b)
        val size = maxOf(pa.size, pb.size)
        for (i in 0 until size) {
            val va = pa.getOrElse(i) { 0 }
            val vb = pb.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }

    fun isNewerVersion(candidate: String, current: String): Boolean =
        compareVersion(candidate, current) > 0

    /**
     * 同一版本的多个 APK 中，按设备 ABI 优先选择对应分包，其次 universal，最后任意一个
     */
    fun selectAssetForDevice(
        assets: List<AppReleaseInfo>,
        supportedAbis: List<String>
    ): AppReleaseInfo? {
        if (assets.isEmpty()) return null
        supportedAbis.forEach { abi ->
            assets.firstOrNull { it.abi == abi }?.let { return it }
        }
        return assets.firstOrNull { it.abi == null || it.abi == "universal" }
            ?: assets.firstOrNull()
    }
}