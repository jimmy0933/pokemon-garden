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

// 戰鬥時的介面：上方資訊、卡片列、升級選單、暫停與結算。

fun Game.showRange(T: Plant, c: Double, r: Double, m: Double) {
    val x = cellX(c)
    val y = cellY(r)
    val k = rgba(0xFFFFFF, 0.24)
    if ((T.wall || t(T.gain))) return
    if (T.area) {
        circ(x, y, T.range * m, k)
        return
    }
    val w = (if (t(T.range)) min(T.range * m, PORTAL - x) else PORTAL - 10.0 - x)
    (if (T.multi) listOf(r - 1.0, r, r + 1.0) else listOf(r)).flt { q -> S.rows.contains(q) }.each { q -> box(x, q * CELL + 8.0, w, CELL - 20.0, 14.0, k) }
}

fun Game.chip(x: Double, w: Double, icon: (Double) -> Unit, s: String, c: Int = CREAM) {
    box(x, 10.0, w, 42.0, 13.0, c, 5.0)
    at(x + 24.0, 31.0, 1.0) { icon(0.95) }
    text(s, x + 44.0, 32.0, 20.0, INK)
}

fun Game.hud() {
    if (S.vs != null) {
        vsHud()
        return
    }
    val L = LEVELS[S.lv]
    chip(16.0, 112.0, ICON.dew, s(floor(S.sugar)))
    chip(138.0, 118.0, ICON.fruit, s(S.cake) + "/" + s(S.cakeMax), (if (S.cake <= S.cakeMax * 0.3) rgb(0xFFB3B3) else CREAM))
    val lw = 270.0
    box(CX - lw / 2.0, 10.0, lw, 42.0, 13.0, CREAM, 5.0)
    text(L.n, CX - lw / 2.0 + 16.0, 32.0, 16.0, INK)
    val dn = DIFFS.getValue(S.diff)
    box(CX - 4.0, 19.0, 46.0, 24.0, 8.0, dn.c, 3.0)
    text(dn.n, CX + 19.0, 32.0, 13.0, INK, "center")
    text(s(S.wave) + "/" + s(S.waves) + " 波", CX + lw / 2.0 - 12.0, 32.0, 16.0, INK, "right")
    if (((S.over == null && !t(S.queue.len)) && S.wave < S.waves)) {
        btn(W - 292.0, 10.0, 158.0, 40.0, (if (t(S.wave)) "下一波 " else "入夜 ") + s(ceil(S.next)), { callWave() }, MINT, BO(size = 17.0))
    }
    btn(W - 124.0, 10.0, 50.0, 40.0, "×" + s(S.speed), { S.speed = S.speed % 3.0 + 1.0 }, (if (S.speed > 1.0) BUTTER else CREAM), BO(size = 17.0))
    btn(W - 64.0, 10.0, 48.0, 40.0, "", {
        S.paused = true
        S.pick = null
    }, CREAM, BO(icon = ICON.pause))
    // 菜單列
    box(-20.0, trayY(), W + 40.0, 170.0, 0.0, rgb(0x8A5136), 6.0)
    ctx.fillStyle = rgb(0xA8683F)
    ctx.fillRect(0.0, trayY() + 3.0, W, 8.0)
    val q = traySlot()
    S.deck.eachI { k, i ->
        val T = TOWERS.getValue(k)
        val (x, y0) = q.pos(i)
        val on = S.pick == k
        val y = y0 - (if (on) (if (t(q.two)) 4.0 else 10.0) else 0.0)
        val ok = S.sugar >= T.cost
        box(x, y, q.w, q.h, 12.0, (if (on) -1 else CREAM), (if (on) 7.0 else 5.0))
        if (t(q.two)) {
            drawTower(k, x + q.w * 0.32, y + 27.0, 0.68, TO(t = (if (ok) G.t + i else 0.0)))
            if (t(T.fl)) flavorIcon(T.fl, x + q.w * 0.77, y + 17.0, 0.66)
            at(x + q.w * 0.77 - 17.0, y + 40.0, 0.46) { ICON.dew(1.0) }
            text(s(T.cost), x + q.w * 0.77 - 8.0, y + 41.0, 15.0, (if (ok) INK else rgb(0xC23A4C)))
        } else {
            if (t(T.fl)) flavorIcon(T.fl, x + 17.0, y + 16.0, 0.72)
            drawTower(k, x + q.w / 2.0 + 6.0, y + 29.0, 0.72, TO(t = (if (ok) G.t + i else 0.0)))
            at(x + q.w / 2.0 - 17.0, y + 59.0, 0.5) { ICON.dew(1.0) }
            text(s(T.cost), x + q.w / 2.0 - 6.0, y + 60.0, 15.0, (if (ok) INK else rgb(0xC23A4C)))
        }
        if (!ok) box(x, y, q.w, q.h, 12.0, rgba(0x503C5F, 0.42))
        hit(x - 2.0, (if (t(q.two)) y0 - 2.0 else trayY()), q.w + 4.0, (if (t(q.two)) 60.0 else 92.0), { id -> pickCard(k, ok, on, id) }, "d")
    }
    val pick = S.pick
    if (pick != null) {
        val T = TOWERS.getValue(pick)
        val s = s(T.n) + "（" + s(ro(ROLE.getValue(pick)).n) + "）：" + s(T.d)
        val w = textW(s, 16.0) + 36.0
        box(CX - w / 2.0, trayY() - 42.0, w, 32.0, 12.0, -1, 4.0)
        text(s, CX, trayY() - 25.0, 16.0, INK, "center")
    } else if (((S.tip > 0.0 && S.sel == null) && S.over == null)) {
        val w = textW(L.tip, 17.0) + 40.0
        box(CX - w / 2.0, trayY() - 44.0, w, 34.0, 13.0, CREAM, 4.0)
        text(L.tip, CX, trayY() - 26.0, 17.0, INK, "center")
    }
    S.sel?.let { towerMenu(it) }
    G.toast?.let { q ->
        val F = FOES.getValue(q.k)
        box(CX - 172.0, 62.0, 344.0, 50.0, 14.0, rgb(0xE4DCFF), 5.0)
        drawFoe(q.k, CX - 142.0, 89.0, 0.62, G.t, FO())
        text("新客人：" + s(F.n) + "，最愛" + s(FL(F.love).n) + "香", CX - 112.0, 88.0, 17.0, INK)
        flavorIcon(F.love, CX + 148.0, 87.0, 0.8)
    }
    S.banner?.let { b ->
        val a = b.t
        val s = (if (a < 0.3) back(a / 0.3) else 1.0)
        ctx.globalAlpha = clamp((2.0 - a) * 3.0, 0.0, 1.0)
        at(CX, 250.0, s) { text(b.s, 0.0, 0.0, 62.0, BUTTER, "center", INK) }
        ctx.globalAlpha = 1.0
    }
    if (S.over != null) {
        result()
    } else if (S.paused) {
        pause()
    }
}

