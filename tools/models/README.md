# 角色 3D 模型

遊戲裡的角色、果樹和夢境門都是用這裡的程式雕出來、再用 Blender Cycles 算成透明圖，放在 `app/src/main/assets/c/`。

```
pip install bpy scikit-image scipy pillow numpy     # Blender 5.x 的 Python 套件，不用另外裝 Blender
python job.py 0 1        # 植物（3 個等級 × 各動作）和殭屍；job.py 第幾份 共幾份，可以分開平行跑
python job2.py 0 1       # 殭屍走路的中間格、果樹
python portal.py         # 夢境門
python pack.py           # 加地面陰影、裁切、轉 WebP、寫 index.txt
```

- `kit.py`：雕塑（SDF）、材質、毛髮、燈光和攝影機；`plant.py`、`zombie.py`／`foes.py`：各角色
- 算好的原圖放在 `out/`（不進版控）；已經有的會跳過，只想重算某個角色就先刪掉它的檔案
