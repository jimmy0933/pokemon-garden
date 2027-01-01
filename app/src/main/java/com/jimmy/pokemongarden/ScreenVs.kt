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

// 雙人對戰的畫面。

fun Game.skillIcon(k: String) {
    if (k == "dash") {
        a(-9.0, 0.0, 9.0).each { a -> line(listOf(a(a - 6.0, -9.0), a(a + 3.0, 0.0), a(a - 6.0, 9.0)), INK, 8.0) }
        a(-9.0, 0.0, 9.0).each { a -> line(listOf(a(a - 6.0, -9.0), a(a + 3.0, 0.0), a(a - 6.0, 9.0)), BUTTER, 4.0) }
    }
    if (k == "nap") {
        text("Z", -6.0, 4.0, 24.0, -1, "center", INK)
        text("Z", 9.0, -7.0, 16.0, -1, "center", INK)
    }
    if (k == "wake") {
        arc(10.0, 4.0, 5.5, -1.4, 1.6, INK, 7.0)
        arc(10.0, 4.0, 5.5, -1.4, 1.6, -1, 3.0)
        vol(-1, 4.0, { q ->
            q.moveTo(-12.0, -4.0)
            q.lineTo(9.0, -4.0)
            q.quadraticCurveTo(9.0, 13.0, -1.5, 13.0)
            q.quadraticCurveTo(-12.0, 13.0, -12.0, -4.0)
        }, VP(d = 3.0))
        ell(-1.5, -4.0, 9.0, 2.6, rgb(0x8A5136), 2.5)
        a(-5.0, 2.0).each { a -> arc(a, -12.0, 3.0, 1.8, 4.4, -1, 2.4) }
    }
    if (k == "dream") {
        circ(-8.0, 3.0, 8.5, INK)
        circ(8.0, 3.0, 8.5, INK)
        circ(0.0, -4.0, 11.0, INK)
        circ(-8.0, 3.0, 6.5, rgb(0xC3A8F5))
        circ(8.0, 3.0, 6.5, rgb(0xC3A8F5))
        circ(0.0, -4.0, 9.0, rgb(0xD9C8FB))
        star(0.0, -2.0, 6.0, BUTTER, 2.5)
    }
}

fun Game.energyIcon(s: Double) {
    at(0.0, 0.0, s) {
        vol(rgb(0xA884EC), 3.0, { k ->
            k.arc(0.0, 0.0, 9.0, 0.9, 5.4)
            k.quadraticCurveTo(-3.0, -1.0, 5.6, 7.0)
        }, VP(d = 2.0))
        star(6.0, -3.0, 4.0, BUTTER, 2.2)
    }
}

fun Game.vsBadge(x: Double, y: Double, w: Double, h: Double, c: Int) {
    box(x + 2.0, y + 5.0, w, h, 16.0, rgba(0x140820, 0.4))
    box(x, y, w, h, 16.0, c, 5.0)
}

