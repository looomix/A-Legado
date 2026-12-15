# A-Legado

> 一款安静下来的阅读器 · A quieter reading app

A-Legado 是一款 Android 本地阅读器：书源规则、订阅、听书、缓存、同步等功能齐备，界面采用「暖沙 + 墨金」视觉体系与全新品牌图标。

## 特性

- **书源与订阅**：自定义书源、订阅源、目录规则、替换净化规则，导入导出互通
- **书源校验**：批量校验书源，可开启「校验失败后提示删除」——成功的书源保留，失败的询问一次是否删除，删除后可撤销
- **阅读体验**：翻页动画、字体字号、行距段距、背景与夜间模式、朗读（TTS）与听书
- **本地与缓存**：epub / txt / umd 本地书、离线缓存、章节下载
- **同步备份**：WebDAV 备份与恢复、本地备份、书源与配置导入导出
- **无遥测**：不设服务端，不集成统计、广告、崩溃上报 SDK

## 下载

- 安装包（v1.0.1，Android 7.0+）：[Releases › v1.0.1 › Assets](../../releases/download/v1.0.1/A-Legado_v1.0.1.apk)
- 发行说明：[Releases › v1.0.1](../../releases/tag/v1.0.1)
- 校验（SHA-256）：`274C2A9C84B3493E211119557AC5A396451E573A3EAEBC7115D0359B0EF358B1`

包名 `com.alegado.reader`，应用名 A-Legado，签名证书 `CN=A-Legado`（SHA-256 `2c9c5278acf95eb8e82d1663465e37c3467dfacbcf6e4d31975222363caabb6a`）。

## 构建

环境：JDK 17、Android SDK Platform 36、Gradle 8.14.4。

```bash
# 1. 配置 SDK 路径
echo "sdk.dir=/path/to/Android/Sdk" > local.properties

# 2. 签名（可选，不配置则产出未签名包）
# keystore.properties
#   storeFile=../keystore/a-legado.jks
#   storePassword=******
#   keyAlias=alegado
#   keyPassword=******

# 3. 构建
./gradlew :app:assembleRelease
```

产物路径：`app/build/outputs/apk/app/release/`。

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

## 许可 / License

本项目包含基于 GPL-3.0 许可的开源项目衍生代码，整体按 **GPL-3.0** 发布。原始著作权与许可声明保留于 `LICENSE` 与 `app/src/main/assets/LICENSE.md`，请勿移除。

This project contains derivative code from a GPL-3.0 licensed open-source project and is distributed under **GPL-3.0**. Original copyright and license notices are preserved in `LICENSE` and `app/src/main/assets/LICENSE.md` and must not be removed.