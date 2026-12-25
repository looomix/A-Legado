package com.alegado.reader.help.update

import android.os.Build
import androidx.annotation.Keep
import com.alegado.reader.R
import com.alegado.reader.constant.AppConst
import com.alegado.reader.exception.NoStackTraceException
import com.alegado.reader.help.coroutine.Coroutine
import com.alegado.reader.help.http.newCallResponse
import com.alegado.reader.help.http.okHttpClient
import com.alegado.reader.help.http.text
import com.alegado.reader.utils.GSON
import com.alegado.reader.utils.fromJsonObject
import kotlinx.coroutines.CoroutineScope
import splitties.init.appCtx

@Keep
object AppUpdateGitHub : AppUpdate.AppUpdateInterface {

    private const val LATEST_RELEASE_URL =
        "https://api.github.com/repos/looomix/A-Legado/releases/latest"

    private suspend fun getLatestRelease(): GithubRelease {
        val res = okHttpClient.newCallResponse {
            url(LATEST_RELEASE_URL)
            header("Accept", "application/vnd.github+json")
        }
        if (!res.isSuccessful) {
            throw NoStackTraceException(appCtx.getString(R.string.update_fetch_failed_code, res.code))
        }
        val body = res.body.text()
        if (body.isBlank()) {
            throw NoStackTraceException(appCtx.getString(R.string.update_fetch_failed))
        }
        return GSON.fromJsonObject<GithubRelease>(body)
            .getOrElse {
                throw NoStackTraceException(
                    appCtx.getString(R.string.update_fetch_failed_detail, it.localizedMessage)
                )
            }
    }

    override fun check(
        scope: CoroutineScope,
    ): Coroutine<AppUpdate.UpdateInfo> {
        return Coroutine.async(scope) {
            val assets = getLatestRelease().gitReleaseToAppReleaseInfo()
            val currentVersion = AppConst.appInfo.versionName
            val latestVersion = assets.map { it.versionName }
                .filter { it.isNotBlank() }
                .maxWithOrNull { a, b -> AppUpdate.compareVersion(a, b) }
                ?: throw NoStackTraceException(appCtx.getString(R.string.update_fetch_failed))
            if (!AppUpdate.isNewerVersion(latestVersion, currentVersion)) {
                throw NoStackTraceException(appCtx.getString(R.string.update_already_latest))
            }
            val candidates = assets.filter { it.versionName == latestVersion }
            val asset = AppUpdate.selectAssetForDevice(candidates, Build.SUPPORTED_ABIS.toList())
                ?: throw NoStackTraceException(appCtx.getString(R.string.update_no_apk))
            AppUpdate.UpdateInfo(
                asset.versionName,
                asset.note,
                asset.downloadUrl,
                asset.name
            )
        }.timeout(15000)
    }
}