fun Game.vsHud() {
    val v = S.vs!!
    val p = vsPanel()
    val me = (if (NET.on) netRole() else "dz")
    val dx = 10.0
    val zx = W - p.w - 10.0
    val t = G.t
    val MX = BX + COLS * CELL * BS / 2.0
    val g = 8.0
    val cw = (p.w - g * 3.0) / 2.0
    val pr = max(4.0, ceil(S.deck.len / 2.0))
    val ch = (p.h - g * (pr + 1.0)) / pr
    val zr = ceil(S.zdeck.len / 2.0)
    val zq = max(4.0, zr)
    fun cut(n: Double, h: Double): Double = p.h - n * (h + g)
    // 角色少時面板縮短
    if (me.contains("d")) {
        // 植物方
        vsBadge(dx, p.y, p.w, cut(pr - ceil(S.deck.len / 2.0), ch), rgb(0xC98A58))
        box(dx, 10.0, p.w, 44.0, 13.0, CREAM, 5.0)
        at(dx + 24.0, 32.0, 1.0) { ICON.dew(1.0) }
        text(s(floor(S.sugar)), dx + 44.0, 33.0, 22.0, INK)
        if (p.w > 170.0) text("植物方", dx + p.w - 12.0, 33.0, 14.0, rgb(0xA8683F), "right")
        S.deck.eachI { k, i ->
            val T = TOWERS.getValue(k)
            val x = dx + g + i % 2.0 * (cw + g)
            val y = p.y + g + floor(i / 2.0) * (ch + g)
            val on = S.pick == k
            val ok = S.sugar >= T.cost
            box(x, y, cw, ch, 12.0, (if (on) BUTTER else CREAM), (if (on) 6.0 else 4.0))
            val sm = ch < 100.0
            drawTower(k, x + cw / 2.0, (if (sm) y + 25.0 else y + ch * 0.37), (if (sm) 0.56 else min(1.02, cw / 70.0)), TO(t = (if (ok) t + i else 0.0)))
            if (t(T.fl)) flavorIcon(T.fl, x + 15.0, y + 15.0, 0.66)
            text(T.n, x + cw / 2.0, y + ch - (if (sm) 26.0 else 36.0), min((if (sm) 12.5 else 14.0), cw / (T.n.len + 0.7)), INK, "center")
            at(x + cw / 2.0 - 16.0, y + ch - (if (sm) 11.0 else 15.0), (if (sm) 0.44 else 0.52)) { ICON.dew(1.0) }
            text(s(T.cost), x + cw / 2.0 - 5.0, y + ch - (if (sm) 10.0 else 14.0), (if (sm) 14.0 else 16.0), (if (ok) INK else rgb(0xC23A4C)))
            if (!ok) box(x, y, cw, ch, 12.0, rgba(0x503C5F, 0.42))
            hit(x - 3.0, y - 3.0, cw + 6.0, ch + 6.0, { id ->
                if ((S.over == null && !S.paused)) {
                    pickCard(k, ok, on, id)
                }
            }, "d")
        }
    }
    if (me.contains("z")) {
        // 殭屍方
        val zh = (p.h - g * (zq + 3.0)) / (zq + 2.0) + (if (zq > 4.0) 3.0 else 6.0)
        val sh = (p.h - g * (zq + 3.0) - zh * zq) / 2.0
        vsBadge(zx, p.y, p.w, cut(zq - zr, zh), rgb(0x5A468F))
        box(zx, 10.0, p.w, 44.0, 13.0, rgb(0xE4DCFF), 5.0)
        box(zx + 5.0, 44.0, max(6.0, (p.w - 10.0) * v.en / VMAX), 6.0, 3.0, rgb(0xA884EC))
        at(zx + 22.0, 29.0, 1.0) { energyIcon(1.0) }
        text(s(floor(v.en)), zx + 40.0, 29.0, 21.0, INK)
        text("+" + s(fix(vsRate(v), if (p.w > 170.0) 1 else 0)) + "/秒", zx + p.w - 10.0, 29.0, 13.0, rgb(0x6B4FB0), "right")
        fun zcard(k: String, i: Double, x: Double, y: Double, h: Double) {
            val c = vsCost(k, v)
            val ok = vsCan(k)
            val cd = (if (v.cd[k] > 0.0) v.cd[k] / (if (k in VCARD) (if (t(FOES.getValue(k).big)) 25.0 else 0.5) else VSKILL.getValue(k).cd) else 0.0)
            val dn = (k == "dream" && v.lv >= 6.0)
            box(x, y, cw, h, 12.0, (if (k in VCARD) rgb(0xEFE9FF) else (if (k == "dream") rgb(0xC9F0E2) else rgb(0xFFD9E4))), 4.0)
            if (k in VCARD) {
                drawFoe(k, x + cw * 0.4, y + h / 2.0 + 5.0, (if (listOf("twins", "bed", "duke", "clock").contains(k)) 0.7 else 0.8) * min(1.0, cw / 84.0, h / 76.0), (if (ok) t + i else 0.0), FO(left = true))
                flavorIcon(FOES.getValue(k).love, x + cw - 15.0, y + 17.0, 0.66)
                text(s(c), x + cw - 6.0, y + h - 15.0, 17.0, -1, "right", INK)
            } else {
                at(x + cw * 0.27, y + h / 2.0, (if (cw < 70.0) 0.8 else 1.0)) { skillIcon(k) }
                text((if (k == "dream") "造夢" + s(v.lv + 1.0) else VSKILL.getValue(k).n), x + cw - 6.0, y + h / 2.0 - 11.0, min(15.0, cw / 6.0), INK, "right")
                text((if (dn) "滿級" else s(c)), x + cw - 6.0, y + h / 2.0 + 12.0, 16.0, INK, "right")
            }
            if (cd > 0.0) {
                ctx.save()
                ctx.beginPath()
                ctx.rect(x, y + h * (1.0 - cd), cw, h * cd + 1.0)
                ctx.clip()
                box(x, y, cw, h, 12.0, rgba(0x2D1B3D, 0.5))
                ctx.restore()
            } else if (!ok) box(x, y, cw, h, 12.0, rgba(0x2D1B3D, 0.42))
            hit(x - 3.0, y - 3.0, cw + 6.0, h + 6.0, { if ((S.over == null && !S.paused)) doSend(k) }, "z")
        }
        S.zdeck.eachI { k, i -> zcard(k, i, zx + g + i % 2.0 * (cw + g), p.y + g + floor(i / 2.0) * (zh + g), zh) }
        VSKILL.ks().eachI { k, i -> zcard(k, i, zx + g + i % 2.0 * (cw + g), p.y + g + zr * (zh + g) + floor(i / 2.0) * (sh + g), sh) }
    }
    if (((me.contains("z") && S.over == null) && !S.paused)) {
        S.rows.each { r ->
            hit(BX + (COLS * CELL - 6.0) * BS, BY + r * CELL * BS, 78.0 * BS, CELL * BS, {
                S.zr = r
                sfx("tap")
            }, "z")
        }
    }
    // 點門選進攻的排
    // 中央：時間、果子、暫停
    val s = ceil((if (v.prep > 0.0) v.prep else v.left))
    val hot = (v.prep <= 0.0 && v.left <= 30.0)
    box(MX - 150.0, 10.0, 300.0, 44.0, 13.0, (if (hot) rgb(0xFFB3B3) else CREAM), 5.0)
    text((if (v.prep > 0.0) "準備 " + s(s) else clock(s)), MX - 92.0, 33.0, 23.0, INK, "center")
    at(MX - 14.0, 32.0, 1.0) { ICON.fruit(0.95) }
    text(s(S.cake) + "/" + s(S.cakeMax), MX + 8.0, 33.0, 19.0, (if (S.cake <= 3.0) rgb(0xC23A4C) else INK))
    btn(MX + 92.0, 14.0, 48.0, 32.0, "", {
        doPause(true)
        S.pick = null
    }, BUTTER, BO(icon = ICON.pause))
    S.sel?.let { towerMenu(it) }
    if (S.banner != null) {
        val a = S.banner!!.t
        ctx.globalAlpha = clamp((2.0 - a) * 3.0, 0.0, 1.0)
        at(MX, 200.0, (if (a < 0.3) back(a / 0.3) else 1.0)) { text(S.banner!!.s, 0.0, 0.0, 56.0, BUTTER, "center", INK) }
        ctx.globalAlpha = 1.0
    }
    if (((v.prep > 0.0 && S.pick == null) && S.over == null)) {
        val q = floor((VPREP - v.prep) / 2.4)
        val sk = VSKILL.values.toList().getOrNull(q.toInt() - 1)
        val m = (if (sk != null) "殭屍技能「" + s(sk.n) + "」：" + s(sk.d) else (if ((NET.on && netRole() == "d")) "先擺好陣型，每一排都要有人守！" else "殭屍方：點右邊的門選一排，再點卡片派出"))
        val w = textW(m, 18.0) + 40.0
        box(MX - w / 2.0, 548.0, w, 36.0, 13.0, CREAM, 4.0)
        text(m, MX, 567.0, 18.0, INK, "center")
    }
    if (S.over != null) {
        vsResult()
    } else if (S.paused) {
        pause()
    }
}