fun Game.towerMenu(w: Tw) {
    val T = TOWERS.getValue(w.k)
    val c = upCost(w)
    val mw = 214.0
    val pad = (if (S.vs != null) vsPanel().w + 14.0 else 10.0)
    val x = clamp(BX + w.x * BS + 46.0, pad, W - mw - pad)
    val xx = (if (BX + w.x * BS + 46.0 + mw > W - pad) BX + w.x * BS - 46.0 - mw else x)
    val y = clamp(BY + w.y * BS - 70.0, 62.0, trayY() - 160.0)
    hit(xx, y, mw, 150.0) {  }
    card(xx, y, mw, 150.0)
    text(T.n, xx + 16.0, y + 24.0, 18.0, INK)
    text("等級 " + s(w.lv), xx + mw - 14.0, y + 24.0, 14.0, rgb(0x7D6A88), "right")
    btn(xx + 14.0, y + 42.0, mw - 28.0, 42.0, (if (t(c)) "升級 " + s(c) else "已經最高級"), { doUp(w) }, MINT, BO(off = (!t(c) || S.sugar < c), size = 18.0))
    btn(xx + 14.0, y + 96.0, mw - 28.0, 36.0, "收回 +" + s(sellVal(w)), { doSell(w) }, rgb(0xF7A8C4), BO(size = 16.0))
}

fun Game.veil() {
    G.btns = ArrayList()
    ctx.fillStyle = rgba(0x201032, 0.62)
    ctx.fillRect(0.0, 0.0, W, H)
}

