# extradash

extradash 是一個以 Forge 1.20.1 為目標的獨立 dash 模組，採用固定 5 秒冷卻，支援可選動畫、可選雙擊輸入，以及位於快捷欄旁的冷卻 HUD。

## 來源註記

- 本專案以 Elenai Dodge 2 為基底進行整理與獨立維護。
- 原始專案 GitHub：[https://github.com/ElenaiDev/elenaidodge2.0](https://github.com/ElenaiDev/elenaidodge2.0)
- 本專案收錄的玩家閃避動畫資源，為 Elenai Dodge 2 原作者的作品。

## 功能特色

- 固定 5 秒 dash 冷卻時間
- 可選擇是否播放閃避動畫
- 可選擇使用雙擊移動鍵觸發 dash
- 可調整 dash 強度、垂直高度、是否允許空中使用，以及無敵幀
- 支援自訂 HUD PNG 圖示，說明見 `assets/extradash/textures/gui/README.txt`

## 安裝方式

- 需要 Minecraft Forge `1.20.1-47.4.18`
- 需要 Java 17
- 將編譯出的 jar 放入 Minecraft 的 `mods` 資料夾

主要輸出檔案：

- `build/libs/extradash-1.0.2.jar`
- `build/libs/extradash-1.0.2-all.jar`

## 設定檔

目前生效中的設定已整理於 [CONFIG_GUIDE_zh-TW.md](CONFIG_GUIDE_zh-TW.md)。

目前會載入的設定檔：

- `config/extradash-client.toml`
- `config/extradash-common.toml`

## 從原始碼建置

```powershell
./gradlew build
```

## 專案狀態

- 本 repository 為 `extradash` 的獨立程式碼與文件版本。
- 專案在獨立維護的同時，明確保留對 Elenai Dodge 2 的基底來源註記。
- 舊版羽毛、護甲重量、舊 HUD 分類與部分整合設定，已不屬於目前的設定面。

## 授權

[Creative Commons Attribution-NonCommercial-ShareAlike 3.0 Unported License](https://creativecommons.org/licenses/by-nc-sa/3.0/)
