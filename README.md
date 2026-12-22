<div align="center">

<img src="app/src/main/res/drawable-nodpi/brand_logo.png" width="120" alt="A-Legado" />

# A-Legado

**一款本地优先的 Android 阅读器**

书源规则 · 订阅 · 听书 · 本地阅读 · 备份同步

[![License](https://img.shields.io/badge/license-GPL--3.0-4a6fa5?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android%205.0%2B-3c8d5a?style=flat-square)](app/build.gradle)
[![Version](https://img.shields.io/badge/version-3.6.2-c08a3e?style=flat-square)](version.properties)
[![Build](https://img.shields.io/badge/build-GitHub%20Actions-6e6e6e?style=flat-square)](../../actions)

<sub>**简体中文** | [English](README.en.md) | [繁體中文](README.zh-TW.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Español](README.es.md) | [Português](README.pt.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [Русский](README.ru.md) | [हिन्दी](README.hi.md)</sub>

</div>

---

## 简介

A-Legado 是基于 [gedoor/legado](https://github.com/gedoor/legado)（GPL-3.0）修改的 Android 阅读器。应用不内置任何书籍、订阅或音视频内容，只提供规则解析、阅读排版、朗读与本地数据管理；书源和内容来源由用户自行配置，数据默认保存在本机。

## 功能

- 自定义书源与订阅源，支持导入导出、分组管理和批量校验。
- 支持在线书源及本地 TXT、EPUB、UMD、PDF、MOBI 阅读，可配置目录、替换净化与字典规则。
- 系统 TTS 与在线 HTTP TTS，支持多音色、预缓存和媒体按键控制。
- 阅读统计与目标、读书笔记、主题配色与背景图。
- 本地及 WebDAV 备份恢复；界面字体可跟随系统或使用内置字体。

## 语言

支持跟随系统或手动切换 11 种语言，切换后立即生效：简体中文、繁體中文、English、Français、Deutsch、Español、Português、日本語、한국어、Русский、हिन्दी。跟随系统时自动匹配常见地区变体，不支持的系统语言回落到英文。

## 下载

当前版本 **v3.6.2**，需 Android 5.0 及以上。GitHub 发布页 Assets 提供 5 个 APK（`universal`、`arm64-v8a`、`armeabi-v7a`、`x86_64`、`x86`）以及 `SHA256SUMS.txt`、`mapping-appRelease.zip`。

首次启动没有内置书源，请自行导入拥有合法使用权的书源。

## 构建

环境：JDK 17、Android SDK Platform 36、Gradle 8.14.4（仓库含 Wrapper）。

```bash
echo "sdk.dir=/path/to/Android/Sdk" > local.properties
# 可选：配置 keystore.properties（storeFile / storePassword / keyAlias / keyPassword）
./gradlew :app:assembleAppRelease
```

国内网络可设置 `GRADLE_CN_MIRROR=1` 使用镜像。版本号由 `version.properties` 统一管理；CI 与 Release 流程位于 `.github/workflows/`。

## 合规与许可

- 本项目仅提供本地阅读与规则解析工具，不内置、不托管、不分发任何书籍或视听内容；使用者应自行确保书源及使用行为合法。
- 完整条款见中英双语[免责声明](app/src/main/assets/disclaimer.md)。
- 本项目按 **GPL-3.0** 发布，原始版权与许可见 `LICENSE`、`app/src/main/assets/LICENSE.md`；内置字体授权见 `app/src/main/assets/字体说明.md`。
