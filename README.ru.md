<div align="center">

<img src="app/src/main/res/drawable-nodpi/brand_logo.png" width="120" alt="A-Legado" />

# A-Legado

**Android-читалка с приоритетом локального хранения**

Правила источников · Ленты · Синтез речи · Локальное чтение · Резервное копирование и синхронизация

[![License](https://img.shields.io/badge/license-GPL--3.0-4a6fa5?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android%205.0%2B-3c8d5a?style=flat-square)](app/build.gradle)
[![Version](https://img.shields.io/badge/version-3.6.3-c08a3e?style=flat-square)](version.properties)
[![Build](https://img.shields.io/badge/build-GitHub%20Actions-6e6e6e?style=flat-square)](../../actions)

<sub>[简体中文](README.md) | [English](README.en.md) | [繁體中文](README.zh-TW.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Español](README.es.md) | [Português](README.pt.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | **Русский** | [हिन्दी](README.hi.md)</sub>

</div>

---

## Обзор

A-Legado — Android-читалка на основе [gedoor/legado](https://github.com/gedoor/legado) (GPL-3.0). Приложение не содержит книг, лент или аудио/видео; оно предоставляет только разбор правил, вёрстку чтения, синтез речи и управление локальными данными. Источники и контент настраивает пользователь; данные по умолчанию хранятся на устройстве.

## Возможности

- Пользовательские источники книг и лент: импорт/экспорт, группы и пакетная проверка.
- Онлайн-источники и локальные файлы TXT, EPUB, UMD, PDF, MOBI; настраиваемые правила оглавления, замены текста и словаря.
- Системный TTS и онлайн HTTP TTS: несколько голосов, предзагрузка в кэш и управление медиаклавишами.
- Статистика и цели чтения, заметки, цветовые темы и фоновые изображения.
- Локальное резервное копирование и WebDAV; шрифт интерфейса системный или встроенный.

## Языки

Режим «как в системе» или ручной выбор из 11 языков с мгновенным применением: 简体中文, 繁體中文, English, Français, Deutsch, Español, Português, 日本語, 한국어, Русский, हिन्दी. При следовании системе распространённые региональные варианты определяются автоматически; неподдерживаемые языки переключаются на английский.

## Скачивание

Текущая версия: **v3.6.3**, требуется Android 5.0 или выше. В Assets релиза на GitHub доступны пять APK (`universal`, `arm64-v8a`, `armeabi-v7a`, `x86_64`, `x86`), `SHA256SUMS.txt` и `mapping-appRelease.zip`.

Источники не встроены — импортируйте только те, на которые у вас есть законные права.

## Сборка

Требования: JDK 17, Android SDK Platform 36, Gradle 8.14.4 (Wrapper в комплекте).

```bash
echo "sdk.dir=/path/to/Android/Sdk" > local.properties
# Необязательно: настройте keystore.properties (storeFile / storePassword / keyAlias / keyPassword)
./gradlew :app:assembleAppRelease
```

В материковом Китае задайте `GRADLE_CN_MIRROR=1` для зеркал. Версия управляется в `version.properties`; процессы CI и Release находятся в `.github/workflows/`.

## Правовая информация и лицензия

- Проект является инструментом локального чтения и разбора правил; он не включает, не размещает и не распространяет книги или аудиовизуальный контент. Пользователь самостоятельно отвечает за законность источников и использования.
- Полные условия — в [двуязычном (китайско-английском) отказе от ответственности](app/src/main/assets/disclaimer.md).
- Проект распространяется по **GPL-3.0**; исходные уведомления об авторских правах и лицензиях — в `LICENSE` и `app/src/main/assets/LICENSE.md`; лицензии встроенных шрифтов — в `app/src/main/assets/字体说明.md`.
