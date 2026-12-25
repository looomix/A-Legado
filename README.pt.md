<div align="center">

<img src="app/src/main/res/drawable-nodpi/brand_logo.png" width="120" alt="A-Legado" />

# A-Legado

**Um leitor Android com foco no local**

Fontes de livros · Assinaturas · Leitura em voz alta · Leitura local · Backup e sincronização

[![License](https://img.shields.io/badge/license-GPL--3.0-4a6fa5?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android%205.0%2B-3c8d5a?style=flat-square)](app/build.gradle)
[![Version](https://img.shields.io/badge/version-3.6.3-c08a3e?style=flat-square)](version.properties)
[![Build](https://img.shields.io/badge/build-GitHub%20Actions-6e6e6e?style=flat-square)](../../actions)

<sub>[简体中文](README.md) | [English](README.en.md) | [繁體中文](README.zh-TW.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Español](README.es.md) | **Português** | [日本語](README.ja.md) | [한국어](README.ko.md) | [Русский](README.ru.md) | [हिन्दी](README.hi.md)</sub>

</div>

---

## Visão geral

A-Legado é um leitor Android baseado em [gedoor/legado](https://github.com/gedoor/legado) (GPL-3.0). O app não inclui livros, assinaturas nem conteúdo de áudio/vídeo; oferece apenas análise de regras, layout de leitura, leitura em voz alta e gerenciamento de dados locais. O usuário configura as fontes e o conteúdo; os dados ficam por padrão no aparelho.

## Recursos

- Fontes de livros e assinaturas personalizáveis: importar/exportar, grupos e validação em lote.
- Leitura de fontes online e arquivos locais TXT, EPUB, UMD, PDF e MOBI; regras configuráveis de sumário, substituição e dicionário.
- TTS do sistema e TTS HTTP online: várias vozes, pré-cache e controle por teclas de mídia.
- Estatísticas e metas de leitura, notas, temas de cores e imagens de fundo.
- Backup/restauração local e via WebDAV; fonte da interface do sistema ou integrada.

## Idiomas

Siga o sistema ou escolha manualmente entre 11 idiomas, com efeito imediato: 简体中文, 繁體中文, English, Français, Deutsch, Español, Português, 日本語, 한국어, Русский, हिन्दी. Ao seguir o sistema, variantes regionais comuns são reconhecidas automaticamente; idiomas não suportados usam inglês.

## Download

Versão atual: **v3.6.3**; requer Android 5.0 ou superior. Os Assets do release no GitHub incluem cinco APKs (`universal`, `arm64-v8a`, `armeabi-v7a`, `x86_64`, `x86`), `SHA256SUMS.txt` e `mapping-appRelease.zip`.

Nenhuma fonte é incluída. Importe apenas fontes que você tenha direito legal de usar.

## Compilação

Requisitos: JDK 17, Android SDK Platform 36, Gradle 8.14.4 (Wrapper incluído).

```bash
echo "sdk.dir=/path/to/Android/Sdk" > local.properties
# Opcional: configurar keystore.properties (storeFile / storePassword / keyAlias / keyPassword)
./gradlew :app:assembleAppRelease
```

Na China continental, defina `GRADLE_CN_MIRROR=1` para usar espelhos. A versão é gerenciada em `version.properties`; os fluxos de CI e Release ficam em `.github/workflows/`.

## Conformidade e licença

- Este projeto é uma ferramenta de leitura local e análise de regras; não inclui, hospeda nem distribui livros ou conteúdo audiovisual. O usuário é responsável pela legalidade das fontes e do uso.
- Termos completos: [aviso bilíngue chinês-inglês](app/src/main/assets/disclaimer.md).
- Publicado sob **GPL-3.0**; avisos originais em `LICENSE` e `app/src/main/assets/LICENSE.md`; licenças das fontes em `app/src/main/assets/字体说明.md`.
