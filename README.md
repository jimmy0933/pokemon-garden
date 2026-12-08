# 可愛花園保衛戰：殭屍來襲

類似《植物大戰殭屍》的可愛風塔防小遊戲：用 Q 版植物夥伴守護花園，擋下一波波呆萌殭屍。

## 玩法
- 點擊天上掉落、或向日葵寶寶產生的 ✨糖果 收集資源
- 點上方卡片 → 點草地種下夥伴；鏟子可移除植物
- 每條路有一台掃地機器人當最後防線；剩越多台，過關星星越多
- 右上角可暫停、切換 ×2 加速

## 特色
- **10 個關卡**：晴朗草原 → 小小菜園 → 花花田野 → 蘑菇森林 → 黃昏小路（殭屍王初登場）→ 沙灘海邊 → 秋天楓林 → 雪花山丘 → 星空夜晚 → 殭屍王之路
- 每關都有自己的場景（飄雪、落葉、螢火蟲、花瓣…），夥伴逐關解鎖
- **屬性相剋**：草／水／火／冰 射手打對屬性會「效果絕佳！」
- **8 種夥伴**：向日葵寶寶、豆豆射手、栗子牆、水泡射手（擊退）、土豆地雷、火焰射手（濺射）、櫻桃炸彈、雪花射手（減速）
- **9 種殭屍**：普通殭屍、氣球殭屍、花盆殭屍、火把殭屍、潛水殭屍、電電殭屍、鐵桶殭屍、幽靈殭屍（會穿過植物）、殭屍王
- **殭屍圖鑑＋植物圖鑑**、冒險地圖、過關星等、進度自動存檔
- 背景音樂與音效（可分別開關）、新手教學提示、轉場與過關動畫

## 建置
- 直接用瀏覽器開 `app/src/main/assets/index.html` 就能玩
- 推到 master：GitHub Actions 自動 build **debug APK**（Actions → Build check → Artifacts）
- **Release APK**：先在 repo 的 Settings → Secrets and variables → Actions 設定
  `KEYSTORE_BASE64`、`KEYSTORE_PASSWORD`、`KEY_ALIAS`、`KEY_PASSWORD`，
  再到 Actions → *Build release APK* → Run workflow。完成後會發佈到 Releases 的 `latest`（`PokemonGarden.apk`）
