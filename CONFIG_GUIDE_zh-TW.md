# extradash 設定整理

來源註記：

- 本專案以 Elenai Dodge 2 為基底進行整理與獨立維護。
- 原始專案 GitHub：<https://github.com/ElenaiDev/elenaidodge2.0>
- 目前收錄的 dodge 動畫資源為 Elenai Dodge 2 原作者的作品。

本文件涵蓋現行版全部已註冊的 TOML 設定項。目前真正會被載入的設定檔只有兩個：

- `config/extradash-client.toml`
- `config/extradash-common.toml`

對應的註冊位置在 `src/main/java/com/extradash/Extradash.java`。

## 1. 設定作用範圍

### `extradash-client.toml`

- 性質：本地客戶端設定
- 影響範圍：只影響你自己的輸入方式與畫面表現
- 目前包含：動畫顯示、雙擊輸入模式、雙擊時間窗

### `extradash-common.toml`

- 性質：世界 / 伺服器端設定
- 影響範圍：影響實際 dash 行為
- 目前包含：無敵幀、水平位移強度、垂直高度、是否允許空中 dash

### 會同步到客戶端的 common 設定

玩家加入世界時，伺服器會把下面 3 項設定同步到客戶端，用來確保客戶端位移預覽與實際邏輯一致：

- `Dodge Strength`
- `Dodge Height`
- `Dodge Whilst Airborne`

`Invincibility Ticks` 是伺服器側戰鬥邏輯，沒有對應的客戶端同步顯示需求。

## 2. Client 設定

檔案：`config/extradash-client.toml`

### `Dodge Animations`

- 類型：布林值
- 預設值：`true`
- 作用：是否播放翻滾 / dash 動畫。
- 影響：只影響客戶端顯示，不會改變實際位移、冷卻或無敵時間。

### `Double Tap Mode`

- 類型：布林值
- 預設值：`false`
- 作用：啟用後，可以透過雙擊移動鍵來觸發閃避。
- 關閉時：使用綁定的 dash 按鍵觸發。

### `Double Tap Ticks`

- 類型：整數
- 預設值：`215`
- 實際意義：雙擊判定時間窗。
- 實作細節：目前程式是用系統時間 `System.currentTimeMillis()` 比較，所以這個值實際上是「毫秒」，不是 Minecraft game tick。
- 例子：`215` 代表約 0.215 秒內第二次按下才算雙擊成功。
- 注意：只有在 `Double Tap Mode = true` 時才有作用。

## 3. Common 設定

檔案：`config/extradash-common.toml`

### `Invincibility Ticks`

- 類型：整數
- 預設值：`6`
- 作用：閃避後給玩家幾 tick 無敵時間。
- 換算：20 tick = 1 秒，所以 6 tick 約為 0.3 秒。

### `Dodge Strength`

- 類型：小數
- 預設值：`0.25`
- 作用：控制 dash 的水平位移強度。
- 建議：這個值偏敏感，改太高可能會讓手感過頭。

### `Dodge Height`

- 類型：小數
- 預設值：`0.2`
- 作用：控制 dash 時附帶的垂直抬升高度。
- 影響：值越高，角色越有「往上彈」的感覺。

### `Dodge Whilst Airborne`

- 類型：布林值
- 預設值：`false`
- 作用：是否允許玩家在空中使用 dash。

## 4. 目前固定、不是設定檔項目的內容

下面這些內容在現行版裡不是 TOML 可配置項，而是寫死在程式裡：

- 冷卻時間固定為 100 tick，也就是 5 秒。
- 飢餓值必須大於 6 才能使用 dash。
- 玩家在格擋、潛行、游泳、乘坐載具、開啟 GUI 時不能 dash。
- HUD 的位置、圓形冷卻顯示、按鍵框樣式、PNG 圖示讀取，都是程式 / 資源行為，不是設定檔切換。

## 5. 舊版遺留教學中已不再適用的設定分類

如果你手上的舊教學還列出下面這些分類，它描述的是基底專案較早期版本中已刪除或不再暴露的功能，不適用於 extradash 現行版：

- `hud`
- `feathers`
- `weights`
- `integration`
- 大部分 `misc`
- 與護甲重量、羽毛消耗、羽毛回復、工具提示、教學提示、Tough As Nails 聯動有關的設定
- 與 HUD 偏移、HUD 淡出、羽毛條顯示相關的設定
- `Forwards Double Tap` 這類更細的舊版輸入設定

## 6. 文件覆蓋範圍

如果你現在只想知道「有哪些設定真的有作用」，答案就是這 7 項：

1. `Dodge Animations`
2. `Double Tap Mode`
3. `Double Tap Ticks`
4. `Invincibility Ticks`
5. `Dodge Strength`
6. `Dodge Height`
7. `Dodge Whilst Airborne`

除此之外，其餘舊版教學裡常見的羽毛、重量、整合、舊 HUD 分類，都不是現行 extradash 的設定面。