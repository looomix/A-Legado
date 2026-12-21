package com.alegado.reader.help.http

import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

object OkHttpExceptionInterceptor : Interceptor {

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        try {
            return chain.proceed(chain.request())
        } catch (e: SocketTimeoutException) {
            throw IOException("请求超时，请检查网络后重试", e)
        } catch (e: UnknownHostException) {
            throw IOException("网络不可用或域名无法解析，请检查网络设置", e)
        } catch (e: ConnectException) {
            throw IOException("连接服务器失败，请检查网络或代理设置", e)
        } catch (e: IOException) {
            throw e
        } catch (e: Throwable) {
            throw IOException(e)
        }
    }

}

/**
 * 幂等请求（GET/HEAD）在弱网/瞬时失败时自动重试一次，减少书源加载偶发失败。
 */
object OkHttpRetryInterceptor : Interceptor {

    private const val MAX_RETRY = 1
    private const val RETRY_DELAY_MS = 300L

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val canRetry = request.method == "GET" || request.method == "HEAD"
        var attempt = 0
        var lastError: IOException? = null
        while (true) {
            try {
                return chain.proceed(request)
            } catch (e: IOException) {
                lastError = e
                attempt++
                if (!canRetry || attempt > MAX_RETRY) throw e
                try {
                    TimeUnit.MILLISECONDS.sleep(RETRY_DELAY_MS)
                } catch (_: InterruptedException) {
                    Thread.currentThread().interrupt()
                    throw e
                }
            }
        }
    }
}
