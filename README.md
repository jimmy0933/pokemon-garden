# 宵夜小鎮

原創可愛風路線塔防。夢遊殭屍聞到香味，沿著小路來偷吃蛋糕；用甜點把牠們餵飽，牠們就會回去睡覺。

## 玩法
- 點卡片再點空地（或直接拖曳）放甜點；點已放好的甜點可升級（最高 3 級）或收回
- 口味：甜／冰／鹹／酸，餵到殭屍的最愛有 1.5 倍效果
- 蛋糕被吃光就輸了；提早開門會多給砂糖

## 內容
- 10 個店面，每關路線不同；8 種甜點夥伴；9 種夢遊殭屍（含 Boss 大胃王）
- 難度：輕鬆、普通、困難、惡夢，以及可調四個項目的自訂；星星依難度分開記錄
- 圖鑑、自動存檔、原創音樂、×1～×3 速度

## 程式
`app/src/main/assets/`：`data.js`（數值與聲音）、`art.js`（繪圖）、`game.js`（規則）、`ui.js`（畫面與輸入）。用瀏覽器開 `index.html` 就能玩。

## 建置
- 推到 master：自動 build debug APK
- 正式版：設定 `KEYSTORE_BASE64`、`KEYSTORE_PASSWORD`、`KEY_ALIAS`、`KEY_PASSWORD` 四個 secrets 後，手動執行 *Build release APK*，會發佈到 Releases 的 `latest`
