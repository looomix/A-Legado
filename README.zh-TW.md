<div align="center">

<img src="app/src/main/res/drawable-nodpi/brand_logo.png" width="120" alt="A-Legado" />

# A-Legado

**一款安靜下來的閱讀器**

書源規則 · 訂閱 · 聽書 · 本地閱讀 · 同步備份

[![License](https://img.shields.io/badge/license-GPL--3.0-4a6fa5?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android%205.0%2B-3c8d5a?style=flat-square)](#下載)
[![Version](https://img.shields.io/badge/version-3.4.3-c08a3e?style=flat-square)](https://github.com/looomix/A-Legado)
[![Build](https://img.shields.io/badge/build-GitHub%20Actions-6e6e6e?style=flat-square)](../../actions)

<sub>[简体中文](README.md) | [English](README.en.md) | **繁體中文** | [Français](README.fr.md) | [Deutsch](README.de.md) | [Español](README.es.md) | [Português](README.pt.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [Русский](README.ru.md) | [हिन्दी](README.hi.md)</sub>

</div>

---

## 簡介

A-Legado 是一款 Android 本地閱讀器，基於開源專案 [gedoor/legado](https://github.com/gedoor/legado) 的架構最佳化而來。軟體本身不提供任何書籍或視聽內容，只提供規則解析、排版渲染、朗讀與資料管理能力：書源與訂閱由使用者自行匯入，內容來自使用者設定的第三方網站，資料全部保存在本機。

介面採用「暖紙 + 墨夜 + 鎏金」視覺體系，內建多款開源字型，介面字型預設跟隨系統。

> **English** — A-Legado is a local-first Android reader derived from [gedoor/legado](https://github.com/gedoor/legado) (GPL-3.0). It ships **no content**: it parses what you point it at with your own rules, stores everything on-device, and includes no telemetry, ads or analytics. Features: book sources & feeds, batch source validation with a report page, TTS with multiple voices, reading statistics and goals, notes, theme packs, backup/restore (local & WebDAV), in-app language switching (follow system + 11 languages), release automation. See the disclaimer for the terms of use.

## 功能特色

**書源與訂閱**

- 自訂書源、訂閱源，支援分組、排序、搜尋與多選管理，可匯入匯出並自動去重
- 書源除錯分步執行，支援複製原始回應與除錯日誌，日誌附每步耗時
- 目錄規則、替換淨化規則、字典規則均可設定，並隨備份一併匯出

**批次校驗**

- 書源管理頁進入多選（可全選）後點「校驗所選」，批次檢查網域 / 搜尋 / 發現 / 詳情 / 目錄 / 正文
- 可設定單源逾時與「遇到網頁驗證時跳過」（預設開啟），校驗過程內建攔截網頁音視訊，不會彈出網頁影片
- 校驗成功後保留書源並清理註解裡的歷史錯誤記錄；勾選「校驗後詢問處理失效書源」後，結束時會彈出依失敗原因分類計數的體檢報告
- 「校驗報告」頁可依失敗原因篩選、勾選批次停用或刪除、匯出報告，操作皆可復原
- 「失效」篩選只依書源分組比對，名稱、網址或註解中出現「失效」二字不會被誤篩

**閱讀與聽書**

- 翻頁動畫、字型字號、行距段距、背景與夜間模式；epub / txt / umd 本地書與離線快取
- 系統 TTS 與線上 HTTP TTS；線上 TTS 支援多音色（`speakVoice` 變數、角色音色對應）與下一章預先快取段落數
- 耳機 / 藍牙媒體鍵支援播放暫停、上一段 / 下一段與上下章

**統計、筆記與主題**

- 閱讀記錄頁顯示今日閱讀、每日目標進度、最近 7 天長條圖、活躍與連續閱讀天數、單書時長 Top5
- 讀書筆記：摘錄註記、依書檢視、分享、編輯刪除、匯出 Markdown
- 10 套預設主題，支援自訂配色與背景圖，主題包可匯出 / 匯入

**排版與字型**

- 介面字型預設跟隨系統（更換 ROM 字型後全介面隨之變化），可切換內建 Inter 並支援一般 / 偏粗字重
- 標題與數字使用 Newsreader / JetBrains Mono；中文閱讀字體內建霞鶩文楷，首次啟動自動解壓

**語言**

- 語言隨時切換，立即生效：跟隨系統 + 英語、簡體中文、繁體中文、法語、德語、西班牙語、葡萄牙語、日語、韓語、俄語、印地語，共 11 種語言
- 跟隨系統時自動識別系統語言及地區變體（如簡體 / 繁體中文、葡萄牙語巴西 / 歐洲變體），不受支援的系統語言回落至英文

**資料與安全**

- 無伺服器、無遙測、無廣告與統計 SDK
- WebDAV 與本地備份，還原前預覽資料筆數，資料庫寫入使用單一交易回滾
- 平板（sw600dp）書架與設定面板雙欄排列，書架支援緊湊網格

## 下載

| 安裝包 | 架構 | 適用裝置 |
| --- | --- | --- |
| `A-Legado_app_3.4.3_universal.apk` | 全架構 | 不確定機型時選它，體積最大 |
| `A-Legado_app_3.4.3_arm64-v8a.apk` | arm64-v8a | 近幾年的主流手機 |
| `A-Legado_app_3.4.3_armeabi-v7a.apk` | armeabi-v7a | 較舊的 32 位元裝置 |
| `A-Legado_app_3.4.3_x86_64.apk` | x86_64 | 模擬器、少數平板 |
| `A-Legado_app_3.4.3_x86.apk` | x86 | 舊版模擬器 |

安裝包發布於 GitHub 倉庫的發布頁面 Assets 中，需 Android 5.0 及以上。每個版本同時提供 `SHA256SUMS.txt` 與混淆對應檔 `mapping-appRelease.zip`，發布說明中附有簽章憑證 SHA-256 指紋，可用於核對下載來源。

首次啟動時書源清單為空，請透過「我的 → 書源管理 → 匯入」新增你自己擁有合法使用權的書源。

## 更新日誌

| 版本 | 變更摘要 |
| --- | --- |
| **未發布** | 新增應用內語言隨時切換：跟隨系統 + 英語、簡體中文、繁體中文、法語、德語、西班牙語、葡萄牙語、日語、韓語、俄語、印地語（共 11 種），補齊各語言翻譯；「關於」頁新增官方發布頁與聯絡信箱入口 |
| **3.4.3** | 新增完整的中英雙語免責聲明；移除內建的第三方訂閱與分享入口；重新整理 README |
| **3.4.2** | 修正「失效」篩選誤命中，改為只依分組比對；校驗成功後清理歷史錯誤註解；啟動圖示回歸經典「閱讀」造型 |
| **3.4.1** | 書源體檢報告升級為獨立頁面，支援依原因篩選、批次停用 / 刪除、匯出與復原 |
| **3.4** | 介面字型跟隨系統並可切內建 Inter；校驗跳過網頁驗證、攔截網頁音視訊；閱讀統計與每日目標；讀書筆記；主題包匯入匯出；聽書多音色與媒體鍵；備份單一交易與還原預覽 |
| **3.3** | 介面重構「暖紙 + 墨夜 + 鎏金」；內建開源字型；書源批次校驗；CI 自動發版 |

## 建置

環境：JDK 17、Android SDK Platform 36、Gradle 8.14.4（倉庫已帶 Wrapper）。

```bash
# 1. 指定 SDK 路徑
echo "sdk.dir=/path/to/Android/Sdk" > local.properties

# 2. 設定簽章（選用，未設定則產出未簽章包）
#    keystore.properties:
#      storeFile=../keystore/a-legado.jks
#      storePassword=******
#      keyAlias=alegado
#      keyPassword=******

# 3. 建置（同時產出 per-ABI 與 universal 共 5 個包）
./gradlew :app:assembleAppRelease
```

國內網路下載相依套件緩慢時，先設定環境變數 `GRADLE_CN_MIRROR=1` 再建置，即切換為國內鏡像優先（CI 始終走官方來源）。本機一鍵出包並產生校驗碼：`powershell -File scripts\build-release.ps1`。

版本號唯一來源是 `version.properties`（`versionName` / `versionCode`），Gradle 與 CI 均讀取該檔案。

## 持續整合

| 工作流程 | 觸發條件 | 內容 |
| --- | --- | --- |
| `CI` | push、Pull Request | 編譯 Release 變體 → 單元測試 → 品牌痕跡掃描；靜態檢查僅作提示 |
| `Release` | 推送 `v*` 標籤 | 還原簽章 → 建置 5 個包 → 收集校驗碼 → 建立 Release 並上傳資產 |

`Release` 需要倉庫 Secrets：`KEYSTORE_BASE64`、`KEYSTORE_PASSWORD`、`KEY_ALIAS`、`KEY_PASSWORD`。

## 專案結構

```text
app/                主模組（Kotlin，套件名 com.alegado.reader）
modules/book/       電子書解析（epub / umd）
modules/rhino/      Rhino JS 引擎封裝
modules/web/        Web 端書架（選用）
scripts/            發布腳本
```

內建字型的授權與來源見 `app/src/main/assets/字体说明.md`，均為 SIL Open Font License 1.1。

## 合規與免責

- 本專案是**本地閱讀工具**，不提供、不儲存、不分發任何書籍或視聽內容，也沒有內容伺服器；作者無法控制、也無法審核第三方網站的內容。
- 全部書源與訂閱規則由使用者自行匯入或撰寫，使用者應確保其合法性與自身行為的合法性，並自行承擔相應後果。
- 請支援正版。禁止將本軟體用於取得或散播侵權內容，禁止規避技術保護措施，禁止抓取或攻擊第三方網站。
- 權利人如認為本倉庫中的程式碼、文件或素材侵權，可透過 Issue 提交權屬證明與定位資訊，作者將依法處理。

完整條款（含使用者賠償、責任限制、開源授權與權利通知要求）見 **[免責聲明（中英雙語）](app/src/main/assets/disclaimer.md)**，應用內可在「我的 → 關於 → 免責聲明」檢視。該聲明不構成法律意見。

## 致謝

本專案基於 [gedoor/legado](https://github.com/gedoor/legado) 的開源專案最佳化而來，感謝原作者與社群貢獻者的付出，也感謝所有內建開源字型的作者。

## 授權

本專案包含基於 GPL-3.0 授權的開源專案衍生的程式碼，整體依 **GPL-3.0** 發布。原始著作權與授權聲明保留於 `LICENSE` 與 `app/src/main/assets/LICENSE.md`，請勿移除；再散布時請遵守 GPL-3.0 的相關義務。

This project contains derivative code from a GPL-3.0 licensed open-source project and is distributed under **GPL-3.0**. Original copyright and license notices are preserved in `LICENSE` and `app/src/main/assets/LICENSE.md` and must not be removed.