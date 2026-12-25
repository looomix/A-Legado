<div align="center">

<img src="app/src/main/res/drawable-nodpi/brand_logo.png" width="120" alt="A-Legado" />

# A-Legado

**로컬 우선 Android 리더**

북 소스 규칙 · 피드 · 음성 읽기 · 로컬 독서 · 백업 및 동기화

[![License](https://img.shields.io/badge/license-GPL--3.0-4a6fa5?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android%205.0%2B-3c8d5a?style=flat-square)](app/build.gradle)
[![Version](https://img.shields.io/badge/version-3.6.3-c08a3e?style=flat-square)](version.properties)
[![Build](https://img.shields.io/badge/build-GitHub%20Actions-6e6e6e?style=flat-square)](../../actions)

<sub>[简体中文](README.md) | [English](README.en.md) | [繁體中文](README.zh-TW.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Español](README.es.md) | [Português](README.pt.md) | [日本語](README.ja.md) | **한국어** | [Русский](README.ru.md) | [हिन्दी](README.hi.md)</sub>

</div>

---

## 개요

A-Legado는 [gedoor/legado](https://github.com/gedoor/legado)(GPL-3.0)를 기반으로 수정한 Android 리더입니다. 앱에는 책, 피드, 오디오/비디오 콘텐츠가 포함되지 않으며 규칙 파싱, 독서 레이아웃, 음성 읽기, 로컬 데이터 관리만 제공합니다. 북 소스와 콘텐츠 출처는 사용자가 설정하며 데이터는 기본적으로 기기에 저장됩니다.

## 기능

- 사용자 지정 북 소스·피드: 가져오기/내보내기, 그룹 관리, 일괄 검증 지원.
- 온라인 소스 및 로컬 TXT, EPUB, UMD, PDF, MOBI 읽기 지원; 목차, 텍스트 치환, 사전 규칙 설정 가능.
- 시스템 TTS 및 온라인 HTTP TTS: 다중 음성, 미리 캐시, 미디어 키 제어 지원.
- 독서 통계와 목표, 노트, 테마 색상 및 배경 이미지.
- 로컬 및 WebDAV 백업/복원; UI 글꼴은 시스템 또는 내장 글꼴 선택 가능.

## 언어

시스템을 따르거나 11개 언어 중 수동으로 선택할 수 있으며 즉시 적용됩니다: 简体中文, 繁體中文, English, Français, Deutsch, Español, Português, 日本語, 한국어, Русский, हिन्दी. 시스템을 따를 때 일반적인 지역 변형을 자동으로 인식하고, 지원하지 않는 언어는 영어로 대체됩니다.

## 다운로드

현재 버전: **v3.6.3**, Android 5.0 이상. GitHub 릴리스 Assets에는 5개 APK(`universal`, `arm64-v8a`, `armeabi-v7a`, `x86_64`, `x86`)와 `SHA256SUMS.txt`, `mapping-appRelease.zip`이 포함됩니다.

북 소스는 포함되어 있지 않습니다. 합법적으로 사용할 권리가 있는 소스만 가져오세요.

## 빌드

환경: JDK 17, Android SDK Platform 36, Gradle 8.14.4(Wrapper 포함).

```bash
echo "sdk.dir=/path/to/Android/Sdk" > local.properties
# 선택 사항: keystore.properties 설정(storeFile / storePassword / keyAlias / keyPassword)
./gradlew :app:assembleAppRelease
```

중국 본토에서는 `GRADLE_CN_MIRROR=1`을 설정해 미러를 사용할 수 있습니다. 버전은 `version.properties`에서 관리하며 CI/Release 워크플로는 `.github/workflows/`에 있습니다.

## 준수 사항 및 라이선스

- 이 프로젝트는 로컬 독서 및 규칙 파싱 도구로, 책이나 오디오/비디오 콘텐츠를 포함·호스팅·배포하지 않습니다. 사용자는 소스와 사용 행위의 적법성을 직접 확인해야 합니다.
- 전체 약관은 [중국어·영어 면책 조항](app/src/main/assets/disclaimer.md)을 참조하세요.
- **GPL-3.0**으로 배포됩니다. 원저작권 및 라이선스 고지는 `LICENSE`와 `app/src/main/assets/LICENSE.md`, 내장 글꼴 라이선스는 `app/src/main/assets/字体说明.md`에 있습니다.
