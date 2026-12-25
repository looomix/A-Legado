<div align="center">

<img src="app/src/main/res/drawable-nodpi/brand_logo.png" width="120" alt="A-Legado" />

# A-Legado

**Ein lokaler Android-Reader**

Buchquellen · Feeds · Vorlesen · Lokales Lesen · Backup & Sync

[![License](https://img.shields.io/badge/license-GPL--3.0-4a6fa5?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android%205.0%2B-3c8d5a?style=flat-square)](app/build.gradle)
[![Version](https://img.shields.io/badge/version-3.6.3-c08a3e?style=flat-square)](version.properties)
[![Build](https://img.shields.io/badge/build-GitHub%20Actions-6e6e6e?style=flat-square)](../../actions)

<sub>[简体中文](README.md) | [English](README.en.md) | [繁體中文](README.zh-TW.md) | [Français](README.fr.md) | **Deutsch** | [Español](README.es.md) | [Português](README.pt.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [Русский](README.ru.md) | [हिन्दी](README.hi.md)</sub>

</div>

---

## Überblick

A-Legado ist ein Android-Reader auf Basis von [gedoor/legado](https://github.com/gedoor/legado) (GPL-3.0). Die App enthält keine Bücher, Feeds oder Audio-/Videoinhalte; sie bietet nur Regelauswertung, Lesedarstellung, Vorlesen und lokale Datenverwaltung. Buchquellen und Inhalte werden vom Nutzer eingerichtet, Daten bleiben standardmäßig auf dem Gerät.

## Funktionen

- Eigene Buch- und Feed-Quellen: Import/Export, Gruppen und Batch-Prüfung.
- Online-Quellen sowie lokale TXT-, EPUB-, UMD-, PDF- und MOBI-Dateien; konfigurierbare Inhaltsverzeichnis-, Ersetzungs- und Wörterbuchregeln.
- System-TTS und Online-HTTP-TTS mit mehreren Stimmen, Vorab-Cache und Medien-Tastensteuerung.
- Lesestatistik und -ziele, Notizen, Farbthemen und Hintergrundbilder.
- Lokales und WebDAV-Backup/-Wiederherstellung; UI-Schrift systemseitig oder integriert.

## Sprachen

Systemsprache folgen oder manuell zwischen 11 Sprachen wechseln, sofort wirksam: 简体中文, 繁體中文, English, Français, Deutsch, Español, Português, 日本語, 한국어, Русский, हिन्दी. Bei Systemsprache werden gängige Regionalvarianten automatisch erkannt; nicht unterstützte Sprachen fallen auf Englisch zurück.

## Download

Aktuelle Version: **v3.6.3**; erfordert Android 5.0 oder neuer. Die GitHub-Release-Assets enthalten fünf APKs (`universal`, `arm64-v8a`, `armeabi-v7a`, `x86_64`, `x86`), `SHA256SUMS.txt` und `mapping-appRelease.zip`.

Es sind keine Buchquellen eingebaut. Importiere nur Quellen, die du legal nutzen darfst.

## Build

Voraussetzungen: JDK 17, Android SDK Platform 36, Gradle 8.14.4 (Wrapper enthalten).

```bash
echo "sdk.dir=/path/to/Android/Sdk" > local.properties
# Optional: keystore.properties konfigurieren (storeFile / storePassword / keyAlias / keyPassword)
./gradlew :app:assembleAppRelease
```

In Festlandchina kann `GRADLE_CN_MIRROR=1` für Mirrors gesetzt werden. Die Version wird zentral in `version.properties` verwaltet; CI- und Release-Workflows liegen in `.github/workflows/`.

## Rechtliches und Lizenz

- Dieses Projekt ist ein Werkzeug zum lokalen Lesen und Auswerten von Regeln; es enthält, hostet und verbreitet keine Bücher oder audiovisuellen Inhalte. Nutzer sind für die Legalität ihrer Quellen und Nutzung verantwortlich.
- Vollständige Bedingungen: [zweisprachiger Haftungsausschluss (Chinesisch-Englisch)](app/src/main/assets/disclaimer.md).
- Veröffentlicht unter **GPL-3.0**; ursprüngliche Urheberrechts- und Lizenzhinweise in `LICENSE` und `app/src/main/assets/LICENSE.md`; Schriftlizenzen in `app/src/main/assets/字体说明.md`.
