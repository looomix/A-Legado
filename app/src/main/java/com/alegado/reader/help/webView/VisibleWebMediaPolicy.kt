package com.alegado.reader.help.webView

import android.webkit.WebResourceResponse
import android.webkit.WebView
import java.io.ByteArrayInputStream
import java.net.URI
import java.util.Locale

/**
 * 网页媒体治理。
 *
 * 内置浏览器与后台 WebView 里，视频/音频默认不自动播放、不自动加载：
 * 1. WebView 设置 mediaPlaybackRequiresUserGesture = true（需用户手势才能播放）；
 * 2. shouldInterceptRequest 拦掉 mp4/m3u8/mp3 等音视频资源请求；
 * 3. 页面加载完成后注入脚本，移除 video/audio 的自动播放属性并阻止 play()。
 * 用于修复个别书源在校验/网页验证时自动弹出网页视频的问题。
 */
object VisibleWebMediaPolicy {

    val VIDEO_EXTENSIONS = setOf("mp4", "m4v", "webm", "mov", "mkv", "avi", "flv", "3gp", "m3u8")
    val AUDIO_EXTENSIONS = setOf("mp3", "m4a", "aac", "ogg", "oga", "opus", "wav", "flac", "amr", "mid", "midi")

    fun applyTo(webView: WebView) {
        runCatching { webView.settings.mediaPlaybackRequiresUserGesture = true }
    }

    fun isMediaRequest(url: String, acceptHeader: String? = null): Boolean {
        if (!acceptHeader.isNullOrBlank()) {
            val accept = acceptHeader.lowercase(Locale.ROOT)
            if (accept.contains("video/") || accept.contains("audio/")) return true
        }
        return extensionOf(url) in VIDEO_EXTENSIONS || extensionOf(url) in AUDIO_EXTENSIONS
    }

    private fun extensionOf(url: String): String {
        val urlWithoutQuery = url.substringBefore('#').substringBefore('?')
        val path = runCatching { URI(urlWithoutQuery).path ?: urlWithoutQuery }.getOrDefault(urlWithoutQuery)
        return path.substringAfterLast('/', "").substringAfterLast('.', "").lowercase(Locale.ROOT)
    }

    fun blockedResponse(): WebResourceResponse {
        return WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
    }

    val BLOCKER_JS: String = """
(function() {
  if (window.__alegadoWebMediaPolicy) return;
  function disableMedia(el) {
    if (!el || el.nodeType !== 1) return;
    var tag = (el.tagName || '').toLowerCase();
    if (tag !== 'video' && tag !== 'audio') return;
    if (el.__alegadoMediaDisabled) return;
    el.__alegadoMediaDisabled = true;
    try { el.pause(); } catch (e) {}
    try { el.removeAttribute('autoplay'); } catch (e) {}
    try { el.removeAttribute('src'); } catch (e) {}
    try { el.srcObject = null; } catch (e) {}
    try { el.querySelectorAll('source,track').forEach(function(n) { n.remove(); }); } catch (e) {}
    try { el.load(); } catch (e) {}
    if (tag === 'video') {
      try { el.play = function() { return Promise.reject(new DOMException('Video playback disabled', 'NotAllowedError')); }; } catch (e) {}
    }
  }
  function scan(node) {
    if (!node || node.nodeType !== 1) return;
    disableMedia(node);
    try { node.querySelectorAll('video,audio').forEach(disableMedia); } catch (e) {}
  }
  scan(document.documentElement);
  try {
    new MutationObserver(function(list) {
      list.forEach(function(m) { (m.addedNodes || []).forEach(scan); });
    }).observe(document.documentElement || document, { childList: true, subtree: true });
  } catch (e) {}
  window.__alegadoWebMediaPolicy = true;
})();
    """.trimIndent()
}
