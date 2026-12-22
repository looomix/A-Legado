<div align="center">

<img src="app/src/main/res/drawable-nodpi/brand_logo.png" width="120" alt="A-Legado" />

# A-Legado

**Un lecteur Android pensé pour le local**

Sources de livres · Flux · Lecture audio · Lecture locale · Sauvegarde et synchronisation

[![License](https://img.shields.io/badge/license-GPL--3.0-4a6fa5?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android%205.0%2B-3c8d5a?style=flat-square)](app/build.gradle)
[![Version](https://img.shields.io/badge/version-3.6.2-c08a3e?style=flat-square)](version.properties)
[![Build](https://img.shields.io/badge/build-GitHub%20Actions-6e6e6e?style=flat-square)](../../actions)

<sub>[简体中文](README.md) | [English](README.en.md) | [繁體中文](README.zh-TW.md) | **Français** | [Deutsch](README.de.md) | [Español](README.es.md) | [Português](README.pt.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [Русский](README.ru.md) | [हिन्दी](README.hi.md)</sub>

</div>

---

## Présentation

A-Legado est un lecteur Android dérivé de [gedoor/legado](https://github.com/gedoor/legado) (GPL-3.0). L'application n'intègre aucun livre, flux ni contenu audio ou vidéo : elle fournit uniquement l'analyse de règles, la mise en page, la synthèse vocale et la gestion des données locales. Les sources et les contenus sont configurés par l'utilisateur ; les données restent par défaut sur l'appareil.

## Fonctionnalités

- Sources de livres et de flux personnalisées : import/export, groupes et validation par lot.
- Lecture de sources en ligne et de fichiers locaux TXT, EPUB, UMD, PDF et MOBI ; règles de sommaire, de remplacement de texte et de dictionnaire configurables.
- TTS système et TTS HTTP en ligne : plusieurs voix, pré-cache et commandes par touches multimédia.
- Statistiques et objectifs de lecture, notes, thèmes de couleurs et images d'arrière-plan.
- Sauvegarde/restauration locale et WebDAV ; police de l'interface système ou intégrée.

## Langues

Suivez le système ou choisissez manuellement parmi 11 langues, appliquées immédiatement : 简体中文, 繁體中文, English, Français, Deutsch, Español, Português, 日本語, 한국어, Русский, हिन्दी. En mode système, les variantes régionales courantes sont reconnues automatiquement ; les langues non prises en charge reviennent à l'anglais.

## Téléchargement

Version actuelle : **v3.6.2** ; Android 5.0 ou version ultérieure requis. Les Assets de la version GitHub contiennent cinq APK (`universal`, `arm64-v8a`, `armeabi-v7a`, `x86_64`, `x86`), `SHA256SUMS.txt` et `mapping-appRelease.zip`.

Aucune source n'est incluse : importez uniquement les sources que vous avez le droit d'utiliser.

## Compilation

Prérequis : JDK 17, Android SDK Platform 36, Gradle 8.14.4 (Wrapper inclus).

```bash
echo "sdk.dir=/path/to/Android/Sdk" > local.properties
# Facultatif : configurer keystore.properties (storeFile / storePassword / keyAlias / keyPassword)
./gradlew :app:assembleAppRelease
```

En Chine continentale, définissez `GRADLE_CN_MIRROR=1` pour utiliser des miroirs. La version est gérée dans `version.properties` ; les workflows CI et Release se trouvent dans `.github/workflows/`.

## Conformité et licence

- Ce projet est un outil de lecture locale et d'analyse de règles ; il n'intègre, n'héberge et ne distribue aucun livre ni contenu audiovisuel. L'utilisateur reste responsable de la légalité de ses sources et de son usage.
- Conditions complètes : [avertissement bilingue chinois-anglais](app/src/main/assets/disclaimer.md).
- Publié sous **GPL-3.0** ; copyrights et licences d'origine dans `LICENSE` et `app/src/main/assets/LICENSE.md` ; polices intégrées dans `app/src/main/assets/字体说明.md`.
