package com.alegado.reader.help.update

import androidx.annotation.Keep
import com.alegado.reader.exception.NoStackTraceException
import com.google.gson.annotations.SerializedName
import java.time.Instant

data class AppReleaseInfo(
    val appVariant: AppVariant,
    val createdAt: Long,
    val note: String,
    val name: String,
    val downloadUrl: String,
    val assetUrl: String
) {
    /**
     * 产物命名规则见 app/build.gradle：{appName}_{flavor}_{versionName}_{abi|universal}.apk
     * 例：A-Legado_app_3.6.2_arm64-v8a.apk -> 3.6.2
     */
    val versionName: String = VERSION_REGEX.find(name)?.groupValues?.get(1) ?: ""

    /**
     * 从产物名解析 ABI 标签：arm64-v8a / armeabi-v7a / x86_64 / x86 / universal
     */
    val abi: String? = when {
        name.contains("arm64-v8a", true) -> "arm64-v8a"
        name.contains("armeabi-v7a", true) -> "armeabi-v7a"
        name.contains("x86_64", true) -> "x86_64"
        name.contains("x86", true) -> "x86"
        name.contains("universal", true) -> "universal"
        else -> null
    }

    companion object {
        private val VERSION_REGEX = Regex("""_v?(\d+(?:\.\d+)+)_""")
    }
}

enum class AppVariant {
    OFFICIAL,
    BETA_RELEASEA,
    BETA_RELEASES,
    BETA_RELEASE,
    UNKNOWN;

    fun isBeta(): Boolean {
        return this == BETA_RELEASE || this == BETA_RELEASEA
    }

}

@Keep
data class GithubRelease(
    val assets: List<Asset>? = null,
    val body: String? = null,
    @SerializedName("prerelease")
    val isPreRelease: Boolean = false,
) {
    fun gitReleaseToAppReleaseInfo(): List<AppReleaseInfo> {
        val assetList = assets ?: throw NoStackTraceException("获取新版本出错")
        return assetList
            .filter { it.isValid }
            .map { it.assetToAppReleaseInfo(isPreRelease, body.orEmpty()) }
    }
}

@Keep
data class Asset(
    @SerializedName("browser_download_url")
    val apkUrl: String = "",
    @SerializedName("content_type")
    val contentType: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("download_count")
    val downloadCount: Int = 0,
    val id: Int = 0,
    val name: String = "",
    val state: String? = null,
    val url: String = ""
) {
    val isValid: Boolean
        get() = name.endsWith(".apk", ignoreCase = true) && apkUrl.isNotBlank()

    fun assetToAppReleaseInfo(preRelease: Boolean, note: String): AppReleaseInfo {
        val timestamp: Long = runCatching { Instant.parse(createdAt).toEpochMilli() }.getOrDefault(0L)
        val appVariant = if (preRelease) AppVariant.BETA_RELEASE else AppVariant.OFFICIAL
        return AppReleaseInfo(appVariant, timestamp, note, name, apkUrl, url)
    }
}