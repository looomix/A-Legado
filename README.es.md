<div align="center">

<img src="app/src/main/res/drawable-nodpi/brand_logo.png" width="120" alt="A-Legado" />

# A-Legado

**Un lector de Android centrado en lo local**

Fuentes de libros · Suscripciones · Lectura en voz alta · Lectura local · Copia y sincronización

[![License](https://img.shields.io/badge/license-GPL--3.0-4a6fa5?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android%205.0%2B-3c8d5a?style=flat-square)](app/build.gradle)
[![Version](https://img.shields.io/badge/version-3.6.2-c08a3e?style=flat-square)](version.properties)
[![Build](https://img.shields.io/badge/build-GitHub%20Actions-6e6e6e?style=flat-square)](../../actions)

<sub>[简体中文](README.md) | [English](README.en.md) | [繁體中文](README.zh-TW.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | **Español** | [Português](README.pt.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [Русский](README.ru.md) | [हिन्दी](README.hi.md)</sub>

</div>

---

## Descripción general

A-Legado es un lector de Android basado en [gedoor/legado](https://github.com/gedoor/legado) (GPL-3.0). La app no incluye libros, suscripciones ni contenido audiovisual; solo ofrece análisis de reglas, maquetación, lectura en voz alta y gestión de datos locales. El usuario configura las fuentes y el contenido; los datos se guardan por defecto en el dispositivo.

## Funciones

- Fuentes de libros y suscripciones personalizables: importar/exportar, grupos y validación por lotes.
- Lectura de fuentes en línea y archivos locales TXT, EPUB, UMD, PDF y MOBI; reglas configurables de índice, reemplazo y diccionario.
- TTS del sistema y TTS HTTP en línea: varias voces, precarga y control con teclas multimedia.
- Estadísticas y objetivos de lectura, notas, temas de color e imágenes de fondo.
- Copia/restauración local y WebDAV; fuente de la interfaz del sistema o integrada.

## Idiomas

Sigue el sistema o elige manualmente entre 11 idiomas, con efecto inmediato: 简体中文, 繁體中文, English, Français, Deutsch, Español, Português, 日本語, 한국어, Русский, हिन्दी. Al seguir el sistema se detectan variantes regionales habituales; los idiomas no compatibles vuelven al inglés.

## Descarga

Versión actual: **v3.6.2**; requiere Android 5.0 o posterior. Los Assets de la versión de GitHub incluyen cinco APK (`universal`, `arm64-v8a`, `armeabi-v7a`, `x86_64`, `x86`), `SHA256SUMS.txt` y `mapping-appRelease.zip`.

No se incluye ninguna fuente. Importa solo fuentes que tengas derecho legal a usar.

## Compilación

Requisitos: JDK 17, Android SDK Platform 36, Gradle 8.14.4 (Wrapper incluido).

```bash
echo "sdk.dir=/path/to/Android/Sdk" > local.properties
# Opcional: configurar keystore.properties (storeFile / storePassword / keyAlias / keyPassword)
./gradlew :app:assembleAppRelease
```

En China continental, define `GRADLE_CN_MIRROR=1` para usar espejos. La versión se gestiona en `version.properties`; los flujos CI y Release están en `.github/workflows/`.

## Cumplimiento y licencia

- Este proyecto es una herramienta de lectura local y análisis de reglas; no incluye, aloja ni distribuye libros ni contenido audiovisual. El usuario es responsable de la legalidad de sus fuentes y su uso.
- Términos completos: [descargo bilingüe chino-inglés](app/src/main/assets/disclaimer.md).
- Publicado bajo **GPL-3.0**; avisos originales en `LICENSE` y `app/src/main/assets/LICENSE.md`; licencias de fuentes en `app/src/main/assets/字体说明.md`.
