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

// 角色介紹頁與出場角色挑選。

fun Game.drawIntro() {
    val k = G.who
    val foe = k in FOES
    val q = INTRO.getValue(k)
    val t = G.t
    val D: Who = if (foe) FOES.getValue(k) else TOWERS.getValue(k)
    val fl = D.scent
    drawNight()
    topBar("角色介紹", (if (G.dexBack) "dex" else "title"))
    btn(W - 168.0, 14.0, 150.0, 44.0, (if (SAVE.voice) "語音：開" else "語音：關"), {
        SAVE.voice = !SAVE.voice
        save()
        hush()
    }, (if (SAVE.voice) MINT else rgb(0xE2D3BD)), BO(size = 17.0))
    btn(W - 328.0, 14.0, 150.0, 44.0, (if (VO.auto) "停止輪播" else "全部聽一遍"), {
        VO.auto = !VO.auto
        if (VO.auto) introGo("lily", true)
        else hush()
    }, (if (VO.auto) JAM else BUTTER), BO(size = 17.0))
    val end = VO.end
    if (VO.auto && !VO.on && end != null && t - end > 0.9) {
        val L = T_ORDER + F_ORDER
        val i = L.indexOf(k)
        if (i == L.size - 1) {
            VO.auto = false
            VO.end = null
        } else introGo(L[i + 1], true)
    }
    // 舞台
    val w = min(W - 40.0, 1180.0)
    val x = CX - w / 2.0
    val sw = w * 0.4
    val sy = 74.0
    val sh = 372.0
    box(x, sy, sw, sh, 20.0, (if (foe) rgb(0x4A3A7D) else rgb(0xBFE3A5)), 6.0)
    ctx.save()
    ctx.beginPath()
    pBox(x, sy, sw, sh, 20.0)(ctx)
    ctx.clip()
    val mx = x + sw / 2.0
    val gy = sy + sh - 78.0
    if (foe) {
        for (i in rng(0.0, 22.0)) {
            star(x + 14.0 + i * 97.0 % (sw - 28.0), sy + 16.0 + i * 53.0 % 200.0, 2.0 + i % 3.0, rgba(0xFFFFFF, 0.6))
        }
        circ(x + sw - 60.0, sy + 54.0, 30.0, rgb(0xFFE9A8))
        circ(x + sw - 72.0, sy + 46.0, 26.0, rgb(0x4A3A7D))
        ell(mx, gy + 66.0, sw * 0.75, 90.0, rgb(0x7D6BB5))
    } else {
        ctx.save()
        ctx.translate(mx, gy - 80.0)
        ctx.rotate(t * 0.1)
        for (i in rng(0.0, 12.0)) {
            ctx.rotate(TAU / 12.0)
            poly(listOf(a(0.0, 0.0), a(-60.0, -520.0), a(60.0, -520.0)), rgba(0xFFFFFF, 0.3))
        }
        ctx.restore()
        ell(mx, gy + 66.0, sw * 0.75, 90.0, rgb(0x6FAE58))
        for (i in rng(0.0, 9.0)) {
            flower(x + 20.0 + i * (sw - 40.0) / 8.0, gy + 34.0 + i * 37.0 % 34.0, 0.9, listOf(rgb(0xFFC2D6), -1, rgb(0xFFE08A))[i % 3.0])
        }
    }
    val inn = clamp((t - (G.whoT)) / 0.35, 0.0, 1.0)
    val tk = talking()
    val hop = (if (tk) abs(sin(t * 7.0)) * 7.0 else 0.0)
    val big = min(3.5, sw / 118.0) * (if (listOf("taro", "bed", "twins", "bubble", "duke", "clock").contains(k)) 0.84 else 0.96) * back(inn)
    val by = gy + 22.0 - 27.0 * big - hop
    run {
        if (foe) drawFoe(k, mx, by, big * (if (tk) 1.0 + sin(t * 14.0) * 0.015 else 1.0), t, FO())
        else {
            drawTower(k, mx, by, big, TO(t = t, look = 1.0 + floor(t / 4.0) % 3.0, rec = (if ((tk && sin(t * 15.0) > 0.0)) 0.04 else 0.0)))
        }
    }
    if ((tk && VO.mode != "text")) {
        for (i in rng(0.0, 3.0)) {
            val a = (t * 1.4 + i / 3.0) % 1.0
            ctx.globalAlpha = 1.0 - a
            a(-1.0, 1.0).each { s ->
                arc(mx, by, 80.0 + a * 60.0, (if (s > 0.0) -0.35 else PI - 0.35), (if (s > 0.0) 0.35 else PI + 0.35), -1, 4.0)
            }
            ctx.globalAlpha = 1.0
        }
    }
    ctx.restore()
    hit(x, sy, sw, sh) { introGo(k, true) }
    listOf(a(-1.0, x + 10.0), a(1.0, x + sw - 54.0)).each { a ->
        btn(a[1], sy + sh / 2.0 - 26.0, 44.0, 52.0, "", {
            VO.auto = false
            introStep(a[0].toInt())
        }, CREAM, BO(icon = {
            ctx.scale((if (a[0] < 0.0) 1.0 else -1.0), 1.0)
            ICON.back(1.0)
        }))
    }
    // 對話框
    val px = x + sw + 20.0
    val pw = w - sw - 20.0
    card(px, sy, pw, sh)
    run {
        text(D.n, px + 26.0, sy + 38.0, 32.0, INK)
        var nx = px + 40.0 + textW(D.n, 32.0)
        if (t(fl)) {
            val s = (if (foe) "最愛" else "") + s(FL(fl).n) + "香"
            val v = textW(s, 15.0) + 46.0
            box(nx, sy + 23.0, v, 30.0, 14.0, FL(fl).c, 3.5)
            flavorIcon(fl, nx + 19.0, sy + 38.0, 0.76)
            text(s, nx + 36.0, sy + 39.0, 15.0, INK)
            nx += v + 8.0
        }
        val R = ro(ROLE.getValue(k)) // 定位標籤
        if (nx + 90.0 < px + pw - 134.0) {
            box(nx, sy + 23.0, 90.0, 30.0, 14.0, R.c, 3.5)
            roleIcon(ROLE.getValue(k), nx + 18.0, sy + 38.0, 0.8)
            text(R.n + "型", nx + 34.0, sy + 39.0, 15.0, INK)
        }
        val say = (VO.on && VO.k == k)
        btn(px + pw - 128.0, sy + 16.0, 104.0, 46.0, (if (say) "停止" else "聽聲音"), {
            VO.auto = false
            if (say) hush()
            else introGo(k, true)
        }, (if (say) rgb(0xF7A8C4) else MINT), BO(size = 18.0))
        box(px + 22.0, sy + 76.0, pw - 44.0, 152.0, 16.0, -1, 4.0)
        poly(listOf(a(px + 24.0, sy + 130.0), a(px + 6.0, sy + 144.0), a(px + 24.0, sy + 156.0)), -1, 4.0)
        ctx.fillStyle = -1
        ctx.fillRect(px + 23.0, sy + 128.0, 8.0, 30.0)
        val n = (if ((say && !VO.wait)) ceil(clamp((t - VO.t0) / (VO.dur * 0.92), 0.0, 1.0) * q.line.len) else (if (say) 0.0 else q.line.len))
        var fs = 19.0 // 整段放得進對話框的最大字級
        while (fs > 12.0 && lines(q.line, pw - 84.0, fs).size * fs * 1.5 > 140.0) fs -= 0.5
        wrap(q.line.take(n.toInt()), px + 42.0, sy + 86.0 + fs * 0.75, pw - 84.0, fs, fs * 1.5, INK)
        if ((say && VO.wait)) text("…", px + 42.0, sy + 100.0, 24.0, INK)
        listOf(listOf("定位", s(ro(ROLE.getValue(k)).n) + "型"), listOf("個性", q.tr), listOf("喜歡", q.li), listOf("討厭", q.ha)).eachI { a, i ->
            val cw = (pw - 44.0 - 24.0) / 4.0
            val bx = px + 22.0 + i * (cw + 8.0)
            box(bx, sy + 240.0, cw, 56.0, 12.0, listOf(ro(ROLE.getValue(k)).c, rgb(0xFFE9C2), rgb(0xD6F3D0), rgb(0xFFD9E0))[i], 3.5)
            text(a[0], bx + cw / 2.0, sy + 255.0, 13.0, rgb(0x8A7396), "center")
            text(a[1], bx + cw / 2.0, sy + 279.0, min(16.0, cw / (a[1].len + 0.6)), INK, "center")
        }
        wrap("小故事：" + s(STORY[k]), px + 26.0, sy + 318.0, pw - 52.0, 15.0, 20.0, rgb(0x6A567A))
        val hint = VO.hint
        if (hint != null && SAVE.voice) wrap(hint, px + 26.0, sy + 357.0, pw - 52.0, 11.0, 13.0, rgb(0xB0567A))
    }
    // 名單
    listOf(T_ORDER, F_ORDER).eachI { A, row ->
        val cw = min(62.0, w / A.len)
        val x0 = CX - cw * A.len / 2.0
        val y = 482.0 + row * 58.0
        A.eachI { c, i ->
            val cx = x0 + cw * (i + 0.5)
            val on = c == k
            val s = min(0.62, (cw - 5.0) / 78.0)
            box(cx - cw / 2.0 + 2.0, y - 26.0 - (if (on) 3.0 else 0.0), cw - 4.0, 52.0, 10.0, (if (on) BUTTER else (if (t(row)) rgb(0xD9D2F2) else rgb(0xDFF2CF))), (if (on) 5.0 else 3.0))
            if (row > 0) drawFoe(c, cx, y + 3.0, s * (if ((((c == "twins" || c == "bubble") || c == "bed") || c == "duke")) 0.85 else 1.0), 0.0, FO()) else drawTower(c, cx, y + 3.0, s, TO(t = 0.0))
            hit(cx - cw / 2.0, y - 28.0, cw, 56.0) {
                VO.auto = false
                introGo(c, true)
            }
        }
    }
}

