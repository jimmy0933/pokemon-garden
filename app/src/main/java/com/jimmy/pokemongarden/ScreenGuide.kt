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

// 功能介紹：植物、殭屍與玩法說明。

fun Game.openGuide(from: String, k: String? = null) {
    go {
        G.dexFrom = from
        if (t(k)) {
            G.dexTab = (if (k in FOES) 1.0 else 0.0)
            G.dexSel[G.dexTab.toInt()] = (if (k in FOES) F_ORDER else T_ORDER).indexOf(k).toDouble()
        }
        G.dexAct = 0.0
        G.dexLv = 1.0
        G.scr = "dex"
    }
}

fun Game.guideGo(k: String) {
    G.dexTab = (if (k in FOES) 1.0 else 0.0)
    G.dexSel[G.dexTab.toInt()] = (if (k in FOES) F_ORDER else T_ORDER).indexOf(k).toDouble()
    G.dexAct = 0.0
    G.dexLv = 1.0
}

fun Game.drawDex() {
    drawNight()
    topBar("", G.dexFrom)
    text("功能介紹", 84.0, 38.0, 28.0, -1, "left", INK)
    val tab = G.dexTab
    val foe = tab == 1.0
    val t = G.t
    listOf("植物", "殭屍", "玩法說明").eachI { s, i ->
        btn(W - 396.0 + i * 128.0, 14.0, 120.0, 44.0, s, {
            G.dexTab = i
            G.dexAct = 0.0
            G.dexLv = 1.0
        }, (if (tab == i) BUTTER else CREAM), BO(size = 18.0))
    }
    val w = min(W - 32.0, 1160.0)
    val x0 = CX - w / 2.0
    val y0 = 74.0
    val h = 512.0
    if (tab == 2.0) {
        drawRules(x0, y0, w, h)
        return
    }
    val list = (if (foe) F_ORDER else T_ORDER)
    val lw = jround(w * 0.41)
    val cols = 4.0
    val rows = 5.0
    val sel = G.dexSel[tab]
    // 木書櫃
    box(x0 + 3.0, y0 + 7.0, lw, h, 18.0, rgba(0x140820, 0.45))
    box(x0, y0, lw, h, 18.0, rgb(0xA8683F), 6.0)
    box(x0 + 11.0, y0 + 11.0, lw - 22.0, h - 22.0, 10.0, rgb(0x6E3F2B), 4.0)
    val cw = (lw - 22.0) / cols
    val ch = (h - 22.0) / rows
    for (r in rng(0.0, rows)) {
        var y = y0 + 11.0 + (r + 1.0) * ch - 22.0
        ctx.fillStyle = INK
        ctx.fillRect(x0 + 12.0, y - 2.0, lw - 24.0, 20.0)
        ctx.fillStyle = rgb(0xC98A58)
        ctx.fillRect(x0 + 12.0, y, lw - 24.0, 16.0)
    }
    list.eachI { k, i ->
        val cx = x0 + 11.0 + (i % cols + 0.5) * cw
        val y = y0 + 11.0 + floor(i / cols) * ch
        val base = y + ch - 23.0
        val on = i == sel
        val big = 0.84
        val sy = base - 27.0 * big
        val n = (if (foe) or(FOES.getValue(k).n.replace("殭屍", "")) { FOES.getValue(k).n } else TOWERS.getValue(k).n)
        if (on) {
            ctx.globalAlpha = 0.45
            ell(cx, sy, cw * 0.43, ch * 0.4, rgb(0xFFD98A))
            ctx.globalAlpha = 1.0
        }
        if (foe) drawFoe(k, cx, sy, big, (if (on) t else i), FO()) else drawTower(k, cx, sy, big, TO(t = (if (on) t else i)))
        text((if (k == "mini") "小小" else n), cx, base + 10.0, min(14.0, cw / 5.5), (if (on) BUTTER else -1), "center", INK)
        roleIcon(ROLE.getValue(k), cx - cw / 2.0 + 13.0, y + 14.0, 0.72)
        hit(cx - cw / 2.0, y, cw, ch) { guideGo(k) }
    }
    // 定位圖例放在最後兩格
    val rs = ROLES.ks().flt { r -> isZ(r) == foe }
    val lx = x0 + 11.0 + 2.0 * cw + 8.0
    val ly = y0 + 11.0 + 4.0 * ch + 6.0
    val lh = ch - 34.0
    box(lx, ly, cw * 2.0 - 16.0, lh, 9.0, rgba(0xFFF4DE, 0.94), 3.0)
    rs.eachI { r, i ->
        val c = i % 2.0
        val rw = ceil(rs.len / 2.0)
        val ex = lx + 15.0 + c * (cw - 8.0)
        val ey = ly + lh * (floor(i / 2.0) + 0.5) / rw
        roleIcon(r, ex, ey, 0.66)
        text(s(ro(r).n) + " " + s(list.flt { k -> ROLE.getValue(k) == r }.len), ex + 13.0, ey + 1.0, 14.0, INK)
    }
    // 介紹頁
    val k = list[sel]
    val q = GUIDE.getValue(k)
    val px = x0 + lw + 14.0
    val pw = w - lw - 14.0
    val ip = px + 20.0
    val iw = pw - 40.0
    val T = TOWERS[k] ?: TOWERS.getValue("lily")
    val F = FOES[k] ?: FOES.getValue("cap")
    val D: Who = if (foe) F else T
    val fl = (if (foe) F.love else T.fl)
    val tint = (if (t(fl)) FL(fl).c else rgb(0xA884EC))
    val sh = 124.0
    val sy = y0 + 14.0
    card(px, y0, pw, h)
    ctx.save()
    box(px + 14.0, sy, pw - 28.0, sh, 14.0, (if (foe) rgb(0x4A3A7D) else rgb(0xCDEAB5)), 4.0)
    ctx.beginPath()
    pBox(px + 14.0, sy, pw - 28.0, sh, 14.0)(ctx)
    ctx.clip()
    val mx = px + 104.0
    val ay = sy + 66.0
    if (foe) {
        for (i in rng(0.0, 16.0)) {
            star(px + 30.0 + i * 97.0 % (pw - 60.0), sy + 10.0 + i * 41.0 % 90.0, 2.0 + i % 3.0, rgba(0xFFFFFF, 0.45))
        }
        ell(mx, sy + sh + 6.0, 170.0, 34.0, rgb(0x7D6BB5))
    } else {
        ell(mx, sy + sh + 6.0, 190.0, 36.0, rgb(0x86C46C))
    }
    val act = (if (t(G.dexAct)) t - G.dexAct else 9.0)
    if (!foe) {
        val jump = (if (act < 0.5) sin(act / 0.5 * PI) * 18.0 else 0.0)
        drawTower(k, mx, ay + (if (k == "taro") 9.0 else 2.0) - jump, (if (k == "taro") 1.32 else 1.6), TO(t = t, look = G.dexLv, rec = (if (act < 0.7) 0.2 else 0.0)))
    } else {
        val zz = act < 2.2
        val s = (if ((F.big || listOf("twins", "bed", "clock").contains(k))) 1.25 else 1.45)
        ctx.save()
        ctx.translate(mx, ay + 40.0)
        if (zz) ctx.rotate(-min(1.0, act * 3.0, (2.2 - act) * 3.0) * 1.3)
        drawFoe(k, 0.0, -36.0, s, (if (zz) 0.0 else t), FO())
        ctx.restore()
    }
    ctx.restore()
    hit(px + 14.0, sy, 180.0, sh) {
        G.dexAct = G.t
        sfx((if (foe) "full" else "up"))
    }
    // 名字、香味、登場關卡
    val nx = px + 204.0
    val ink = (if (foe) -1 else INK)
    text(D.n, nx, sy + 27.0, 25.0, ink, "left", (if (foe) INK else 0))
    val ro = ro(ROLE.getValue(k))
    val rx = nx + textW(D.n, 25.0) + 12.0
    box(rx, sy + 13.0, 74.0, 28.0, 14.0, ro.c, 4.0)
    roleIcon(ROLE.getValue(k), rx + 16.0, sy + 27.0, 0.8)
    text(ro.n, rx + 32.0, sy + 28.0, 16.0, INK)
    val s = (if (t(fl)) (if (foe) "最愛" else "") + s(FL(fl).n) + "香" else "沒有香味")
    val bw = textW(s, 14.0) + (if (t(fl)) 42.0 else 24.0)
    box(nx, sy + 48.0, bw, 26.0, 13.0, (if (t(fl)) tint else rgb(0xCBB9E8)), 3.5)
    if (t(fl)) flavorIcon(fl, nx + 17.0, sy + 61.0, 0.7)
    text(s, nx + (if (t(fl)) 32.0 else 12.0), sy + 62.0, 14.0, INK)
    if (!foe) {
        at(nx + bw + 20.0, sy + 62.0, 0.75) { ICON.dew(1.0) }
        text(s(T.cost), nx + bw + 34.0, sy + 62.0, 18.0, INK)
    }
    text("第 " + s(firstLv(k)) + " 關" + (if (foe) "登場" else "加入"), nx, sy + 98.0, 14.0, (if (foe) rgb(0xD9CFF5) else rgb(0x4F7040)))
    btn(px + pw - 118.0, sy + 80.0, 92.0, 32.0, "聽介紹", {
        go {
            G.dexBack = true
            G.scr = "intro"
            introGo(k, true)
        }
    }, rgb(0x8FC7EE), BO(size = 15.0))
    // 數值
    var y = sy + sh + 24.0
    val lv = G.dexLv - 1.0
    fun bar(i: Double, n: String, v: Double, s: String) {
        val bx = ip + i % 2.0 * (iw / 2.0 + 6.0)
        val yy = y + floor(i / 2.0) * 25.0
        val b = iw / 2.0 - 6.0
        text(n, bx, yy, 14.0, INK)
        val a = bx + 38.0
        val z = b - 96.0
        box(a, yy - 5.0, z, 10.0, 5.0, rgb(0xEAD9B8), 3.0)
        box(a, yy - 5.0, max(8.0, z * clamp(v, 0.0, 1.0)), 10.0, 5.0, tint)
        text(s, bx + b, yy, 13.0, INK, "right")
    }
    fun r1(v: Double): String = s(jround(v * 10.0) / 10.0)
    fun hpb(i: Double) {
        bar(i, "耐啃", sqrt((hpOf(T)) * LV_HP[lv] / 2400.0), s(jround((hpOf(T)) * LV_HP[lv])))
    }
    if (foe) {
        bar(0.0, "精神", sqrt(F.hp / 2300.0), s(F.hp))
        bar(1.0, "速度", F.sp / 31.0, (if (F.sp < 13.0) "很慢" else (if (F.sp < 17.0) "慢" else (if (F.sp < 22.0) "普通" else (if (F.sp < 28.0) "快" else "很快")))))
        bar(2.0, "啃咬", sqrt((if (F.fly) 0.0 else F.eat) / 420.0), (if (F.fly) "不啃" else s(F.eat) + "/秒"))
        bar(3.0, "偷吃", F.bite / 5.0, s(F.bite) + " 顆")
        y += 50.0
    } else {
        if (t(T.gain)) {
            bar(0.0, "露珠", GAIN[lv] / 2.6, "+" + s(jround(T.gain * GAIN[lv])))
            bar(1.0, "間隔", 0.5, s(T.every) + " 秒")
            hpb(2.0)
        } else if (T.wall) hpb(0.0)
        else if (t(T.boost)) {
            bar(0.0, "加速", (lv + 1.0) / 3.0, "+" + s(T.boost * 100.0 * (lv + 1.0)) + "%")
            bar(1.0, "範圍", 0.4, "身邊")
            hpb(2.0)
        } else {
            bar(0.0, "香氣", sqrt(T.dmg * LV_DMG[lv] / 420.0), r1(T.dmg * LV_DMG[lv]))
            bar(1.0, "範圍", (if (T.multi) 1.0 else (if (t(T.range)) T.range / 800.0 else 0.9)), (if (T.multi) "三排" else (if (T.trap) "貼身" else (if (T.area) "身邊" else (if (t(T.range)) s(r1(T.range * LV_RANGE[lv] / CELL)) + " 格" else "整排")))))
            bar(2.0, "間隔", 0.5 / T.rate + 0.1, s(r1(T.rate)) + " 秒")
            hpb(3.0)
        }
        y += 42.0
        fun up(i: Double): Double = (if (i == 1.0) T.cost else jround(T.cost * (if (i == 2.0) 0.9 else 1.5) / 5.0) * 5.0)
        a(1.0, 2.0, 3.0).each { i ->
            val b = (iw - 16.0) / 3.0
            val bx = ip + (i - 1.0) * (b + 8.0)
            val on = G.dexLv == i
            box(bx, y, b, 36.0, 11.0, (if (on) BUTTER else -1), (if (on) 5.0 else 3.5))
            text(s(i) + " 級", bx + 12.0, y + 19.0, 15.0, INK)
            at(bx + b - 54.0, y + 18.0, 0.55) { ICON.dew(1.0) }
            text((if (i > 1.0) "+" else "") + s(up(i)), bx + b - 8.0, y + 19.0, 14.0, rgb(0x6A567A), "right")
            hit(bx, y, b, 36.0) {
                G.dexLv = i
                G.dexAct = G.t
            }
        }
        y += 48.0
    }
    // 功能與用法
    val end = y0 + h - 14.0
    val hh = (end - y - (if (t(q.g.len)) 62.0 else 0.0) - 8.0) / 2.0
    fun sec(n: String, s: String, c: Int, yy: Double) {
        box(ip, yy, iw, hh, 12.0, -1, 3.5)
        box(ip, yy, 46.0, hh, 12.0, c, 3.5)
        n.toList().eachI { a, i -> text("$a", ip + 23.0, yy + hh / 2.0 + (i - (n.len - 1.0) / 2.0) * 19.0 + 1.0, 16.0, INK, "center") }
        val lim = (if (hh > 100.0) 4.0 else 3.0)
        fun rows2(f: Double): Double = ceil(textW(s, f) / (iw - 80.0))
        val f = (if (rows2(17.0) > lim) 15.0 else 17.0)
        val n2 = rows2(f)
        val lh = (if (f == 17.0) 24.0 else 21.0)
        wrap(s, ip + 57.0, yy + hh / 2.0 - (n2 - 1.0) * lh / 2.0 + 1.0, iw - 76.0, f, lh, INK)
    }
    sec("功能", s(ro.n) + "型，" + s(ro.d) + "。" + s(q.f), rgb(0xCDEAB5), y)
    sec((if (foe) "對付" else "用法"), q.u, rgb(0xFFE3A1), y + hh + 8.0)
    if (t(q.g.len)) {
        val gy = end - 54.0
        box(ip, gy, iw, 54.0, 12.0, (if (foe) rgb(0xDFF2CF) else rgb(0xE4DCFF)), 3.5)
        text((if (foe) "推薦植物" else "擅長對付"), ip + 12.0, gy + 28.0, 14.0, rgb(0x6A567A))
        val gw = (iw - 84.0) / q.g.len
        q.g.eachI { a, i ->
            val gx = ip + 80.0 + gw * i
            if (foe) drawTower(a, gx + 22.0, gy + 28.0, 0.5, TO(t = 0.0)) else drawFoe(a, gx + 20.0, gy + 28.0, 0.5, 0.0, FO(left = true))
            val nm = nameOf(a)
            val fs = min(14.0, (gw - 46.0) / nm.len)
            text(nm, gx + 43.0, gy + 28.0, fs, INK)
            hit(gx, gy, gw, 54.0) { guideGo(a) }
        }
    }
}

fun Game.drawRules(x: Double, y: Double, w: Double, h: Double) {
    val g = 12.0
    val cw = (w - g) / 2.0
    val ch = (h - g * 2.0) / 3.0
    RULES.eachI { r, i ->
        val cx = x + i % 2.0 * (cw + g)
        val cy = y + floor(i / 2.0) * (ch + g)
        card(cx, cy, cw, ch)
        box(cx + 14.0, cy + 16.0, 100.0, ch - 32.0, 14.0, (if (i % 3.0 == 0.0) rgb(0xCDEAB5) else (if (i % 3.0 == 1.0) rgb(0xE4DCFF) else rgb(0xFFE3A1))), 4.0)
        at(cx + 64.0, cy + ch / 2.0, 1.0) { r.draw(this) }
        text(r.n, cx + 130.0, cy + 34.0, 22.0, INK)
        wrap(r.d, cx + 130.0, cy + 66.0, cw - 146.0, (if (W > 1100.0) 17.0 else 15.0), (if (W > 1100.0) 25.0 else 22.0), rgb(0x5B4569))
    }
}
