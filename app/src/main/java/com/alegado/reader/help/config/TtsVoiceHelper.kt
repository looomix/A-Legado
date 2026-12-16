package com.alegado.reader.help.config

import com.alegado.reader.utils.getPrefString
import splitties.init.appCtx

/**
 * 听书多音色支持:通过脚本变量 speakVoice 把音色传给在线 TTS 引擎,
 * 支持按「角色：台词」的段落前缀自动切换音色并去掉角色名前缀。
 */
object TtsVoiceHelper {
    const val KEY_DEFAULT_VOICE = "ttsVoiceDefault"
    const val KEY_ROLE_VOICES = "ttsVoiceRoles"
    const val KEY_PRE_CACHE_COUNT = "ttsPreCacheCount"

    // 形如 "张三：zh-CN-YunxiNeural, 李四：zh-CN-XiaoxiaoNeural"
    private val roleLineRegex = Regex("^\\s*([^：:\\s]{1,12})\\s*[：:]\\s*(.+)$", RegexOption.DOT_MATCHES_ALL)
    private val entrySplitRegex = Regex("[,，;；\\n]+")

    fun defaultVoice(): String = appCtx.getPrefString(KEY_DEFAULT_VOICE)?.trim().orEmpty()

    fun roleVoices(): Map<String, String> {
        val raw = appCtx.getPrefString(KEY_ROLE_VOICES)?.trim().orEmpty()
        if (raw.isEmpty()) return emptyMap()
        val map = LinkedHashMap<String, String>()
        raw.split(entrySplitRegex).forEach { entry ->
            val text = entry.trim()
            if (text.isEmpty()) return@forEach
            val sepIndex = text.indexOfFirst { it == ':' || it == '：' }
            if (sepIndex <= 0) return@forEach
            val role = text.substring(0, sepIndex).trim()
            val voice = text.substring(sepIndex + 1).trim()
            if (role.isNotEmpty() && voice.isNotEmpty()) {
                map[role] = voice
            }
        }
        return map
    }

    /**
     * 返回 (实际朗读文本, 音色)
     */
    fun resolve(paragraph: String): Pair<String, String> {
        val default = defaultVoice()
        val match = roleLineRegex.matchEntire(paragraph)
        if (match != null) {
            val role = match.groupValues[1]
            val text = match.groupValues[2].trim()
            val voice = roleVoices()[role]
            if (voice != null) {
                return text to voice
            }
        }
        return paragraph to default
    }

    fun voiceFor(paragraph: String): String = resolve(paragraph).second

    fun preCacheCount(): Int {
        val value = appCtx.getPrefString(KEY_PRE_CACHE_COUNT)?.trim()?.toIntOrNull() ?: 20
        return value.coerceIn(0, 200)
    }
}
