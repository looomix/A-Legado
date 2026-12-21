package com.alegado.reader.base

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import com.alegado.reader.constant.PreferKey
import com.alegado.reader.utils.getPrefInt
import com.alegado.reader.utils.getPrefString
import com.alegado.reader.utils.sysConfiguration
import java.util.*


@Suppress("unused")
object AppContextWrapper {

    /**
     * 语言设置项取值 -> 语言标签。
     * 语言标签与 res/values-xx 资源目录一一对应，修改时需同步 arrays.xml 中的 language 数组。
     */
    private val languageTags = mapOf(
        "en" to "en",
        "zh" to "zh-CN",
        "tw" to "zh-TW",
        "fr" to "fr-FR",
        "de" to "de-DE",
        "es" to "es-ES",
        "pt" to "pt-BR",
        "ja" to "ja-JP",
        "ko" to "ko-KR",
        "ru" to "ru-RU",
        "hi" to "hi-IN"
    )

    /**
     * 当前设置的语言标签；跟随系统时返回空字符串
     */
    fun getLanguageTag(context: Context): String {
        val key = context.getPrefString(PreferKey.language) ?: return ""
        return languageTags[key] ?: ""
    }

    @SuppressLint("ObsoleteSdkInt")
    fun wrap(context: Context): Context {
        val resources: Resources = context.resources
        val configuration: Configuration = resources.configuration
        val targetLocale = getSetLocale(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            configuration.setLocale(targetLocale)
            configuration.setLocales(LocaleList(targetLocale))
        } else {
            @Suppress("DEPRECATION")
            configuration.locale = targetLocale
        }
        configuration.fontScale = getFontScale(context)
        return context.createConfigurationContext(configuration)
    }

    fun getFontScale(context: Context): Float {
        var fontScale = context.getPrefInt(PreferKey.fontScale) / 10f
        if (fontScale !in 0.8f..1.6f) {
            fontScale = sysConfiguration.fontScale
        }
        return fontScale
    }

    /**
     * 当前系统语言
     */
    @SuppressLint("ObsoleteSdkInt")
    private fun getSystemLocale(): Locale {
        val locale: Locale
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) { //7.0有多语言设置获取顶部的语言
            locale = sysConfiguration.locales.get(0)
        } else {
            @Suppress("DEPRECATION")
            locale = sysConfiguration.locale
        }
        return locale
    }

    /**
     * 将系统语言归一化为应用内实际提供资源的区域变体，
     * 例如 pt-PT -> pt-BR、es-MX -> es-ES、zh-SG -> zh-CN，避免回落到默认（英文）资源。
     */
    private fun normalizeLocale(locale: Locale): Locale {
        val language = locale.language.orEmpty().lowercase(Locale.ROOT)
        val country = locale.country.orEmpty().uppercase(Locale.ROOT)
        return when (language) {
            "zh" -> when (country) {
                "TW" -> Locale.TRADITIONAL_CHINESE
                "HK", "MO" -> Locale("zh", "HK")
                else -> Locale.SIMPLIFIED_CHINESE
            }

            "en" -> Locale.ENGLISH
            "fr" -> Locale.FRENCH
            "de" -> Locale.GERMAN
            "es" -> Locale("es", "ES")
            "pt" -> Locale("pt", "BR")
            "ja" -> Locale("ja", "JP")
            "ko" -> Locale("ko", "KR")
            "ru" -> Locale("ru", "RU")
            "hi" -> Locale("hi", "IN")
            else -> locale
        }
    }

    /**
     * 当前App语言
     */
    @SuppressLint("ObsoleteSdkInt")
    private fun getAppLocale(context: Context): Locale {
        val locale: Locale
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            locale = context.resources.configuration.locales[0]
        } else {
            @Suppress("DEPRECATION")
            locale = context.resources.configuration.locale
        }
        return locale

    }

    /**
     * 当前设置语言
     */
    fun getSetLocale(context: Context): Locale {
        val tag = getLanguageTag(context)
        return if (tag.isEmpty()) {
            normalizeLocale(getSystemLocale())
        } else {
            Locale.forLanguageTag(tag)
        }
    }

    /**
     * 判断App语言和设置语言是否相同
     */
    fun isSameWithSetting(context: Context): Boolean {
        val locale = normalizeLocale(getAppLocale(context))
        val pfLocale = getSetLocale(context)
        return locale.language == pfLocale.language && locale.country == pfLocale.country
    }

}
