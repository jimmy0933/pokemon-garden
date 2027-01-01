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

// 主要畫面：標題、地圖、設定。

fun Game.btn(x: Double, y: Double, w: Double, h: Double, s: String, fn: () -> Unit, c: Int, o: BO = BO()) {
    val d = if (pressed(x, y, w, h)) 4.0 else 0.0
    box(x, y + 5.0, w, h, 14.0, INK, 5.0)
    box(x, y + d, w, h, 14.0, (if (o.off) rgb(0xCFC5D6) else c), 5.0)
    ctx.fillStyle = rgba(0xFFFFFF, 0.35)
    ctx.fillRect(x + 12.0, y + d + 5.0, w - 24.0, 3.0)
    o.icon?.let { at(x + (if (t(s)) 26.0 else w / 2.0), y + h / 2.0 + d, 1.0) { it(1.0) } }
    if (t(s)) {
        text(s, x + w / 2.0 + (if (o.icon != null) 13.0 else 0.0), y + h / 2.0 + d + 1.0, o.size, INK, "center")
    }
    hit(x, y, w, h) { fn() }
}

fun Game.card(x: Double, y: Double, w: Double, h: Double, c: Int = CREAM) {
    box(x + 3.0, y + 7.0, w, h, 20.0, rgba(0x140820, 0.45))
    box(x, y, w, h, 20.0, c, 6.0)
}

fun Game.topBar(s: String, back: String) {
    btn(18.0, 14.0, 50.0, 44.0, "", to(back), CREAM, BO(icon = ICON.back))
    text(s, CX, 38.0, 30.0, -1, "center", INK)
}

fun Game.drawTitle() {
    drawNight()
    val t = G.t
    text("晚安花園", CX, 122.0 + sin(t * 1.6) * 4.0, 96.0, BUTTER, "center", INK)
    text("用花草的香氣，哄夢遊殭屍回去睡覺", CX, 206.0, 22.0, -1, "center", INK)
    listOf("cap", "umbrella", "ghost", "tramp", "bed").eachI { k, i ->
        val p = (t * 26.0 + i * (CX - 60.0) / 5.0) % (CX - 60.0)
        drawFoe(k, W + 50.0 - p, 520.0, 1.35, t + i, FO(left = true))
    }
    listOf("taro", "lily", "mint", "hydra", "puff").eachI { k, i ->
        drawTower(k, CX - 130.0 - i * min(82.0, (CX - 150.0) / 5.0), 520.0 + i % 2.0 * 10.0, 1.25, TO(t = t + i, rec = (if (((t * 0.8 + i * 0.37) % 2.0 < 0.16 && t(i))) 0.1 else 0.0)))
    }
    at(CX, 552.0, 1.0) { fastTree(1.0, t) }
    btn(CX - 130.0, 240.0, 260.0, 66.0, "開始守夜", {
        go {
            G.page = (if (SAVE.cleared >= 10.0) 1.0 else 0.0)
            G.scr = "map"
        }
    }, BUTTER, BO(size = 29.0))
    btn(CX - 130.0, 320.0, 260.0, 54.0, "雙人對戰", {
        go {
            G.score = a(0.0, 0.0)
            G.scr = "vsmode"
        }
    }, rgb(0xB79BF2), BO(size = 23.0))
    val g = BO(size = 19.0)
    btn(CX - 130.0, 388.0, 66.0, 48.0, "設定", to("set"), MINT, g)
    btn(CX - 57.0, 388.0, 114.0, 48.0, "功能介紹", { openGuide("title") }, rgb(0xF7A8C4), g)
    btn(CX + 64.0, 388.0, 66.0, 48.0, "角色", {
        go {
            G.scr = "intro"
            G.dexBack = false
            G.whoT = G.t
        }
    }, rgb(0x8FC7EE), g)
    text("目前難度：" + s(DIFFS.getValue(SAVE.diff).n), CX, 460.0, 16.0, -1, "center", INK)
}

