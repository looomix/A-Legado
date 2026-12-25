<div align="center">

<img src="app/src/main/res/drawable-nodpi/brand_logo.png" width="120" alt="A-Legado" />

# A-Legado

**ローカル優先の Android リーダー**

書源ルール · フィード · 読み上げ · ローカル読書 · バックアップと同期

[![License](https://img.shields.io/badge/license-GPL--3.0-4a6fa5?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android%205.0%2B-3c8d5a?style=flat-square)](app/build.gradle)
[![Version](https://img.shields.io/badge/version-3.6.3-c08a3e?style=flat-square)](version.properties)
[![Build](https://img.shields.io/badge/build-GitHub%20Actions-6e6e6e?style=flat-square)](../../actions)

<sub>[简体中文](README.md) | [English](README.en.md) | [繁體中文](README.zh-TW.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Español](README.es.md) | [Português](README.pt.md) | **日本語** | [한국어](README.ko.md) | [Русский](README.ru.md) | [हिन्दी](README.hi.md)</sub>

</div>

---

## 概要

A-Legado は [gedoor/legado](https://github.com/gedoor/legado)（GPL-3.0）をベースにした Android リーダーです。書籍・フィード・音声/動画コンテンツは同梱せず、ルール解析、読書レイアウト、読み上げ、ローカルデータ管理のみを提供します。書源とコンテンツの取得先は利用者が設定し、データは既定で端末内に保存されます。

## 機能

- カスタム書源・フィード：インポート/エクスポート、グループ管理、一括検証に対応。
- オンライン書源とローカル TXT / EPUB / UMD / PDF / MOBI の読書に対応。目次・置換・辞書ルールを設定可能。
- システム TTS とオンライン HTTP TTS：複数音声、先読みキャッシュ、メディアキー操作に対応。
- 読書統計と目標、メモ、テーマ配色、背景画像。
- ローカルおよび WebDAV のバックアップ/復元。UI フォントはシステムまたは内蔵フォントを選択可能。

## 言語

システムに従うか、11 言語から手動で切り替え可能。即時反映されます：简体中文、繁體中文、English、Français、Deutsch、Español、Português、日本語、한국어、Русский、हिन्दी。システム追従時は一般的な地域違いを自動判別し、未対応言語は英語にフォールバックします。

## ダウンロード

現在のバージョン：**v3.6.3**、Android 5.0 以上。GitHub リリースの Assets には 5 種の APK（`universal`、`arm64-v8a`、`armeabi-v7a`、`x86_64`、`x86`）と `SHA256SUMS.txt`、`mapping-appRelease.zip` が含まれます。

書源は同梱されていません。合法な利用権のある書源のみをインポートしてください。

## ビルド

環境：JDK 17、Android SDK Platform 36、Gradle 8.14.4（Wrapper 同梱）。

```bash
echo "sdk.dir=/path/to/Android/Sdk" > local.properties
# 任意：keystore.properties を設定（storeFile / storePassword / keyAlias / keyPassword）
./gradlew :app:assembleAppRelease
```

中国大陸では `GRADLE_CN_MIRROR=1` を設定するとミラーを使用します。バージョンは `version.properties` で一元管理し、CI / Release のワークフローは `.github/workflows/` にあります。

## コンプライアンスとライセンス

- 本プロジェクトはローカル読書とルール解析のためのツールであり、書籍や音声・動画コンテンツを同梱、ホスト、配布しません。書源と利用の適法性は利用者の責任です。
- 全文は[中国語・英語の免責事項](app/src/main/assets/disclaimer.md)を参照してください。
- **GPL-3.0** で公開。元の著作権・ライセンス表記は `LICENSE` と `app/src/main/assets/LICENSE.md`、内蔵フォントのライセンスは `app/src/main/assets/字体说明.md` にあります。
