<div align="center">

<img src="app/src/main/res/drawable-nodpi/brand_logo.png" width="120" alt="A-Legado" />

# A-Legado

**一款本地優先的 Android 閱讀器**

書源規則 · 訂閱 · 聽書 · 本地閱讀 · 備份同步

[![License](https://img.shields.io/badge/license-GPL--3.0-4a6fa5?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android%205.0%2B-3c8d5a?style=flat-square)](app/build.gradle)
[![Version](https://img.shields.io/badge/version-3.6.3-c08a3e?style=flat-square)](version.properties)
[![Build](https://img.shields.io/badge/build-GitHub%20Actions-6e6e6e?style=flat-square)](../../actions)

<sub>[简体中文](README.md) | [English](README.en.md) | **繁體中文** | [Français](README.fr.md) | [Deutsch](README.de.md) | [Español](README.es.md) | [Português](README.pt.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [Русский](README.ru.md) | [हिन्दी](README.hi.md)</sub>

</div>

---

## 簡介

A-Legado 是基於 [gedoor/legado](https://github.com/gedoor/legado)（GPL-3.0）修改的 Android 閱讀器。應用不內建任何書籍、訂閱或影音內容，只提供規則解析、閱讀排版、朗讀與本地資料管理；書源和內容來源由使用者自行設定，資料預設保存在本機。

## 功能

- 自訂書源與訂閱源，支援匯入匯出、分組管理和批次校驗。
- 支援線上書源及本地 TXT、EPUB、UMD、PDF、MOBI 閱讀，可設定目錄、替換淨化與字典規則。
- 系統 TTS 與線上 HTTP TTS，支援多音色、預先快取和媒體按鍵控制。
- 閱讀統計與目標、讀書筆記、主題配色與背景圖。
- 本地及 WebDAV 備份還原；介面字體可跟隨系統或使用內建字體。

## 語言

支援跟隨系統或手動切換 11 種語言，切換後立即生效：简体中文、繁體中文、English、Français、Deutsch、Español、Português、日本語、한국어、Русский、हिन्दी。跟隨系統時自動匹配常見地區變體，不支援的系統語言回落到英文。

## 下載

目前版本 **v3.6.3**，需 Android 5.0 以上。GitHub 發布頁 Assets 提供 5 個 APK（`universal`、`arm64-v8a`、`armeabi-v7a`、`x86_64`、`x86`）以及 `SHA256SUMS.txt`、`mapping-appRelease.zip`。

首次啟動沒有內建書源，請自行匯入擁有合法使用權的書源。

## 建置

環境：JDK 17、Android SDK Platform 36、Gradle 8.14.4（倉庫含 Wrapper）。

```bash
echo "sdk.dir=/path/to/Android/Sdk" > local.properties
# 可選：設定 keystore.properties（storeFile / storePassword / keyAlias / keyPassword）
./gradlew :app:assembleAppRelease
```

中國大陸網路可設定 `GRADLE_CN_MIRROR=1` 使用鏡像。版本號由 `version.properties` 統一管理；CI 與 Release 流程位於 `.github/workflows/`。

## 合規與授權

- 本專案僅提供本地閱讀與規則解析工具，不內建、不託管、不分發任何書籍或影音內容；使用者應自行確保書源及使用行為合法。
- 完整條款見中英雙語[免責聲明](app/src/main/assets/disclaimer.md)。
- 本專案按 **GPL-3.0** 發布，原始版權與授權見 `LICENSE`、`app/src/main/assets/LICENSE.md`；內建字體授權見 `app/src/main/assets/字体说明.md`。
