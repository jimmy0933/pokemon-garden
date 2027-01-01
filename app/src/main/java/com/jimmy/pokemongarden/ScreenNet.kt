package com.jimmy.pokemongarden

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

// Wi-Fi 對戰的開房、找房畫面。

fun Game.drawVsMode() {
    drawNight()
    topBar("雙人對戰", "title")
    val w = min(380.0, (W - 90.0) / 2.0)
    val h = 380.0
    val y = 110.0
    for (i in 0..1) {
        val x = (if (i > 0) CX + 15.0 else CX - 15.0 - w)
        val d = if (pressed(x, y, w, h)) 4.0 else 0.0
        val m = x + w / 2.0
        card(x, y + d, w, h, if (i > 0) rgb(0xDBE9FF) else rgb(0xFFE9C2))
        fun ph(a: Double, b: Double, s: Double) {
            box(a - 62.0 * s, b - 36.0 * s, 124.0 * s, 72.0 * s, 12.0, rgb(0x3A2553), 5.0)
            box(a - 52.0 * s, b - 28.0 * s, 104.0 * s, 56.0 * s, 6.0, (if (i > 0) rgb(0x8FB58A) else rgb(0x7D6BB5)), 3.0)
        }
        if (i == 0) {
            ph(m, y + 130.0 + d, 1.9)
            drawTower("lily", m - 48.0, y + 128.0 + d, 1.25, TO(t = G.t, look = 2.0))
            drawFoe("cap", m + 48.0, y + 130.0 + d, 1.2, G.t, FO(left = true))
        } else {
            ph(m - w * 0.25, y + 146.0 + d, 1.05)
            ph(m + w * 0.25, y + 146.0 + d, 1.05)
            drawTower("hydra", m - w * 0.25, y + 144.0 + d, 0.95, TO(t = G.t, look = 2.0))
            drawFoe("boss", m + w * 0.25, y + 146.0 + d, 0.95, G.t, FO(left = true))
            wifi(m, y + 92.0 + d, 1.0)
        }
        text(if (i > 0) "Wi-Fi 連線" else "同一台手機", m, y + 272.0 + d, 30.0, INK, "center")
        text(if (i > 0) "兩台手機連同一個 Wi-Fi 或熱點" else "左右兩邊各坐一人，一起按", m, y + 318.0 + d, 16.0, rgb(0x6A567A), "center")
        hit(x, y, w, h) {
            go {
                if (i > 0) {
                    netReset("idle")
                    G.scr = "net"
                } else {
                    G.score = a(0.0, 0.0)
                    G.scr = "vs"
                }
            }
        }
    }
}

fun Game.wifi(x: Double, y: Double, s: Double) {
    val n = floor(G.t * 2.5) % 4.0
    at(x, y, s) {
        a(10.0, 20.0, 30.0).eachI { r, i ->
            arc(0.0, 0.0, r, PI * 1.25, PI * 1.75, INK, 10.0)
            arc(0.0, 0.0, r, PI * 1.25, PI * 1.75, (if (i < n) BUTTER else -1), 5.0)
        }
        circ(0.0, 0.0, 5.0, BUTTER, 4.0)
    }
}