fun Game.drawDeck() {
    val o = G.deck ?: return
    val all = (if (o.z) o.avail else T_ORDER)
    val D: Map<String, Who> = if (o.z) FOES else TOWERS
    drawNight()
    topBar((if (o.z) "挑選殭屍" else "挑選植物"), o.back)
    btn(W - 142.0, 14.0, 124.0, 44.0, "功能介紹", { openGuide("deck", G.dk ?: o.sel.firstOrNull() ?: o.avail[0]) }, rgb(0x8FC7EE), BO(size = 17.0))
    text(o.title, W - 156.0, 38.0, 17.0, -1, "right", INK)
    val w = min(W - 40.0, 1140.0)
    val x = CX - w / 2.0
    val cols = 9.0
    val g = 7.0
    val cw = (w - 36.0 - g * 8.0) / cols
    val ch = 122.0
    card(x, 74.0, w, 294.0)
    all.eachI { k, i ->
        val T = D.getValue(k)
        val cx = x + 18.0 + i % cols * (cw + g)
        val y = 92.0 + floor(i / cols) * (ch + 12.0)
        val ok = o.avail.contains(k)
        val on = o.sel.contains(k)
        val fl = T.scent
        box(cx, y, cw, ch, 12.0, (if (!ok) rgb(0xB9AEC4) else (if (on) BUTTER else -1)), (if (on) 6.0 else 4.0))
        if (!ok) {
            drawShade(k, cx + cw / 2.0, y + 50.0, 0.85)
            text("？？？", cx + cw / 2.0, y + ch - 24.0, 14.0, INK, "center")
            return@eachI
        }
        if (o.z) {
            drawFoe(k, cx + cw / 2.0, y + 48.0, min(0.92, cw / 112.0), (if (on) G.t + i else 0.0), FO(left = true))
        } else {
            drawTower(k, cx + cw / 2.0, y + 44.0, min(0.92, cw / 98.0), TO(t = (if (on) G.t + i else 0.0)))
        }
        if (t(fl)) flavorIcon(fl, cx + 15.0, y + 15.0, 0.66)
        roleIcon(ROLE.getValue(k), cx + 15.0, y + (if (t(fl)) 38.0 else 16.0), 0.72)
        if (on) {
            at(cx + cw - 14.0, y + 14.0, 1.0) {
                circ(0.0, 0.0, 9.0, MINT, 3.0)
                line(listOf(a(-4.0, 0.0), a(-1.0, 4.0), a(5.0, -4.0)), INK, 2.6)
            }
        }
        text(T.n, cx + cw / 2.0, y + ch - 32.0, min(15.0, cw / (T.n.len + 0.5)), INK, "center")
        at(cx + cw / 2.0 - 15.0, y + ch - 14.0, (if (o.z) 0.8 else 0.5)) { if (o.z) energyIcon(0.8) else ICON.dew(1.0) }
        text(s((if (o.z) VCARD.getValue(k) else TOWERS.getValue(k).cost)), cx + cw / 2.0 - 4.0, y + ch - 13.0, 15.0, INK)
        hit(cx, y, cw, ch) {
            G.dk = k
            if (on) o.sel = o.sel.flt { q -> q != k } else if (o.sel.len < o.n) o.sel = o.sel + k
            else {
                sfx("no")
                G.dkFull = G.t
            }
        }
    }
    val k = (if ((t(G.dk) && o.avail.contains(G.dk))) G.dk else o.sel.firstOrNull())
    val full = G.t - (G.dkFull) < 1.5
    val s = (if (full) "最多帶 " + s(o.n) + " 種，先點一下已選的取消" else (if (t(k)) s(D.getValue(k).n) + "（" + s(ro(ROLE.getValue(k)).n) + "）：" + s(D.getValue(k).d) else "點卡片挑選"))
    box(x, 384.0, w, 40.0, 13.0, (if (full) rgb(0xFFD0D0) else -1), 4.0)
    text(s, CX, 405.0, 18.0, INK, "center")
    box(x, 440.0, w - 330.0, 130.0, 16.0, rgb(0xE4DCFF), 5.0)
    if (o.z) {
        text("小提醒", x + 18.0, 464.0, 15.0, rgb(0x6A567A))
        wrap("便宜的殭屍可以很快佔滿每一排；雲朵和彈簧能越過芋頭；牛奶、鬧鐘要跟大家一起走才划算。", x + 18.0, 492.0, w - 366.0, 17.0, 26.0, INK)
    } else {
        text((if (o.vs) "殭屍最愛的香味" else "會遇到的殭屍和牠們最愛的香味"), x + 18.0, 462.0, 15.0, rgb(0x6A567A))
        val P = o.pool
        val fw = (w - 350.0) / max(5.0, P.len)
        P.eachI { f, i ->
            val fx = x + 10.0 + fw * (i + 0.5)
            drawFoe(f, fx - 8.0, 524.0, min(0.88, fw / 92.0), G.t + i, FO(left = true))
            flavorIcon(FOES.getValue(f).love, fx + fw * 0.32, 488.0, 0.7)
        }
    }
    btn(x + w - 314.0, 440.0, 150.0, 56.0, (if (o.def != null) "預設搭配" else "自動搭配"), { o.sel = (o.def ?: autoDeck(o.avail, o.pool, o.n)) }, rgb(0xF7A8C4), BO(size = 19.0))
    val A = ROLES.ks().flt { r -> isZ(r) == o.z }
    A.eachI { r, i ->
        val g = 150.0 / A.len
        val rx = x + w - 152.0 + g * i + 9.0
        roleIcon(r, rx, 492.0, 0.62)
        text(s(o.sel.flt { k -> ROLE.getValue(k) == r }.len), rx + 9.0, 493.0, 14.0, -1, "left", INK)
    }
    text(s(o.sel.len) + "/" + s(o.n), x + w - 76.0, 458.0, 30.0, -1, "center", INK)
    btn(x + w - 314.0, 510.0, 314.0, 60.0, o.ok, tap@{
        if (o.sel.isEmpty()) {
            sfx("no")
            return@tap
        }
                val L = all.flt { q -> o.sel.contains(q) }
        val keep = o.keep
        if (keep != null) keep(L) else SAVE.decks[o.n.toInt()] = L
        save()
        go(o.fn)
    }, (if (t(o.sel.len)) BUTTER else rgb(0xCFC5D6)), BO(size = 26.0))
}
