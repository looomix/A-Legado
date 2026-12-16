<p align="center">
  <img src="app/src/main/res/drawable-nodpi/brand_logo.png" width="150" alt="A-Legado" />
</p>

<h1 align="center">A-Legado</h1>

<p align="center">一款安静下来的阅读器 · A quieter reading app</p>

A-Legado 是一款 Android 本地阅读器：书源规则、订阅、朗读、缓存、同步等功能齐备，界面采用「暖纸 + 墨夜 + 鎏金」视觉体系，内置多款开源字体，沿用经典「阅读」图标。

> **English summary**: A-Legado is an Android local reader derived from the open-source project [gedoor/legado](https://github.com/gedoor/legado) (GPL-3.0). It keeps the original architecture and features (book sources, RSS, local books, TTS, backup/restore, WebDAV) while refining the UI, typography, built-in open-source fonts, source validation reports, reading statistics/goals, reading notes, theme packs and release automation. UI font follows the system font by default. No telemetry, no ads. See the Chinese sections below for details and the in-app disclaimer for terms.

## 特性

- **书源与订阅**：自定义书源、订阅源，支持书源分组、排序、搜索与多选管理；书源、订阅源可导入导出
- **规则**：目录规则、替换净化规则、字典规则均可配置，并随配置导出备份
- **书源校验**：在书源管理页进入多选（可全选）后点「校验所选」即可批量校验；校验项目（域名 / 搜索 / 发现 / 详情 / 目录 / 正文）、单个书源超时、以及「遇到网页验证时跳过」（默认开启）在「校验设置」里调整
  - 校验成功的书源会保留，并自动清掉书源注释里残留的历史错误记录；校验过程内置拦截网页音视频播放，不会弹出网页视频
  - 勾选「校验后询问处理失效书源」（默认关闭）后，校验结束会弹出按失败原因分类计数的体检报告，并询问如何处理失败书源：停用 / 删除 / 保留；停用只关闭启用开关，规则与分组保留；停用与删除都可一键撤销
  - 「校验报告」页可随时查看最近一次失败清单：按失败原因筛选、勾选后批量停用或删除、右上角导出（复制 / 保存并分享），已处理的条目自动移除
  - 「失效」筛选只按分组匹配：校验失败会写入「网站失效 / 搜索失效 / js失效 / 校验超时」等分组，名称、网址或注释里出现「失效」二字不会被误筛出来
  - 导入书源时自动合并同一批次的重复书源，更新已有书源时保留名称、分组与启用状态
- **书源调试**：分步调试支持复制原始响应与调试日志，日志带每步耗时
- **阅读体验**：翻页动画、字体字号、行距段距、背景与夜间模式、朗读（TTS）
- **阅读统计与目标**：阅读记录页展示今日阅读、每日目标进度、最近 7 天柱状图、活跃/连续阅读天数与单书时长 Top5
- **读书笔记**：选中正文文字可添加想法/摘录，按书查看、分享、编辑删除并导出 Markdown
- **听书**：系统 TTS 与在线 HTTP TTS；在线 TTS 支持多音色（脚本变量 `speakVoice`、角色:音色映射）与可配置的下一章预缓存段落数；耳机/蓝牙媒体键支持播放暂停、上一段/下一段与上下章
- **排版与字体**：界面字体默认跟随系统，可切换内置 Inter（支持常规/偏粗字重），标题与数字另用 Newsreader / JetBrains Mono；中文阅读字体内置霞鹜文楷，首次启动自动解包到字体目录，可在「阅读界面 → 字体」中选用；阅读字号默认跟随系统
- **主题**：10 套预设主题（纸白、暖砂、黛青、松墨、墨夜、深海、碳灰、A屏黑、夜间护眼、墨纸），支持自定义配色与背景图，并支持主题包导出/导入（`.alegado-theme.json`）
- **书架**：列表/网格多种列数、紧凑网格、书架分组；平板（sw600dp）书架设置双栏排布
- **本地与缓存**：epub / txt / umd 本地书，离线缓存与章节下载
- **同步备份**：WebDAV 备份与恢复、本地备份；恢复前预览数据条数并确认，数据库写入使用单事务回滚
- **无遥测**：不设服务端，不集成统计、广告、崩溃上报 SDK

## 下载

- 安装包（v3.4.2，Android 5.0+）：[Releases › 最新版本 › Assets](https://github.com/looomix/A-Legado/releases/latest)
- 通用包：`A-Legado_app_3.4.2_universal.apk`
- 按架构分包：`arm64-v8a` / `armeabi-v7a` / `x86_64` / `x86`（体积更小，按手机架构选一个即可）
- 每个版本附带 `SHA256SUMS.txt` 与混淆映射，下载后建议先核对校验和；Release 页面同时提供签名证书 SHA-256 指纹供校验安装包来源

包名 `com.alegado.reader`，应用名 A-Legado，签名证书 `CN=A-Legado`（SHA-256 `2c9c5278acf95eb8e82d1663465e37c3467dfacbcf6e4d31975222363caabb6a`）。

## 更新日志

<p align="center"><b>3.4.2</b></p>

<p align="center">修复「失效」筛选误命中，只按分组匹配 · 校验成功后清理历史错误注释 · 启动图标回归经典「阅读」造型 · 移除默认订阅源中的失效条目</p>

<p align="center"><b>3.4.1</b></p>

<p align="center">书源体检报告升级为独立页面：按失败原因筛选、勾选批量停用或删除、导出报告，操作可撤销</p>

<p align="center"><b>3.4</b></p>

<p align="center">界面字体跟随系统并可切内置 Inter · 校验跳过网页验证、拦截网页音视频 · 阅读统计与每日目标 · 读书笔记 · 主题包导入导出 · 听书多音色与媒体键 · 备份单事务与恢复预览 · 主题增至 10 套</p>

<p align="center"><b>3.3</b></p>

<p align="center">界面重构「暖纸 + 墨夜 + 鎏金」· 内置开源字体 · 书源批量校验 · CI 自动发版</p>

## 构建

环境：JDK 17、Android SDK Platform 36、Gradle 8.14.4（已带 Wrapper）。

```bash
# 1. 配置 SDK 路径
echo "sdk.dir=/path/to/Android/Sdk" > local.properties

# 2. 签名（可选，不配置则产出未签名包）
# keystore.properties
#   storeFile=../keystore/a-legado.jks
#   storePassword=******
#   keyAlias=alegado
#   keyPassword=******

# 3. 构建（同时产出 per-ABI 与 universal 共 5 个包）
./gradlew :app:assembleAppRelease
```

默认从官方仓库解析依赖。国内网络如遇下载缓慢，先设置环境变量 `GRADLE_CN_MIRROR=1` 再执行构建，即可切换为国内镜像优先（不影响 CI，CI 始终走官方源）。

本地一键出包（含 SHA256SUMS）：`powershell -File scripts\build-release.ps1`

版本号只需改 `version.properties`（`versionName` / `versionCode`），CI 与 Gradle 都读取它。

## 持续集成

- `CI`：推送与 PR 触发，依次执行 编译 → 单元测试 → 品牌痕迹扫描，静态检查作为提示
- `Release`：推送 `v*` 标签自动构建并发布，需要仓库 Secrets：`KEYSTORE_BASE64`、`KEYSTORE_PASSWORD`、`KEY_ALIAS`、`KEY_PASSWORD`

## 字体

内置字体的授权与来源见 `app/src/main/assets/字体说明.md`，均为 SIL Open Font License 1.1。

## 目录结构

```
app/                 主模块（Kotlin，包名 com.alegado.reader）
modules/book/        电子书解析（epub / umd）
modules/rhino/       Rhino JS 引擎封装
modules/web/         Web 端书架（可选）
```

## 免责声明 / Disclaimer

**中文**

1. 本软件为本地阅读工具，不提供、不存储、不分发任何图书或视听内容；所有内容均来自用户自行配置规则所访问的第三方网站。
2. 本软件按「现状」提供，不对第三方内容的合法性、准确性、可用性作任何担保。
3. 请支持正版。用户不得利用本软件获取或传播侵权内容，由此产生的法律责任由用户自行承担。
4. 在适用法律允许的最大范围内，作者与贡献者不对使用本软件造成的任何直接或间接损失承担责任。
5. 完整条款见应用内「关于 - 免责声明」与 `app/src/main/assets/disclaimer.md`。

**English**

1. This software is a local reading tool. It does not provide, host, or distribute any books or audiovisual content; all content comes from third-party websites accessed through rules configured by the user.
2. The software is provided "AS IS", without warranty of any kind regarding the legality, accuracy, or availability of third-party content.
3. Please support legitimate publications. Users must not use this software to obtain or disseminate infringing content; any resulting liability rests with the user.
4. To the maximum extent permitted by law, the author and contributors accept no liability for any direct or indirect loss arising from use of this software.
5. The full text is available in-app under About → Disclaimer and in `app/src/main/assets/disclaimer.md`.

## 致谢

本项目基于 [gedoor/legado](https://github.com/gedoor/legado) 的开源项目优化而来，感谢原作者与社区贡献者的付出。

## 许可 / License

本项目包含基于 GPL-3.0 许可的开源项目衍生代码，整体按 **GPL-3.0** 发布。原始著作权与许可声明保留于 `LICENSE` 与 `app/src/main/assets/LICENSE.md`，请勿移除。

This project contains derivative code from a GPL-3.0 licensed open-source project and is distributed under **GPL-3.0**. Original copyright and license notices are preserved in `LICENSE` and `app/src/main/assets/LICENSE.md` and must not be removed.
