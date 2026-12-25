<div align="center">

<img src="app/src/main/res/drawable-nodpi/brand_logo.png" width="120" alt="A-Legado" />

# A-Legado

**A local-first Android reader**

Book sources · Feeds · Read-aloud · Local reading · Backup & sync

[![License](https://img.shields.io/badge/license-GPL--3.0-4a6fa5?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android%205.0%2B-3c8d5a?style=flat-square)](app/build.gradle)
[![Version](https://img.shields.io/badge/version-3.6.3-c08a3e?style=flat-square)](version.properties)
[![Build](https://img.shields.io/badge/build-GitHub%20Actions-6e6e6e?style=flat-square)](../../actions)

<sub>[简体中文](README.md) | **English** | [繁體中文](README.zh-TW.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Español](README.es.md) | [Português](README.pt.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [Русский](README.ru.md) | [हिन्दी](README.hi.md)</sub>

</div>

---

## Overview

A-Legado is an Android reader based on [gedoor/legado](https://github.com/gedoor/legado) (GPL-3.0). It bundles no books, feeds or audiovisual content and only provides rule parsing, reading layout, text-to-speech and local data management. Sources and content are configured by the user; data stays on-device by default.

## Features

- Custom book and feed sources with import/export, grouping and batch validation.
- Read online sources and local TXT, EPUB, UMD, PDF and MOBI files; configurable TOC, text replacement and dictionary rules.
- System TTS and online HTTP TTS with multiple voices, pre-caching and media-key controls.
- Reading statistics and goals, notes, color themes and background images.
- Local and WebDAV backup/restore; the UI font follows the system or uses bundled fonts.

## Languages

Follow the system or switch manually among 11 languages, effective immediately: 简体中文, 繁體中文, English, Français, Deutsch, Español, Português, 日本語, 한국어, Русский, हिन्दी. When following the system, common regional variants are matched automatically; unsupported system languages fall back to English.

## Download

Current version: **v3.6.3**; requires Android 5.0 or later. The GitHub release Assets include five APKs (`universal`, `arm64-v8a`, `armeabi-v7a`, `x86_64`, `x86`), `SHA256SUMS.txt` and `mapping-appRelease.zip`.

No book sources are bundled. Import only sources you are legally entitled to use.

## Build

Requirements: JDK 17, Android SDK Platform 36, Gradle 8.14.4 (the wrapper is included).

```bash
echo "sdk.dir=/path/to/Android/Sdk" > local.properties
# Optional: configure keystore.properties (storeFile / storePassword / keyAlias / keyPassword)
./gradlew :app:assembleAppRelease
```

In mainland China, set `GRADLE_CN_MIRROR=1` to use mirrors. The version is managed in `version.properties`; CI and Release workflows are in `.github/workflows/`.

## Compliance & license

- This project is a local reading and rule-parsing tool. It does not bundle, host or distribute any books or audiovisual content; users are responsible for the legality of their sources and usage.
- Full terms: [Disclaimer (Chinese–English)](app/src/main/assets/disclaimer.md).
- Released under **GPL-3.0**. Original copyright and license notices are in `LICENSE` and `app/src/main/assets/LICENSE.md`; bundled font licenses are in `app/src/main/assets/字体说明.md`.
