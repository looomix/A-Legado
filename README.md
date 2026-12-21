<div align="center">

<img src="app/src/main/res/drawable-nodpi/brand_logo.png" width="120" alt="A-Legado" />

# A-Legado

**一款安静下来的阅读器**

书源规则 · 订阅 · 听书 · 本地阅读 · 同步备份

[![License](https://img.shields.io/badge/license-GPL--3.0-4a6fa5?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android%205.0%2B-3c8d5a?style=flat-square)](#下载)
[![Version](https://img.shields.io/badge/version-3.4.3-c08a3e?style=flat-square)](https://github.com/looomix/A-Legado)
[![Build](https://img.shields.io/badge/build-GitHub%20Actions-6e6e6e?style=flat-square)](../../actions)

<sub>**简体中文** | [English](README.en.md) | [繁體中文](README.zh-TW.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Español](README.es.md) | [Português](README.pt.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [Русский](README.ru.md) | [हिन्दी](README.hi.md)</sub>

</div>

---

## 简介

A-Legado 是一款 Android 本地阅读器，基于开源项目 [gedoor/legado](https://github.com/gedoor/legado) 的架构优化而来。软件本身不提供任何书籍或视听内容，只提供规则解析、排版渲染、朗读与数据管理能力：书源与订阅由使用者自行导入，内容来自使用者配置的第三方网站，数据全部保存在本机。

界面采用「暖纸 + 墨夜 + 鎏金」视觉体系，内置多款开源字体，界面字体默认跟随系统。

> **English** — A-Legado is a local-first Android reader derived from [gedoor/legado](https://github.com/gedoor/legado) (GPL-3.0). It ships **no content**: it parses what you point it at with your own rules, stores everything on-device, and includes no telemetry, ads or analytics. Features: book sources & feeds, batch source validation with a report page, TTS with multiple voices, reading statistics and goals, notes, theme packs, backup/restore (local & WebDAV), in-app language switching (follow system + 11 languages: English, Simplified Chinese, Traditional Chinese, French, German, Spanish, Portuguese, Japanese, Korean, Russian, Hindi), release automation. See the disclaimer for the terms of use.

## 特性

**书源与订阅**

- 自定义书源、订阅源，支持分组、排序、搜索与多选管理，可导入导出并自动去重
- 书源调试分步执行，支持复制原始响应与调试日志，日志带每步耗时
- 目录规则、替换净化规则、字典规则均可配置，并随备份一并导出

**批量校验**

- 书源管理页进入多选（可全选）后点「校验所选」，批量检查域名 / 搜索 / 发现 / 详情 / 目录 / 正文
- 可设置单源超时与「遇到网页验证时跳过」（默认开启），校验过程内置拦截网页音视频，不会弹出网页视频
- 校验成功后保留书源并清理注释里的历史错误记录；勾选「校验后询问处理失效书源」后，结束时会弹出按失败原因分类计数的体检报告
- 「校验报告」页可按失败原因筛选、勾选批量停用或删除、导出报告，操作均可撤销
- 「失效」筛选只按书源分组匹配，名称、网址或注释中出现「失效」二字不会被误筛

**阅读与听书**

- 翻页动画、字体字号、行距段距、背景与夜间模式；epub / txt / umd 本地书与离线缓存
- 系统 TTS 与在线 HTTP TTS；在线 TTS 支持多音色（`speakVoice` 变量、角色音色映射）与下一章预缓存段落数
- 耳机 / 蓝牙媒体键支持播放暂停、上一段 / 下一段与上下章

**统计、笔记与主题**

- 阅读记录页展示今日阅读、每日目标进度、最近 7 天柱状图、活跃与连续阅读天数、单书时长 Top5
- 读书笔记：摘录批注、按书查看、分享、编辑删除、导出 Markdown
- 10 套预设主题，支持自定义配色与背景图，主题包可导出 / 导入

**排版与字体**

- 界面字体默认跟随系统（更换 ROM 字体后全界面随之变化），可切换内置 Inter 并支持常规 / 偏粗字重
- 标题与数字使用 Newsreader / JetBrains Mono；中文阅读字体内置霞鹜文楷，首次启动自动解包

**语言**

- 语言随时切换，立即生效：跟随系统 + 英语、简体中文、繁体中文、法语、德语、西班牙语、葡萄牙语、日语、韩语、俄语、印地语，共 11 种语言
- 跟随系统时自动识别系统语言及地区变体（如简体 / 繁体中文、葡萄牙语巴西 / 欧洲变体），不受支持的系统语言回落到英文

**数据与安全**

- 无服务端、无遥测、无广告与统计 SDK
- WebDAV 与本地备份，恢复前预览数据条数，数据库写入使用单事务回滚
- 平板（sw600dp）书架与设置面板双栏排布，书架支持紧凑网格

## 下载

| 安装包 | 架构 | 适用设备 |
| --- | --- | --- |
| `A-Legado_app_3.4.3_universal.apk` | 全架构 | 不确定机型时选它，体积最大 |
| `A-Legado_app_3.4.3_arm64-v8a.apk` | arm64-v8a | 近几年的主流手机 |
| `A-Legado_app_3.4.3_armeabi-v7a.apk` | armeabi-v7a | 老旧 32 位设备 |
| `A-Legado_app_3.4.3_x86_64.apk` | x86_64 | 模拟器、少数平板 |
| `A-Legado_app_3.4.3_x86.apk` | x86 | 旧版模拟器 |

安装包发布于 GitHub 仓库的发布页面 Assets 中，需 Android 5.0 及以上。每个版本同时提供 `SHA256SUMS.txt` 与混淆映射 `mapping-appRelease.zip`，发布说明中附有签名证书 SHA-256 指纹，可用于核对下载来源。

首次启动时书源列表为空，请通过「我的 → 书源管理 → 导入」添加你自己拥有合法使用权的书源。

## 更新日志

| 版本 | 变更摘要 |
| --- | --- |
| **未发布** | 新增应用内语言随时切换：跟随系统 + 英语、简体中文、繁体中文、法语、德语、西班牙语、葡萄牙语、日语、韩语、俄语、印地语（共 11 种），补齐各语言翻译；「关于」页新增官方发布页与联系邮箱入口 |
| **3.4.3** | 新增完整的中英双语免责声明；移除内置的第三方订阅与分享入口；重新整理 README |
| **3.4.2** | 修复「失效」筛选误命中，改为只按分组匹配；校验成功后清理历史错误注释；启动图标回归经典「阅读」造型 |
| **3.4.1** | 书源体检报告升级为独立页面，支持按原因筛选、批量停用 / 删除、导出与撤销 |
| **3.4** | 界面字体跟随系统并可切内置 Inter；校验跳过网页验证、拦截网页音视频；阅读统计与每日目标；读书笔记；主题包导入导出；听书多音色与媒体键；备份单事务与恢复预览 |
| **3.3** | 界面重构「暖纸 + 墨夜 + 鎏金」；内置开源字体；书源批量校验；CI 自动发版 |

## 构建

环境：JDK 17、Android SDK Platform 36、Gradle 8.14.4（仓库已带 Wrapper）。

```bash
# 1. 指定 SDK 路径
echo "sdk.dir=/path/to/Android/Sdk" > local.properties

# 2. 配置签名（可选，不配置则产出未签名包）
#    keystore.properties:
#      storeFile=../keystore/a-legado.jks
#      storePassword=******
#      keyAlias=alegado
#      keyPassword=******

# 3. 构建（同时产出 per-ABI 与 universal 共 5 个包）
./gradlew :app:assembleAppRelease
```

国内网络下载依赖缓慢时，先设置环境变量 `GRADLE_CN_MIRROR=1` 再构建，即切换为国内镜像优先（CI 始终走官方源）。本地一键出包并生成校验和：`powershell -File scripts\build-release.ps1`。

版本号唯一来源是 `version.properties`（`versionName` / `versionCode`），Gradle 与 CI 均读取该文件。

## 持续集成

| 工作流 | 触发条件 | 内容 |
| --- | --- | --- |
| `CI` | push、Pull Request | 编译 Release 变体 → 单元测试 → 品牌痕迹扫描；静态检查仅作提示 |
| `Release` | 推送 `v*` 标签 | 还原签名 → 构建 5 个包 → 收集校验和 → 创建 Release 并上传资产 |

`Release` 需要仓库 Secrets：`KEYSTORE_BASE64`、`KEYSTORE_PASSWORD`、`KEY_ALIAS`、`KEY_PASSWORD`。

## 项目结构

```text
app/                主模块（Kotlin，包名 com.alegado.reader）
modules/book/       电子书解析（epub / umd）
modules/rhino/      Rhino JS 引擎封装
modules/web/        Web 端书架（可选）
scripts/            发布脚本
```

内置字体的授权与来源见 `app/src/main/assets/字体说明.md`，均为 SIL Open Font License 1.1。

## 合规与免责

- 本项目是**本地阅读工具**，不提供、不存储、不分发任何书籍或视听内容，也没有内容服务器；作者无法控制、也无法审核第三方网站的内容。
- 全部书源与订阅规则由使用者自行导入或编写，使用者应确保其合法性与自身行为的合法性，并自行承担相应后果。
- 请支持正版。禁止将本软件用于获取或传播侵权内容，禁止规避技术保护措施，禁止抓取或攻击第三方网站。
- 权利人如认为本仓库中的代码、文档或素材侵权，可通过 Issue 提交权属证明与定位信息，作者将依法处理。

完整条款（含用户赔偿、责任限制、开源许可与权利通知要求）见 **[免责声明（中英双语）](app/src/main/assets/disclaimer.md)**，应用内可在「我的 → 关于 → 免责声明」查看。该声明不构成法律意见。

## 致谢

本项目基于 [gedoor/legado](https://github.com/gedoor/legado) 的开源项目优化而来，感谢原作者与社区贡献者的付出，也感谢所有内置开源字体的作者。

## 许可

本项目包含基于 GPL-3.0 许可的开源项目衍生的代码，整体按 **GPL-3.0** 发布。原始著作权与许可声明保留于 `LICENSE` 与 `app/src/main/assets/LICENSE.md`，请勿移除；再分发时请遵守 GPL-3.0 的相关义务。

This project contains derivative code from a GPL-3.0 licensed open-source project and is distributed under **GPL-3.0**. Original copyright and license notices are preserved in `LICENSE` and `app/src/main/assets/LICENSE.md` and must not be removed.