fun Game.vsResult() {
    veil()
    val a = S.overT
    val v = S.vs!!
    val d = S.over!!.vs == "d"
    val left = d == !v.flip
    val s = back(clamp(a / 0.35, 0.0, 1.0))
    ctx.save()
    ctx.translate(CX, 300.0)
    ctx.scale(s, s)
    ctx.translate(-CX, -300.0)
    card(CX - 270.0, 84.0, 540.0, 432.0)
    text((if (NET.on) (if (S.over!!.vs == netRole()) "你贏了！" else "你輸了…") else (if (d) "植物方獲勝！" else "殭屍方獲勝！")), CX, 128.0, 38.0, INK, "center")
    text((if (d) "順利撐到天亮，果子還剩 " + s(S.cake) + " 顆" else "果子被吃光光，還剩 " + s(ceil(v.left)) + " 秒"), CX, 168.0, 17.0, rgb(0x6A567A), "center")
    if (d) {
        drawTower("lily", CX - 90.0, 262.0, 1.35, TO(t = G.t, look = 3.0))
        drawTower("puff", CX, 258.0, 1.4, TO(t = G.t, look = 3.0))
        drawTower("lemon", CX + 90.0, 262.0, 1.35, TO(t = G.t, look = 3.0))
    } else {
        drawFoe("cap", CX - 95.0, 266.0, 1.3, G.t, FO())
        drawFoe("boss", CX, 262.0, 1.32, G.t, FO())
        drawFoe("ghost", CX + 95.0, 266.0, 1.3, G.t, FO(left = true))
    }
    text("派出殭屍 " + s(v.sent) + "　　哄睡 " + s(v.fed), CX, 324.0, 16.0, rgb(0x6A567A), "center")
    a(-1.0, 1.0).eachI { q, i ->
        val w = 190.0
        val x = CX + q * 112.0 - w / 2.0
        val win = left == (i == 0.0)
        box(x, 346.0, w, 60.0, 14.0, (if (win) BUTTER else -1), (if (win) 6.0 else 4.0))
        text(seatName(i), x + 18.0, 377.0, 18.0, INK)
        text(s(G.score[i]), x + w - 22.0, 377.0, 30.0, INK, "right")
    }
    text(":", CX, 376.0, 28.0, INK, "center")
    if (a > 0.8) {
        btn(CX - 246.0, 434.0, 154.0, 54.0, (if ((NET.on && !NET.host)) "離開" else "改設定"), { vsExit() }, rgb(0xF7A8C4), BO(size = 19.0))
        btn(CX - 77.0, 434.0, 154.0, 54.0, "再來一場", { vsAgain(false) }, MINT, BO(size = 19.0))
        btn(CX + 92.0, 434.0, 154.0, 54.0, "交換角色", { vsAgain(true) }, BUTTER, BO(size = 19.0))
    }
    ctx.restore()
}