fun Game.miniMap(i: Double, x: Double, y: Double, mw: Double, dim: Boolean = false): Double {
    val L = LEVELS[i]
    val th = TH.getValue(L.th)
    val mh = mw * 0.555
    val u = mh / 5.0
    val rows = L.rows
    ctx.save()
    box(x, y, mw, mh, 8.0, th.bg, 4.0)
    ctx.beginPath()
    ctx.rect(x, y, mw, mh)
    ctx.clip()
    rows.each { r ->
        box(x + u * 0.75, y + r * u + u * 0.1, mw - u * 1.5, u * 0.8, u * 0.2, th.edge)
        for (c in rng(0.0, 9.0)) {
            box(x + u * 0.85 + c * (mw - u * 1.7) / 9.0, y + r * u + u * 0.18, (mw - u * 1.7) / 9.0 - 1.5, u * 0.64, 2.0, (if (t(c % 2.0)) th.tile else th.road))
        }
        circ(x + u * 0.4, y + (r + 0.5) * u, u * 0.3, rgb(0x6CB85A), 1.5)
        ell(x + mw - u * 0.4, y + (r + 0.5) * u, u * 0.22, u * 0.36, rgb(0xA884EC), 1.5)
    }
    if (dim) {
        ctx.fillStyle = rgba(0x2D1B3D, 0.6)
        ctx.fillRect(x, y, mw, mh)
    } else {
        drawTower(T_ORDER[min(T_ORDER.len - 1.0, UNLOCK[i.toInt()] - 1.0)], x + mw * 0.3, y + mh * 0.5, mh / 105.0, TO(t = 0.0))
        drawFoe(L.pool[L.pool.len - 1.0], x + mw * 0.7, y + mh * 0.52, mh / 105.0, 0.0, FO(left = true))
    }
    ctx.restore()
    return mh
}

fun Game.drawMap() {
    val pg = G.page
    drawNight()
    topBar((if (t(pg)) "第二章　遠方的花園" else "第一章　花園的夜晚"), "title")
    a(0.0, 1.0).each { i ->
        if (i != pg) {
            btn((if (t(i)) W - 58.0 else 14.0), 290.0, 44.0, 70.0, "", { G.page = i }, (if ((t(i) && SAVE.cleared < 10.0)) rgb(0xCFC5D6) else BUTTER), BO(icon = {
                ctx.scale((if (t(i)) -1.0 else 1.0), 1.0)
                ICON.back(1.0)
            }))
        }
        circ(CX + (if (t(i)) 12.0 else -12.0), 78.0, 5.0, (if (i == pg) BUTTER else rgb(0x8A78A8)), 3.0)
    }
    val D = DIFFS.getValue(SAVE.diff)
    btn(W - 228.0, 14.0, 210.0, 44.0, "難度：" + s(D.n), {
        go {
            G.from = "map"
            G.scr = "set"
        }
    }, D.c, BO(size = 18.0, icon = ICON.gear))
    val cw = min(196.0, (W - 150.0) / 5.0 - 12.0)
    val ch = 206.0
    val x0 = CX - (cw * 5.0 + 48.0) / 2.0
    LEVELS.eachI { L, i ->
        if (floor(i / 10.0) != pg) return@eachI
        val x = x0 + i % 5.0 * (cw + 12.0)
        val y = 96.0 + floor(i % 10.0 / 5.0) * (ch + 24.0)
        val open = i <= SAVE.cleared
        val d = (if ((open && t(pressed(x, y, cw, ch)))) 4.0 else 0.0)
        card(x, y + d, cw, ch, (if (open) CREAM else rgb(0x9D8FAE)))
        // 小地圖：真的關卡路線
        val mh = miniMap(i, x + 12.0, y + 12.0 + d, cw - 24.0, !open)
        if (!open) {
            at(x + cw / 2.0, y + 12.0 + mh / 2.0, 1.5) {
                circ(0.0, 0.0, 18.0, CREAM, 4.0)
                ICON.lock(1.0)
            }
        }
        text(s(i + 1.0) + ". " + s(L.n), x + cw / 2.0, y + mh + 36.0 + d, min(17.0, cw / 8.4), INK, "center")
        if (t(L.boss)) {
            L.boss.distinct().eachI { b, n -> at(x + cw - 24.0 - n * 26.0, y + 26.0 + d, 0.52) { drawFoe(b, 0.0, 0.0, 1.0, 0.0, FO(left = true)) } }
        }
        if (open) {
            val n = starsOf(i)
            for (j in rng(0.0, 3.0)) {
                star(x + cw / 2.0 + (j - 1.0) * 32.0, y + mh + 72.0 + d, 13.0, (if (j < n) BUTTER else rgb(0xE2D3BD)), 4.0)
            }
            hit(x, y, cw, ch) { go { enterLevel(i) } }
        }
    }
}

fun Game.pips(x: Double, y: Double, v: Double, set: (Double) -> Unit) {
    listOf("關", "小", "大").eachI { s, i ->
        val on = v == i
        box(x + i * 58.0, y, 52.0, 38.0, 10.0, (if (on) BUTTER else -1), 4.0)
        text(s, x + i * 58.0 + 26.0, y + 20.0, 17.0, INK, "center")
        hit(x + i * 58.0, y, 52.0, 38.0) {
            set(i)
            save()
            sfx("tap")
        }
    }
}

