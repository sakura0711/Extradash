可選的 dodge HUD 自訂圖示

如果下列檔案存在，HUD 會優先使用它們，而不是內建繪製的圓形指示器：

- dodge_icon_cooldown.png
- dodge_icon_ready.png

在冷卻中時，內建的灰色冷卻圓環仍會畫在 PNG 後方，方便玩家判讀順時針冷卻進度。
冷卻完成後，灰色背景圓會被移除，只保留 ready 狀態的 PNG。
PNG 會以置中方式顯示，並保留少量內縮，讓冷卻環仍然可見。

請把這兩個檔案放在以下資料夾：

assets/extradash/textures/gui/

目前程式預期圖示為 18x18 的正方形。
如果其中任一檔案不存在，該狀態會回退到內建圓形渲染。

建議的素材設定：

- 使用透明背景
- 圖示本體直接做成你想在遊戲中看到的顏色
- cooldown icon = 不可使用狀態
- ready icon = 可使用狀態

如果之後要改用不同尺寸的來源圖，請同步調整 ClientEvents.java 內的 HUD blit 邏輯。