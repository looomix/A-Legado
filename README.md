<p align="center">
  <img src="app/src/main/res/drawable-nodpi/brand_logo.png" width="150" alt="A-Legado" />
</p>

<h1 align="center">A-Legado</h1>

<p align="center">一款安静下来的阅读器 · A quieter reading app</p>

A-Legado 是一款 Android 本地阅读器：书源规则、订阅、朗读、缓存、同步等功能齐备，界面采用「暖纸 + 墨夜 + 鎏金」视觉体系，内置多款开源字体，沿用经典「阅读」图标。

## 特性

- **书源与订阅**：自定义书源、订阅源，支持书源分组、排序、搜索与多选管理；书源、订阅源可导入导出
- **规则**：目录规则、替换净化规则、字典规则均可配置，并随配置导出备份
- **书源校验**：在书源管理页进入多选（可全选）后点「校验所选」即可批量校验；校验项目（域名 / 搜索 / 发现 / 详情 / 目录 / 正文）与单个书源超时在「校验设置」里调整
  - 校验成功的书源会保留
  - 勾选「校验后询问处理失效书源」（默认关闭）后，校验结束会给出按失败原因分类计数的体检报告，并询问如何处理校验失败的书源：停用 / 删除 / 保留；停用只关闭启用开关，规则与分组保留；停用与删除都可一键撤销
- **阅读体验**：翻页动画、字体字号、行距段距、背景与夜间模式、朗读（TTS）
- **排版与字体**：界面字体内置 Inter / Newsreader / JetBrains Mono；中文阅读字体内置霞鹜文楷，首次启动自动解包到字体目录，可在「阅读界面 → 字体」中选用
- **主题**：8 套预设主题（纸白、暖砂、黛青、松墨、墨夜、深海、碳灰、A屏黑），支持自定义配色与背景图
- **本地与缓存**：epub / txt / umd 本地书，离线缓存与章节下载
- **同步备份**：WebDAV 备份与恢复、本地备份
- **无遥测**：不设服务端，不集成统计、广告、崩溃上报 SDK

## 下载

- 安装包（v3.3，Android 5.0+）：[Releases › 最新版本 › Assets](https://github.com/looomix/A-Legado/releases/latest)
- 通用包：`A-Legado_app_3.3_universal.apk`
- 按架构分包：`arm64-v8a` / `armeabi-v7a` / `x86_64` / `x86`（体积更小，按手机架构选一个即可）
- 每个版本附带 `SHA256SUMS.txt` 与混淆映射，下载后建议先核对校验和

包名 `com.alegado.reader`，应用名 A-Legado，签名证书 `CN=A-Legado`（SHA-256 `2c9c5278acf95eb8e82d1663465e37c3467dfacbcf6e4d31975222363caabb6a`）。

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
