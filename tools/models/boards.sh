#!/bin/bash
# 算 20 個戰場（已經有的會跳過）
mkdir -p fin nt pf
for k in town brick park plaza market dock maple snow star dream bamboo beach cave lav pond sakura desert sky aurora moon; do L="$L st0:$k st1:$k st2:$k bg:$k"; done
python board.py fin 1 $L
