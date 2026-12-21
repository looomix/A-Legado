<div align="center">

<img src="app/src/main/res/drawable-nodpi/brand_logo.png" width="120" alt="A-Legado" />

# A-Legado

**A quieter way to read**

Book sources · Feeds · Read-aloud · Local reading · Sync & backup

[![License](https://img.shields.io/badge/license-GPL--3.0-4a6fa5?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android%205.0%2B-3c8d5a?style=flat-square)](#download)
[![Version](https://img.shields.io/badge/version-3.4.3-c08a3e?style=flat-square)](https://github.com/looomix/A-Legado)
[![Build](https://img.shields.io/badge/build-GitHub%20Actions-6e6e6e?style=flat-square)](../../actions)

<sub>[简体中文](README.md) | **English** | [繁體中文](README.zh-TW.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Español](README.es.md) | [Português](README.pt.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [Русский](README.ru.md) | [हिन्दी](README.hi.md)</sub>

</div>

---

## Overview

A-Legado is a local-first Android reader built on an architecture optimized from the open-source project [gedoor/legado](https://github.com/gedoor/legado). The app itself ships no books or audiovisual content: it only provides rule parsing, typesetting and rendering, read-aloud and data management. Book sources and feeds are imported by the user, content comes from third-party websites configured by the user, and all data stays on the device.

The interface follows a "warm paper + ink night + gilded" visual system, bundles several open-source fonts, and uses the system font by default.

## Features

**Book sources & feeds**

- Custom book sources and feed sources with groups, sorting, search and multi-select management; import/export with automatic deduplication
- Step-by-step source debugging, with raw responses and debug logs you can copy; logs include per-step timing
- TOC rules, replacement/purification rules and dictionary rules are all configurable and exported with backups

**Batch validation**

- In book source management, switch to multi-select (select all supported) and tap "Validate selected" to batch-check domain / search / discovery / details / TOC / content
- Per-source timeout and "skip when a web verification appears" (on by default); validation blocks web audio/video so no web video pops up
- After a successful check the source is kept and old error notes in comments are cleaned; with "ask how to handle failed sources after validation" enabled, a report grouped by failure reason is shown at the end
- The "Validation report" page filters by failure reason, batch-disables or deletes, and exports the report; every action can be undone
- The "Invalid" filter matches only the source group, so a name, URL or comment containing the word "invalid" is not flagged by mistake

**Reading & read-aloud**

- Page-turn animations, fonts and sizes, line and paragraph spacing, backgrounds and night mode; local epub / txt / umd books and offline cache
- System TTS and online HTTP TTS; online TTS supports multiple voices (`speakVoice` variable, role-voice mapping) and a pre-cache paragraph count for the next chapter
- Headset / Bluetooth media keys control play-pause, previous / next paragraph and previous / next chapter

**Statistics, notes & themes**

- The reading log page shows today's reading, daily goal progress, a 7-day bar chart, active and streak days, and the top 5 books by time spent
- Reading notes: excerpts and annotations, browse by book, share, edit/delete, export to Markdown
- 10 preset themes with custom colors and background images; theme packs can be exported / imported

**Typography & fonts**

- The UI font follows the system by default (changing the ROM font updates the whole UI); you can switch to the bundled Inter with regular / semibold weights
- Headings and numbers use Newsreader / JetBrains Mono; the bundled Chinese reading font is LXGW WenKai, unpacked automatically on first launch

**Languages**

- Switch languages at any time, effective immediately: follow system + English, Simplified Chinese, Traditional Chinese, French, German, Spanish, Portuguese, Japanese, Korean, Russian and Hindi — 11 languages in total
- When following the system, region variants are recognized automatically (e.g. Simplified / Traditional Chinese, Brazilian / European Portuguese); unsupported system languages fall back to English

**Data & security**

- No server, no telemetry, no ads and no analytics SDK
- WebDAV and local backup; preview record counts before restoring; database writes use a single transaction with rollback
- Tablets (sw600dp) use a two-pane bookshelf and settings panel; the bookshelf supports a compact grid

## Download

| Package | ABI | Devices |
| --- | --- | --- |
| `A-Legado_app_3.4.3_universal.apk` | all ABIs | Pick this if unsure — largest size |
| `A-Legado_app_3.4.3_arm64-v8a.apk` | arm64-v8a | Most recent mainstream phones |
| `A-Legado_app_3.4.3_armeabi-v7a.apk` | armeabi-v7a | Older 32-bit devices |
| `A-Legado_app_3.4.3_x86_64.apk` | x86_64 | Emulators, a few tablets |
| `A-Legado_app_3.4.3_x86.apk` | x86 | Older emulators |

Packages are published under Assets on the GitHub repository's release page and require Android 5.0 or later. Each version also provides `SHA256SUMS.txt` and the obfuscation mapping `mapping-appRelease.zip`; the release notes include the signing certificate SHA-256 fingerprint so you can verify the download source.

On first launch the book source list is empty. Add sources you have the legal right to use via "Me → Book sources → Import".

## Changelog

| Version | Summary |
| --- | --- |
| **Unreleased** | In-app language switching: follow system + English, Simplified Chinese, Traditional Chinese, French, German, Spanish, Portuguese, Japanese, Korean, Russian, Hindi (11 languages), with completed translations; new official release page and contact email entries on the About page |
| **3.4.3** | Complete bilingual Chinese–English disclaimer; removed built-in third-party subscription and sharing entries; README reorganized |
| **3.4.2** | Fixed false hits in the "Invalid" filter — now matches by group only; old error notes cleaned after successful validation; launcher icon returns to the classic "reading" design |
| **3.4.1** | Source health report upgraded to a standalone page with filtering by reason, batch disable / delete, export and undo |
| **3.4** | UI font follows the system and can switch to bundled Inter; validation skips web verification and blocks web audio/video; reading statistics and daily goals; reading notes; theme pack import/export; multi-voice read-aloud and media keys; single-transaction backup and restore preview |
| **3.3** | UI rebuilt with "warm paper + ink night + gilded"; bundled open-source fonts; batch source validation; automated CI releases |

## Build

Requirements: JDK 17, Android SDK Platform 36, Gradle 8.14.4 (the wrapper is included).

```bash
# 1. Point to the SDK
echo "sdk.dir=/path/to/Android/Sdk" > local.properties

# 2. Configure signing (optional; unsigned packages are produced without it)
#    keystore.properties:
#      storeFile=../keystore/a-legado.jks
#      storePassword=******
#      keyAlias=alegado
#      keyPassword=******

# 3. Build (produces 5 packages: per-ABI plus universal)
./gradlew :app:assembleAppRelease
```

If dependency downloads are slow in mainland China, set the environment variable `GRADLE_CN_MIRROR=1` before building to prefer domestic mirrors (CI always uses the official sources). One-step local build with checksums: `powershell -File scripts\build-release.ps1`.

The single source of truth for versions is `version.properties` (`versionName` / `versionCode`); both Gradle and CI read it.

## Continuous integration

| Workflow | Trigger | Contents |
| --- | --- | --- |
| `CI` | push, pull request | Compile the release variant → unit tests → brand-trace scan; static checks are informational only |
| `Release` | push of `v*` tags | Restore signing → build 5 packages → collect checksums → create a Release and upload assets |

`Release` needs these repository secrets: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

## Project structure

```text
app/                Main module (Kotlin, package com.alegado.reader)
modules/book/       E-book parsing (epub / umd)
modules/rhino/      Rhino JS engine wrapper
modules/web/        Web bookshelf (optional)
scripts/            Release scripts
```

Licenses and sources of the bundled fonts are in `app/src/main/assets/字体说明.md`; all are SIL Open Font License 1.1.

## Compliance & disclaimer

- This project is a **local reading tool**. It does not provide, store or distribute any books or audiovisual content, and it has no content server; the author cannot control or review the content of third-party websites.
- All book sources and feed rules are imported or written by the user, who must ensure their legality and the legality of their own actions, and bears the corresponding consequences.
- Please support legitimate editions. Do not use this software to obtain or spread infringing content, to circumvent technical protection measures, or to scrape or attack third-party websites.
- Rights holders who believe code, documentation or assets in this repository are infringing may submit proof of ownership and location via an Issue; the author will handle it in accordance with the law.

The full terms (including user indemnity, limitation of liability, open-source license and notice requirements) are in the **[Disclaimer (Chinese–English)](app/src/main/assets/disclaimer.md)**, also available in-app under "Me → About → Disclaimer". This disclaimer is not legal advice.

## Acknowledgements

This project is optimized from the open-source project [gedoor/legado](https://github.com/gedoor/legado). Thanks to the original author and community contributors, and to the authors of all bundled open-source fonts.

## License

This project contains code derived from a GPL-3.0 licensed open-source project and is released as a whole under **GPL-3.0**. Original copyright and license notices are preserved in `LICENSE` and `app/src/main/assets/LICENSE.md` and must not be removed; redistribution must comply with the obligations of GPL-3.0.