fun Game.drawSettings() {
    drawNight()
    topBar("設定", (if (G.from == "map") "map" else "title"))
    val w = min(W - 60.0, 1000.0)
    val x = CX - w / 2.0
    card(x, 74.0, w, 366.0)
    text("難易度", x + 28.0, 104.0, 22.0, INK)
    text("越難，能帶的植物和出現的殭屍種類越多；星星依難度分開記錄", x + 112.0, 105.0, 14.0, rgb(0x7D6A88))
    val ks = DIFFS.ks()
    val cw = (w - 56.0 - 48.0) / 5.0
    ks.eachI { k, i ->
        val D = DIFFS.getValue(k)
        val on = SAVE.diff == k
        val cx = x + 28.0 + i * (cw + 12.0)
        val y = 126.0
        box(cx, y, cw, 140.0, 14.0, (if (on) D.c else -1), (if (on) 7.0 else 4.0))
        if (k == "custom") at(cx + cw / 2.0, y + 32.0, 1.5) { ICON.gear(1.0) } else {
            for (j in rng(0.0, i + 1.0)) {
                drawFoe("cap", cx + cw / 2.0 + (j - i / 2.0) * 24.0, y + 36.0, 0.62, (if (on) G.t + j else j), FO())
            }
        }
        text(D.n, cx + cw / 2.0, y + 68.0, 21.0, INK, "center")
        text((if (t(D.v)) "角色 " + s(D.v.amt) + " 種" else "角色自訂"), cx + cw / 2.0, y + 127.0, 15.0, (if (on) INK else rgb(0x8A5136)), "center")
        wrap(D.d, cx + cw / 2.0, y + 90.0, cw - 14.0, 13.0, 17.0, INK, "center")
        if (on) star(cx + cw - 14.0, y + 12.0, 11.0, BUTTER, 4.0)
        hit(cx, y, cw, 140.0) {
            SAVE.diff = k
            save()
            sfx("up")
        }
    }
    val cur = diffNow()
    val cus = SAVE.diff == "custom"
    val bw = (w - 56.0 - 48.0) / 5.0
    CUSTOM.eachI { c, i ->
        val bx = x + 28.0 + i * (bw + 12.0)
        val y = 282.0
        box(bx, y, bw, 72.0, 12.0, (if (cus) rgb(0xEFE4FF) else rgb(0xF4E6CC)), 4.0)
        text(c.n, bx + bw / 2.0, y + 20.0, 15.0, rgb(0x6A567A), "center")
        val nb = (if (bw < 165.0) 30.0 else 36.0)
        text(c.f(knobOf(cur, c.k)), bx + bw / 2.0, y + 48.0, (if (bw < 165.0) 17.0 else 21.0), INK, "center")
        if (cus) {
            a(-1.0, 1.0).each { s ->
                val ax = (if (s < 0.0) bx + 7.0 else bx + bw - 7.0 - nb)
                box(ax, y + 30.0, nb, 34.0, 9.0, GRAPE, 4.0)
                text((if (s < 0.0) "－" else "＋"), ax + nb / 2.0, y + 48.0, 18.0, INK, "center")
                hit(ax - 6.0, y + 24.0, 48.0, 46.0) {
                    val n = clamp(c.v.indexOfFirst { it == SAVE.custom[c.k] } + s, 0.0, c.v.len - 1.0)
                    SAVE.custom[c.k] = c.v[n]
                    save()
                    sfx("tap")
                }
            }
        }
    }
    text("音樂", x + 28.0, 396.0, 18.0, INK)
    pips(x + 76.0, 376.0, SAVE.music) { v -> SAVE.music = v }
    text("音效", x + 270.0, 396.0, 18.0, INK)
    pips(x + 318.0, 376.0, SAVE.sfx) { v -> SAVE.sfx = v }
    text("畫面震動", x + 512.0, 396.0, 18.0, INK)
    box(x + 594.0, 376.0, 60.0, 38.0, 10.0, (if (SAVE.shake) MINT else -1), 4.0)
    text((if (SAVE.shake) "開" else "關"), x + 624.0, 396.0, 17.0, INK, "center")
    hit(x + 594.0, 376.0, 60.0, 38.0) {
        SAVE.shake = !SAVE.shake
        save()
        sfx("tap")
    }
    btn(x + w - 162.0, 372.0, 134.0, 42.0, (if (G.ask) "確定清除？" else "清除進度"), {
        if (!G.ask) {
            G.ask = true
        } else {
            wipe()
        }
    }, (if (G.ask) JAM else rgb(0xE2D3BD)), BO(size = 16.0))
    F_ORDER.take(6).eachI { k, i -> drawFoe(k, CX - 300.0 + i * 120.0, 530.0, 1.25, G.t + i, FO()) }
}

private fun knobOf(d: Diff, k: String) = when (k) { "hp" -> d.hp; "sp" -> d.sp; "sugar" -> d.sugar; "cake" -> d.cake; else -> d.amt }