fun Game.drawNet() {
    drawNight()
    topBar("Wi-Fi 對戰", "vsmode")
    hit(18.0, 14.0, 50.0, 44.0) { if (NET.st == "idle") go { G.scr = "vsmode" } else netLeave() }
    val w = min(W - 60.0, 860.0)
    val x = CX - w / 2.0
    val y = 92.0
    val h = 400.0
    card(x, y, w, h)
    if (NET.st == "idle") {
        if (t(NET.msg)) {
            val q = textW(NET.msg, 16.0) + 36.0
            box(CX - q / 2.0, y + 22.0, q, 36.0, 12.0, rgb(0xFFD0D0), 3.5)
            text(NET.msg, CX, y + 41.0, 16.0, INK, "center")
        }
        drawTower("lily", CX - w * 0.23, y + 146.0, 1.7, TO(t = G.t, look = 3.0))
        drawFoe("slipper", CX + w * 0.23, y + 146.0, 1.6, G.t, FO(left = true))
        btn(CX - w * 0.23 - 130.0, y + 220.0, 260.0, 70.0, "開房間", { netHost() }, BUTTER, BO(size = 28.0))
        btn(CX + w * 0.23 - 130.0, y + 220.0, 260.0, 70.0, "找房間", { netFind() }, MINT, BO(size = 28.0))
        text("一台開房間，另一台找房間就會連上", CX, y + 330.0, 18.0, INK, "center")
        text("兩台要連同一個 Wi-Fi；沒有 Wi-Fi 時，一台開熱點給另一台連也可以", CX, y + 362.0, 15.0, rgb(0x6A567A), "center")
        return
    }
    if (NET.st == "host") {
        text((if (t(NET.msg)) NET.msg else "等待對方加入" + s(dots())), CX, y + 44.0, 22.0, INK, "center")
        wifi(CX, y + 116.0, 1.2)
        box(CX - 170.0, y + 146.0, 340.0, 130.0, 18.0, BUTTER, 6.0)
        text(roomName(NET.ip), CX, y + 176.0, 20.0, INK, "center")
        text("房號 " + s(roomNo(NET.ip)), CX, y + 228.0, 50.0, INK, "center")
        text("請對方按「找房間」，點你的房間；看不到就輸入房號", CX, y + 312.0, 17.0, INK, "center")
        text("連不上時：確認同一個 Wi-Fi，訪客網路常會擋手機互連，可改用熱點", CX, y + 346.0, 14.0, rgb(0x6A567A), "center")
        return
    }
    if ((NET.st == "join" || NET.st == "hi")) {
        wifi(CX, y + 190.0, 2.0)
        text("連線中…", CX, y + 260.0, 28.0, INK, "center")
        return
    }
    // 找房間：左邊清單、右邊輸入房號
    val lw = w * 0.54
    val rx = x + lw + 20.0
    val rw = w - lw - 44.0
    val ips = NET.rooms.keys.toList()
    text("附近的房間", x + 28.0, y + 34.0, 20.0, INK)
    wifi(x + lw - 26.0, y + 48.0, 0.7)
    if (!t(ips.len)) {
        drawFoe("clock", x + lw / 2.0, y + 190.0, 1.6, G.t, FO())
        text("正在找" + s(dots()), x + lw / 2.0, y + 280.0, 19.0, rgb(0x6A567A), "center")
    }
    ips.take(4).eachI { ip, i ->
        btn(x + 26.0, y + 66.0 + i * 78.0, lw - 44.0, 60.0, s(roomName(ip)) + "　房號 " + s(roomNo(ip)), { netJoin(ip) }, MINT, BO(size = 21.0))
    }
    box(rx, y + 18.0, rw, h - 40.0, 16.0, rgb(0xEFE4FF), 4.0)
    text("或輸入房號", rx + rw / 2.0, y + 42.0, 17.0, INK, "center")
    box(rx + 24.0, y + 60.0, rw - 48.0, 46.0, 10.0, -1, 4.0)
    text(NET.num.ifEmpty { "– – –" }, rx + rw / 2.0, y + 84.0, 28.0, (if (t(NET.num)) INK else rgb(0xB9AEC4)), "center")
    val bw = (rw - 48.0 - 16.0) / 3.0
    PAD.eachI { c, i ->
        val bx = rx + 24.0 + i % 3.0 * (bw + 8.0)
        val by = y + 120.0 + floor(i / 3.0) * 62.0
        val okk = netNumOk()
        btn(bx, by, bw, 46.0, (if (c == "←") "刪" else (if (c == "→") "加入" else c)), { netKey(c) }, (if (c == "→") BUTTER else (if (c == "←") rgb(0xF7A8C4) else -1)), BO(size = 19.0, off = (c == "→" && !okk)))
    }
}