fun Game.drawVs() {
    drawNight()
    topBar((if (NET.on) "Wi-Fi 對戰" else "雙人對戰"), "vsmode")
    if (NET.on) hit(18.0, 14.0, 50.0, 44.0) { netLeave() }
    val locked = (NET.on && !NET.host)
    val keep = ArrayList(G.btns)
    val c = vsCfg()
    val sw = min(250.0, W * 0.24)
    val y = 90.0
    val h = 392.0
    text((if (NET.on) (if (locked) "已連線！由房主選地圖和難度" else "已連線！選好就可以開始") else "同一台手機，植物坐左邊、殭屍坐右邊"), CX, 70.0, 14.0, -1, "center", INK)
    a(0.0, 1.0).each { i ->
        val d = i == 0.0
        val x = (if (t(i)) W - sw - 24.0 else 24.0)
        card(x, y, sw, h, (if (d) rgb(0xFFE9C2) else rgb(0xE4DCFF)))
        text(seatName((if (d == !c.flip) 0.0 else 1.0)), x + sw / 2.0, y + 28.0, 17.0, rgb(0x7D6A88), "center")
        text((if (d) "植物方" else "殭屍方"), x + sw / 2.0, y + 60.0, 30.0, INK, "center")
        if (d) {
            drawTower("hydra", x + sw / 2.0 - 48.0, y + 148.0, 1.4, TO(t = G.t, look = 2.0))
            drawTower("lily", x + sw / 2.0 + 44.0, y + 150.0, 1.4, TO(t = G.t + 1.0, look = 2.0))
        } else {
            drawFoe("pillow", x + sw / 2.0 - 48.0, y + 162.0, 1.25, G.t, FO())
            drawFoe("boss", x + sw / 2.0 + 40.0, y + 162.0, 1.25, G.t, FO())
        }
        val R = (if (d) listOf("用露珠種植物、升級", "18 種植物任選 " + s(VAMT[c.amt].c) + " 種上場", "撐到天亮就獲勝") else listOf("點夢境門選排，派出殭屍", "17 種殭屍任選 " + s(VAMT[c.amt].c) + " 種上場", "吃光 10 顆果子就獲勝"))
        var ry = y + 226.0
        R.eachI { s, j ->
            star(x + 24.0, ry, 7.0, (if (j == 2.0) JAM else BUTTER), 2.5)
            wrap(s, x + 38.0, ry + 1.0, sw - 52.0, 15.0, 20.0, INK)
            ry += (if (textW(s, 15.0) > sw - 52.0) 56.0 else 40.0)
        }
    }
    val mx = 24.0 + sw + 22.0
    val mw = W - mx * 2.0
    card(mx, y, mw, h)
    val L = LEVELS[c.lv]
    val iw = min(196.0, mw - 140.0)
    val ih = miniMap(c.lv, CX - iw / 2.0, y + 18.0, iw)
    btn(mx + 16.0, y + 48.0, 46.0, 50.0, "", { vsMap(-1.0) }, MINT, BO(icon = ICON.back))
    btn(mx + mw - 62.0, y + 48.0, 46.0, 50.0, "", { vsMap(1.0) }, MINT, BO(icon = {
        ctx.scale(-1.0, 1.0)
        ICON.back(1.0)
    }))
    text(s(c.lv + 1.0) + ". " + s(L.n), CX, y + ih + 36.0, 20.0, INK, "center")
    fun row(n: String, yy: Double, opt: List<String>, cur: Double, fn: (Double) -> Unit) {
        text(n, mx + 20.0, yy + 20.0, 16.0, INK)
        val ox = mx + 66.0
        val ow = (mw - 86.0) / opt.len
        opt.eachI { s, i ->
            val on = i == cur
            box(ox + i * ow, yy, ow - 8.0, 40.0, 10.0, (if (on) BUTTER else -1), (if (on) 5.0 else 3.5))
            text(s, ox + i * ow + ow / 2.0 - 4.0, yy + 21.0, min(16.0, ow / 5.0), INK, "center")
            hit(ox + i * ow, yy, ow - 8.0, 40.0) {
                fn(i)
                save()
            }
        }
    }
    row("難度", y + 174.0, VAMT.mp { a -> s(a.n) + " " + s(a.c) + " 種" }, c.amt) { i -> c.amt = i }
    val mins = a(2.0, 3.0, 5.0)
    row("時間", y + 224.0, mins.map { m -> s(m) + " 分鐘" }, mins.indexOfFirst { it == c.min }.toDouble()) { i -> c.min = mins[i] }
    row("平衡", y + 274.0, VBAL.mp { b -> b.n }, c.bal) { i -> c.bal = i }
    val bw = (mw - 48.0) / 3.0
    fun bx(n: Double): Double = mx + 16.0 + n * (bw + 8.0)
    val pd = (!NET.on || netRole() == "d")
    val pz = (!NET.on || netRole() == "z")
    btn(bx(0.0), y + 332.0, bw, 44.0, "交換角色", {
        c.flip = !c.flip
        save()
    }, rgb(0xF7A8C4), BO(size = 17.0))
    btn(bx(1.0), y + 332.0, bw, 44.0, "選植物", { if (pd) go { vsOpenDeck(false) } }, LEAF, BO(size = 17.0, off = !pd))
    btn(bx(2.0), y + 332.0, bw, 44.0, "選殭屍", { if (pz) go { vsOpenDeck(true) } }, rgb(0xB79BF2), BO(size = 17.0, off = !pz))
    if (locked) {
        G.btns = keep
        hit(bx(1.0), y + 332.0, bw, 44.0) { if (pd) go { vsOpenDeck(false) } }
        hit(bx(2.0), y + 332.0, bw, 44.0) { if (pz) go { vsOpenDeck(true) } }
        text("等房主開始" + s(dots()), CX, 536.0, 26.0, -1, "center", INK)
        return
    }
    btn(CX - 140.0, 502.0, 280.0, 68.0, "開始對戰", { vsGo() }, BUTTER, BO(size = 28.0))
}
