# 可愛花園保衛戰：野生寶可夢來襲

類似《植物大戰殭屍》的可愛風塔防小遊戲：用 Q 版植物夥伴守護花園，擋下一波波野生寶可夢。
（個人同人作品，角色皆為程式繪製的簡化造型。）

## 玩法
- 點擊天上掉落、或向日葵寶寶產生的 ✨糖果 收集資源
- 點上方卡片 → 點草地種下夥伴；鏟子可移除植物
- 每條路有一台掃地機器人當最後防線；剩越多台，過關星星越多
- 右上角可暫停、切換 ×2 加速

## 特色
- **5 個關卡**：晴朗草原 → 花花田野 → 黃昏小路 → 星空夜晚 → 冠軍之路（卡比獸 Boss）
- **屬性相剋**：草／水／火／冰 射手打對屬性會「效果絕佳！」
- **8 種夥伴**：向日葵寶寶、豆豆射手、栗子牆、水泡射手（擊退）、土豆地雷、火焰射手（濺射）、櫻桃炸彈、雪花射手（減速）
- **9 種野生寶可夢**：小拉達、波波、走路草、小火龍、傑尼龜、皮卡丘、小拳石、鬼斯（會穿過植物）、卡比獸
- **寶可夢圖鑑**、過關星等、進度自動存檔、音效

## 建置
- 直接用瀏覽器開 `app/src/main/assets/index.html` 就能玩
- 推到 master：GitHub Actions 自動 build **debug APK**（Actions → Build check → Artifacts）
- **Release APK**：先在 repo 的 Settings → Secrets and variables → Actions 設定
  `KEYSTORE_BASE64`、`KEYSTORE_PASSWORD`、`KEY_ALIAS`、`KEY_PASSWORD`，
  再到 Actions → *Build release APK* → Run workflow。完成後會發佈到 Releases 的 `latest`（`PokemonGarden.apk`）