fun Game.pause() {
    veil()
    card(CX - 190.0, 120.0, 380.0, 372.0)
    text("休息一下", CX, 158.0, 30.0, INK, "center")
    text("音樂", CX - 140.0, 208.0, 17.0, INK)
    pips(CX - 40.0, 188.0, SAVE.music) { v -> SAVE.music = v }
    text("音效", CX - 140.0, 256.0, 17.0, INK)
    pips(CX - 40.0, 236.0, SAVE.sfx) { v -> SAVE.sfx = v }
    val n = (if (NET.on) 2.0 else 4.0)
    val gap = (if (n == 4.0) 50.0 else 64.0)
    fun y(i: Double): Double = 290.0 + i * gap
    pauseList(n, y(0.0), gap)
}

fun Game.result() {
    veil()
    val o = S.over ?: return
    val mate = o.unlock
    val a = S.overT
    ctx.save()
    val s = back(clamp(a / 0.35, 0.0, 1.0))
    ctx.translate(CX, 300.0)
    ctx.scale(s, s)
    ctx.translate(-CX, -300.0)
    card(CX - 250.0, 86.0, 500.0, 428.0)
    if (o.win) {
        text("大家都睡著了！", CX, 130.0, 36.0, INK, "center")
        for (i in rng(0.0, 3.0)) {
            val q = a - 0.4 - i * 0.25
            val x = CX + (i - 1.0) * 92.0
            val y = (if (i == 1.0) 194.0 else 206.0)
            star(x, y, 38.0, rgb(0xE2D3BD), 6.0)
            if ((i < o.st && q > 0.0)) {
                at(x, y, back(clamp(q / 0.3, 0.0, 1.0))) { star(0.0, 0.0, 38.0, BUTTER, 6.0) }
                ring(o, i)
            }
        }
        if (mate != null) {
            text("新夥伴加入！", CX, 274.0, 19.0, rgb(0x8A5136), "center")
            drawTower(mate, CX - 100.0, 344.0, 1.5, TO(t = G.t))
            text(TOWERS.getValue(mate).n, CX - 40.0, 328.0, 23.0, INK)
            roleIcon(ROLE.getValue(mate), CX - 24.0 + textW(TOWERS.getValue(mate).n, 23.0), 328.0, 0.85)
            text(ro(ROLE.getValue(mate)).n, CX - 8.0 + textW(TOWERS.getValue(mate).n, 23.0), 329.0, 16.0, INK)
            text(TOWERS.getValue(mate).d, CX - 40.0, 358.0, 14.0, rgb(0x6A567A))
        } else {
            drawFoe("cap", CX - 80.0, 340.0, 1.3, 0.0, FO())
            at(CX, 334.0, 1.0) { fastTree(1.0, G.t) }
            drawFoe("slipper", CX + 80.0, 340.0, 1.3, 0.0, FO(left = true))
        }
        if (a > 0.5) {
            btn(CX - 214.0, 430.0, 200.0, 56.0, "回到地圖", to("map"), rgb(0xF7A8C4))
            if (S.lv < LEVELS.len - 1.0) {
                btn(CX + 14.0, 430.0, 200.0, 56.0, "下一關", {
                    go {
                        G.page = (if (S.lv + 1.0 >= 10.0) 1.0 else 0.0)
                        enterLevel(S.lv + 1.0)
                    }
                }, BUTTER)
            } else btn(CX + 14.0, 430.0, 200.0, 56.0, "再玩一次", { go { startLevel(S.lv) } }, BUTTER)
        }
    } else {
        text("果子被吃光了…", CX, 132.0, 36.0, INK, "center")
        drawFoe("boss", CX, 270.0, 1.9, G.t, FO(eat = true))
        text((if (S.diff == "easy") "每一排都要有人守，前面放芋頭大叔擋著" else "太難的話，可以到設定調低難度"), CX, 368.0, 17.0, rgb(0x6A567A), "center")
        if (a > 0.5) {
            btn(CX - 220.0, 430.0, 138.0, 56.0, "地圖", to("map"), rgb(0xF7A8C4))
            btn(CX - 69.0, 430.0, 138.0, 56.0, "調難度", {
                go {
                    G.from = "map"
                    G.scr = "set"
                }
            }, MINT)
            btn(CX + 82.0, 430.0, 138.0, 56.0, "再試一次", { go { startLevel(S.lv) } }, BUTTER)
        }
    }
    ctx.restore()
}
