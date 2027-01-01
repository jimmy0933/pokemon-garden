package com.jimmy.pokemongarden

import android.graphics.Canvas
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** 按鈕選項。 */
class BO(val size: Double = 21.0, val icon: ((Double) -> Unit)? = null, val off: Boolean = false)

// ---------- 版面 ----------
fun Game.resize(w: Int, h: Int) { if (w <= 0 || h <= 0 || w == vw && h == vh && K > 1.0001) return; vw = w; vh = h; sprites.clear(); scenes.clear(); layout() }
fun Game.layout() {
    W = jround(H * clamp(vw.toDouble() / vh, 1.5, 2.3)); K = min(vw / W, vh / H); ox = (vw - W * K) / 2; oy = (vh - H * K) / 2
    CX = W / 2; BS = min(1.0, (W - 8) / WORLD, (trayY() - 88) / (ROWS * CELL)); BY = if (trayTwo()) 70.0 else 74.0; BX = CX - (COLS * CELL + 6) * BS / 2; if (S0?.vs != null) vsLayout()
}
fun Game.vsLayout() {
    val p = vsPanelW() + 16; val l = if (!NET.on || netRole() == "d") p else 6.0; val r = if (!NET.on || netRole() == "z") p else 6.0; val w = W - l - r; BS = min(1.12, w / WORLD); BX = l + (w - WORLD * BS) / 2 + 66 * BS; BY = 66 + (524 - ROWS * CELL * BS) / 2
}
class Panel(val w: Double, val y: Double = 64.0, val h: Double = 526.0)
private fun Game.vsPanelW() = jround(clamp(W * .165, 156.0, 204.0))
fun Game.vsPanel() = Panel(vsPanelW())
/** 超過 8 張卡片就分兩排，戰場縮小一點讓出高度。 */
fun Game.trayTwo() = S0.let { it != null && it.vs == null && it.deck.size > 8 }
fun Game.trayY() = if (trayTwo()) 466.0 else 508.0
class Slot(val two: Boolean, val w: Double, val h: Double, val pos: (Double) -> DoubleArray)
fun Game.traySlot(): Slot {
    val n = S.deck.len; val two = trayTwo(); val col = if (two) ceil(n / 2) else n; val g = 8.0; val w = min(if (two) 132.0 else 98.0, (W - 24) / col - g)
    return Slot(two, w, if (two) 56.0 else 70.0) { i -> val r = if (two && i >= col) 1 else 0; val m = if (r > 0) n - col else col; a(CX - (m * (w + g) - g) / 2 + (i - r * col) * (w + g), trayY() + (if (two) 13.0 + r * 61 else 16.0)) }
}
fun Game.boardPos(x: Double, y: Double) = a((x - BX) / BS, (y - BY) / BS)

// ---------- 按鈕與換頁 ----------
fun inR(b: Hit, x: Double, y: Double) = x >= b.x && x <= b.x + b.w && y >= b.y && y <= b.y + b.h
fun Game.hit(x: Double, y: Double, w: Double, h: Double, fn: (Int) -> Unit) { G.btns.add(Hit(x, y, w, h, null, fn)) }
/** now：按下就生效。"d" 可以拖曳的植物卡、"z" 殭屍方的按鈕（手指不影響植物方）。 */
fun Game.hit(x: Double, y: Double, w: Double, h: Double, fn: (Int) -> Unit, now: String) { G.btns.add(Hit(x, y, w, h, now, fn)) }
fun Game.pressed(x: Double, y: Double, w: Double, h: Double): Boolean { val b = Hit(x, y, w, h, null) {}; return PTR.values.any { inR(b, it.x, it.y) && inR(b, it.cx, it.cy) } }
fun Game.go(fn: () -> Unit) { if (G.fade == null) G.fade = Fade(0.0, fn) }
fun Game.to(s: String): () -> Unit = { go { G.scr = s; G.ask = false } }
fun Game.dots() = ".".repeat(1 + floor(G.t * 2).toInt() % 3)
fun clock(s: Double) = "${(s / 60).toInt()}:" + "%02d".format((s % 60).toInt())
fun FL(k: String) = FLAVORS.getValue(k)
fun ro(r: String) = ROLES.getValue(r)
fun isZ(r: String) = r[0] == 'z'
fun nameOf(k: String) = TOWERS[k]?.n ?: FOES.getValue(k).n
fun Game.pickCard(k: String, ok: Boolean, on: Boolean, id: Int) { if (!ok) { sfx("no"); return }; S.sel = null; S.pick = if (on) null else k; S.drag = if (on) null else id; sfx("tap") }
fun Game.wipe() { val v = SAVE; SAVE = Save().also { it.diff = v.diff; it.custom.putAll(v.custom); it.music = v.music; it.sfx = v.sfx; it.shake = v.shake; it.voice = v.voice; it.zdeck = v.zdeck; it.vpd.putAll(v.vpd); it.vzd.putAll(v.vzd); if (1 !in it.vpd) v.deck?.let { d -> it.vpd[1] = d }; it.vs = v.vs }; G.ask = false; save() }

fun Game.drawNight() {
    val b = scenes.get("night$W", vw, vh, K) { nightScene(this@drawNight.W, 600.0) }
    if (b != null) ctx.canvas.drawBitmap(b, null, full(), ctx.bp.apply { alpha = 255 }) else { ctx.fillStyle = NIGHT; ctx.fillRect(0.0, 0.0, W, H) }
    val t = G.t; for (i in 0 until 7) { val x = (i * 197 + 60) % W; val q = max(0.0, sin(t * (.7 + i % 3 * .3) + i * 2)); if (q > .05) { ctx.globalAlpha = q * .9; star(x, 24.0 + i * 31 % 190, 2.4 + i % 3, rgb(0xFFF8DC)) } }; ctx.globalAlpha = 1.0
    fireflies(14, 0.0, 400.0, W, 180.0)
}
private val NIGHT = Grad(0.0, 0.0, 0.0, 600.0).addColorStop(0.0, rgb(0x171140)).addColorStop(.66, rgb(0x74509A)).addColorStop(1.0, rgb(0xF0A98C))
private val SCR = android.graphics.RectF()
private fun Game.full() = SCR.apply { set(0f, 0f, W.toFloat(), H.toFloat()) }
private fun Game.fireflies(n: Int, x: Double, y: Double, w: Double, h: Double) {
    for (i in 0 until n) { val a = G.t * (.16 + i % 5 * .04) + i * 9.1; val q = .5 + .5 * sin(G.t * (1.3 + i % 4 * .35) + i * 3); ctx.globalAlpha = q * .85; at(x + w * (.5 + .5 * sin(a * 1.1 + i)), y + h * (.5 + .5 * sin(a * 1.7 + i * 5)), .5 + i % 3 * .22) { still("fly", a(-14.0, -14.0, 28.0, 28.0)) { glow(0.0, 0.0, 13.0, rgba(0xFFF2A0, .8)); circ(0.0, 0.0, 2.2, rgb(0xFFFFE8)) } } }; ctx.globalAlpha = 1.0
}
private fun Game.drawBoard() {
    val S = S; val L = LEVELS[S.lv]; val i = BoardInfo(L, S.rows, S.vs != null, W, H, BX, BY, BS); val b = scenes.get("b${S.lv}/${i.vs}/$BX/$BY/$BS", vw, vh, K) { boardScene(i) }
    if (b != null) ctx.canvas.drawBitmap(b, null, full(), ctx.bp.apply { alpha = 255 }) else { ctx.fillStyle = TH.getValue(L.th).bg; ctx.fillRect(0.0, 0.0, W, H) }
}

// ---------- 戰場 ----------
fun Game.drawPlay() {
    val S = S; val t = G.t; ctx.save(); if (S.shake > 0 && SAVE.shake) ctx.translate((rnd() - .5) * 9, (rnd() - .5) * 9); drawBoard(); ctx.translate(BX, BY); ctx.scale(BS, BS)
    S.pick?.let { k ->
        val (bx, by) = boardPos(G.mx, G.my); val hc = floor(bx / CELL); val hr = floor(by / CELL); val c0 = rgba(0xFFFFFF, .2 + sin(t * 5) * .06)
        for (r in rng(0.0, ROWS)) for (c in rng(0.0, COLS)) if (canPlace(c, r)) box(c * CELL + 6, r * CELL + 6, CELL - 12, CELL - 12, 13.0, c0)
        if (canPlace(hc, hr)) { showRange(TOWERS.getValue(k), hc, hr, 1.0); ctx.globalAlpha = .75; drawTower(k, cellX(hc), cellY(hr) - 3, 1.08, TO(t = t)); ctx.globalAlpha = 1.0 }
    }
    S.sel?.let { showRange(it.T, it.c, it.r, LV_RANGE[it.lv - 1]) }
    // 依高度排序，前面的蓋住後面的
    val it = ArrayList<Pair<Double, () -> Unit>>(); val zs = S.vs != null && (!NET.on || netRole() == "z")
    S.rows.each { r -> it.add(cellY(r) - 1 to { at(TREE_X, cellY(r) - 2, if (S.bite > 0 && S.biteR == r) .84 else .74) { fastTree(S.cake / S.cakeMax, t + r) } }); it.add(cellY(r) - 30 to { fastPortal(PORTAL + 4, cellY(r) - 6, t + r, zs && S.zr == r && S.over == null) }) }
    S.tw.each { w -> it.add(w.y to { towerOn(w, t) }) }; S.fo.each { f -> it.add(cellY(f.r) + f.off / 10 + 1 to { foeOn(f, t) }) }
    S.fx.each { f -> if (f.kind == "sleep") it.add(f.y to {
        ctx.save(); ctx.globalAlpha = min(1.0, f.l * 2); ctx.translate(f.x, f.y + 12); ctx.rotate(min(1.0, (f.m - f.l) * 4) * 1.4); drawFoe(if (f.k == "umbrella") "umbrella0" else f.k, 0.0, -20.0, if (FOES.getValue(f.k).big) 1.4 else 1.0, 0.0, FO(left = true)); ctx.restore()
        for (i in 0..1) text("Z", f.x + 12 + i * 13, f.y - 24 - (f.m - f.l) * 34 - i * 14, 15.0 + i * 5, -1, "center", INK)
    }) }
    it.sortBy { q -> q.first }; it.forEach { q -> q.second() }
    for (b in S.sh) shotOn(b); for (f in S.fx) fxOn(f); ctx.globalAlpha = 1.0
    for (p in S.pops) { ctx.globalAlpha = min(1.0, p.l * 2); text(p.s, p.x, p.y, 17.0, p.c, "center", INK) }; ctx.globalAlpha = 1.0; fireflies(9, 0.0, 10.0, COLS * CELL, ROWS * CELL - 20); ctx.restore()
    hud()
}
private fun Game.towerOn(w: Tw, t: Double) {
    val mx = hpMax(w); val hurt = w.hp < mx * .5; val rest = w.T.trap && w.cd > 1; if (w.boost) at(w.x, w.y + 2, 1.0) { still("boost", a(-44.0, -44.0, 88.0, 88.0)) { glow(0.0, 0.0, 42.0, rgba(0xFFC94A, .8)) } }
    drawTower(w.k, w.x + (if (w.bitten > 0) sin(t * 60) * 1.6 else 0.0), w.y - 3, (if (w.born < .3) back(w.born / .3) else 1.0) * 1.08, TO(t + w.c, w.lv, 0.0, max(0.0, w.rec), hurt, rest))
    if (w.hp < mx - 1) { box(w.x - 20, w.y - 48, 40.0, 6.0, 3.0, rgb(0x4A3458), 3.0); box(w.x - 20, w.y - 48, max(3.0, 40 * w.hp / mx), 6.0, 3.0, if (hurt) rgb(0xFF8F6B) else rgb(0x8FDC78)) }
    if (rest) { val q = 1 - w.cd / w.T.rate; arc(w.x + 24, w.y - 30, 7.0, 0.0, TAU, INK, 6.0); arc(w.x + 24, w.y - 30, 7.0, -1.57, -1.57 + TAU * clamp(q, .02, 1.0), BUTTER, 3.0) }
    if (w.nap > 0) { circ(w.x, w.y, 34.0, rgba(0x5A468F, .45)); text("Z", w.x + 10, w.y - 26 + sin(t * 4) * 3, 24.0, -1, "center", INK); text("Z", w.x + 26, w.y - 42 + sin(t * 4 + 1) * 3, 17.0, -1, "center", INK) }
}
private fun Game.foeOn(f: Fo, t: Double) {
    val F = FOES.getValue(f.k); val s = (if (F.big) 1.5 else if (f.k == "bed") 1.12 else 1.1) * (if (f.hit > 0) 1.06 else 1.0); val top = f.y - (if (F.big) 104 else if (f.k == "twins" || f.k == "clock") 84 else if (f.k == "mini") 44 else 70); val q = clamp(f.d / 34, 0.0, 1.0); ctx.save(); ctx.globalAlpha = q * (if (f.fade) .32 else 1.0); if (f.jt > 0) ell(f.x, cellY(f.r) + 24, 16.0, 4.0, rgba(0x2D1B3D, .3))
    drawFoe(if (f.k == "umbrella" && f.sh <= 0) "umbrella0" else f.k, f.x, f.y - 8 - (s - 1) * 26 + (1 - q) * 8, s * (.55 + q * .45), f.t, FO(true, f.slow > 0, f.eat > 0))
    if (f.hp < f.max) { val w = if (F.big) 72.0 else 36.0; box(f.x - w / 2, top, w, 6.0, 3.0, -1, 3.5); box(f.x - w / 2, top, max(3.0, w * (1 - f.hp / f.max)), 6.0, 3.0, MINT) }; ctx.restore() // 睡意條
    if (f.stun > 0) { text("Z", f.x + 14, top + 10 + sin(t * 6) * 3, 20.0, rgb(0xD9C8FB), "center", INK); text("z", f.x + 27, top - 2 + sin(t * 6 + 1) * 3, 15.0, rgb(0xD9C8FB), "center", INK) }
    if (f.mark > 0) circ(f.x + 24, top + 4, 5.5, rgb(0xAEDCCD), 3.4)
    if (f.love > 0) at(f.x, top - 10, 1.0 + f.love * .3) { still("heart", a(-16.0, -14.0, 32.0, 30.0)) { vol(JAM, 3.0, { k -> k.moveTo(0.0, 9.0); k.bezierCurveTo(-16.0, -2.0, -9.0, -13.0, 0.0, -5.0); k.bezierCurveTo(9.0, -13.0, 16.0, -2.0, 0.0, 9.0) }, VP(d = 3.0)); shine(-4.0, -4.0, 1.6, 2.2, .6) } }
}
private val SHOT = a(-26.0, -20.0, 52.0, 40.0)
/** 飛行中的香氣，每種只畫一次。 */
private fun Game.shotOn(b: Sh) {
    fun put(r: Double, s: Double, fn: Art.() -> Unit) { ctx.save(); ctx.translate(b.x, b.y); ctx.rotate(r); ctx.scale(s, s); still("s" + b.k, SHOT, fn); ctx.restore() }
    if (b.roll) { ell(b.x, b.y + 15, 16.0, 5.0, rgba(0x2D1B3D, .3)); ctx.save(); ctx.translate(0.0, -3.0); put(b.x / 17, 1.0) { vol(rgb(0xE3E06A), 5.0, pCirc(0.0, 0.0, 16.0), VP(d = 5.0, inn = { for (i in 0 until 24) circ(cos(i * 2.4) * (i % 7 + 1) * 2.1, sin(i * 2.4) * (i % 7 + 1) * 2.1, .9, rgba(0x788214, .5)) })); leaf(0.0, -15.0, 10.0, 5.0, -.4, LEAF, 0.0) }; ctx.restore(); return }
    when (b.k) {
        "pomeg" -> put(b.x / 30, 1.0) { vol(rgb(0xFF5F7D), 3.6, pCirc(0.0, 0.0, 5.4), VP(d = 2.0)); shine(-1.6, -1.8, 1.0, 1.5, .5) }
        "lavender" -> put(0.0, 1.0) { glow(0.0, 0.0, 16.0, rgba(0xC9B6FA, .7)); vol(rgb(0xC9B6FA), 3.6, pCirc(0.0, 0.0, 8.0), VP(d = 3.0)); text("z", 0.0, 0.0, 12.0, -1, "center", INK) }
        "clover" -> put(b.x / 20, 1.0) { for (i in 0..3) { ctx.save(); ctx.rotate(i * 1.571); vol(rgb(0x8FDC78), 2.6, { k -> k.moveTo(0.0, 0.0); k.bezierCurveTo(-7.0, -3.0, -5.0, -10.0, 0.0, -7.0); k.bezierCurveTo(5.0, -10.0, 7.0, -3.0, 0.0, 0.0) }, VP(d = 1.6)); ctx.restore() } }
        "euca" -> put(b.x / 40, 1.0) { vol(rgb(0xAEDCCD), 3.6, pCirc(0.0, 0.0, 6.6), VP(d = 2.5)); ctx.seg(-4.0, 2.0, 4.0, -2.0, rgba(0x2F7A6A, .5), .9) }
        "bamboo" -> put(0.0, 1.0) { ctx.seg(-24.0, 0.0, -8.0, 0.0, rgba(0xFFFFFF, .6), 3.0); leaf(-12.0, 0.0, 30.0, 6.0, 0.0, rgb(0xA5D468)) }
        "lily" -> put(b.x / 30, 1.0) { glow(0.0, 0.0, 16.0, rgba(0xFFFFFF, .4)); bell(0.0, 0.0, .44, -1) }
        "mint" -> put(0.0, 1.0) { glow(0.0, 0.0, 16.0, rgba(0xC8FFF0, .5)); leaf(-8.0, 0.0, 17.0, 7.0, .3, rgb(0xA5EAD0)) }
        "foxtail" -> put(0.0, 1.0) { ctx.seg(-15.0, 0.0, -6.0, 0.0, rgba(0xFFF0B0, .6), 2.0); vol(rgb(0xFFE08A), 3.0, pEll(0.0, 0.0, 6.0, 3.8), VP(d = 1.8)); for (i in -2..2) ctx.seg(i * 2.0, 2.0, i * 2.0 + 1, -2.0, rgba(0xB87A10, .5), .7) }
        else -> { ell(b.tx, b.ty + 16, 10.0, 4.0, rgba(0x2D1B3D, .3)); put(b.p * 7, 1.0) { circ(0.0, 1.0, 9.0, rgb(0x6A5AB0)); flower(-6.0, 0.0, 1.2, rgb(0xA59BF0)); flower(6.0, -2.0, 1.2, rgb(0xAAC8FF)); flower(0.0, 6.0, 1.2, rgb(0xF7B6D6)); flower(0.0, -6.0, 1.1, rgb(0xD0B8FF)) } }
    }
}
private fun Game.fxOn(f: Fx) {
    val a = clamp(f.l / f.m, 0.0, 1.0)
    when (f.kind) {
        "beam" -> { val an = atan2(f.y2 - f.y, f.x2 - f.x); val len = hypot(f.x2 - f.x, f.y2 - f.y); ctx.globalAlpha = min(1.0, a * 1.6); for (i in 0..3) { val q = (1 - a) * .8 + i * .16; if (q > 1) continue; val x = f.x + cos(an) * len * q; val y = f.y + sin(an) * len * q; arc(x, y, 13 + q * 13, an - .9, an + .9, rgba(INK, .55), 7.0); arc(x, y, 13 + q * 13, an - .9, an + .9, f.c, 4.5); arc(x + 1, y, 12 + q * 13, an - .6, an + .6, -1, 1.4) } }
        "ring" -> { ctx.globalAlpha = a; val r = f.rad * (1 - a * .7); circ(f.x, f.y, r, rgba(f.c, .16)); arc(f.x, f.y, r, 0.0, TAU, f.c, 6.0); arc(f.x, f.y, max(1.0, r - 4), 0.0, TAU, rgba(0xFFFFFF, .6), 1.6) }
        "zap" -> { ctx.globalAlpha = a; val p = listOf(a(f.x, f.y), a((f.x + f.x2) / 2, (f.y + f.y2) / 2 - 16), a(f.x2, f.y2)); line(p, INK, 9.0); line(p, rgb(0xE8F26A), 5.0); line(p, rgba(0xFFFFFF, .8), 1.8); circ(f.x2, f.y2, 9.0, -1) }
        null -> { ctx.globalAlpha = a; circ(f.x, f.y, f.r, f.c); circ(f.x - f.r * .3, f.y - f.r * .3, f.r * .35, rgba(0xFFFFFF, .7)) }
    }
}

// ---------- 輸入：每根手指各自記錄，兩個人可以同時按 ----------
/** 畫面剛換、還沒重畫前，舊按鈕不能按。 */
private fun Game.find(x: Double, y: Double) = if (G.seen != G.scr || G.seenS !== S0) null else G.btns.lastOrNull { inR(it, x, y) }
fun Game.down(id: Int, px: Double, py: Double) {
    val x = (px - ox) / K; val y = (py - oy) / K; if (G.fade != null) return; val b = find(x, y); val p = Finger(x, y, x, y, b?.now == "z"); PTR[id] = p
    if (!p.z) { G.mx = x; G.my = y }; if (b?.now != null) b.fn(id)
}
fun Game.move(id: Int, px: Double, py: Double) { val x = (px - ox) / K; val y = (py - oy) / K; val p = PTR[id]; if (p != null) { p.cx = x; p.cy = y }; if (p == null || !p.z) { G.mx = x; G.my = y } }
fun Game.up(id: Int, px0: Double, py0: Double) {
    val px = (px0 - ox) / K; val py = (py0 - oy) / K; val d = PTR.remove(id) ?: return; if (d.z) return; G.mx = px; G.my = py; if (G.fade != null) return
    val b = find(px, py); val S = S0; val drag = S != null && S.drag == id; if (drag) S!!.drag = null
    if (b != null && b.now == null && inR(b, d.x, d.y)) { if (!G.ask || G.scr != "set") sfx("tap"); b.fn(id); return }
    if (G.scr != "play" || S == null || S.paused || S.over != null) return
    val (x, y) = boardPos(px, py); val c = floor(x / CELL); val r = floor(y / CELL); val on = c >= 0 && r >= 0 && c < COLS && r < ROWS && (S.vs != null || py < trayY())
    if (b != null && !(drag && on && b.now == null)) return // 還在卡片上：保持選取，改用點的
    val k = S.pick; if (k != null) { if (!on || doPlace(k, c, r)) S.pick = null; return }
    S.sel = if (on) S.tw.firstOrNull { it.c == c && it.r == r && it !== S.sel } else null; if (S.sel != null) sfx("tap")
}
fun Game.cancel(id: Int) { PTR.remove(id); S0?.let { if (it.drag == id) it.drag = null } }
/** 離開 App：戰局自動暫停、語音停止。 */
fun Game.hide() { PTR.clear(); S0?.let { it.drag = null; if (it.over == null && G.scr == "play" && !it.paused) doPause(true) }; VO.auto = false; hush() }

// ---------- 主迴圈 ----------
fun Game.update(dt: Double) {
    G.t += dt; if (G.scr == "play" && S0 != null) for (i in 0 until (if (S.over != null) 1 else S.speed.toInt())) step(dt)
    G.toast?.let { it.t -= dt; if (it.t <= 0) G.toast = null }
    G.fade?.let { f -> f.t += dt; val fn = f.fn; if (f.t > .2 && fn != null) { f.fn = null; fn() }; if (f.fn == null && G.fade === f) { if (f.t < 2 && f.t > .21 && scenes.pending) f.t = max(.2, f.t - dt) else if (f.t > .42) G.fade = null } }
    netTick(dt); voiceTick(); music()
}
/** 畫一格。c 是整個畫面的畫布。 */
fun Game.draw(c: Canvas) {
    ctx.canvas = c; ctx.reset(); c.drawColor(INK); c.save(); c.translate(ox.toFloat(), oy.toFloat()); c.scale(K.toFloat(), K.toFloat()); c.clipRect(0f, 0f, W.toFloat(), H.toFloat()); G.btns = ArrayList(); G.seen = G.scr; G.seenS = S0
    when (G.scr) {
        "title" -> drawTitle(); "map" -> drawMap(); "set" -> drawSettings(); "dex" -> drawDex(); "play" -> if (S0 != null) drawPlay() else G.scr = "title"
        "vs" -> drawVs(); "vsmode" -> drawVsMode(); "net" -> drawNet(); "intro" -> drawIntro(); "deck" -> drawDeck()
    }
    if (G.scr != "play" && S0?.vs != null) { S0 = null; layout() }
    if (G.scr == "title") G.from = "title"; if (G.scr != "intro") VO.auto = false
    G.fade?.let { f -> val q = if (f.t < .2) f.t / .2 else (.42 - f.t) / .22; ctx.beginPath(); ctx.path.fillType = android.graphics.Path.FillType.EVEN_ODD; ctx.rect(0.0, 0.0, W, H); val r = max(0.0, (1 - clamp(q, 0.0, 1.0)) * W * .62); if (r > 0) ctx.arc(CX, H / 2, r, 0.0, TAU); ctx.fillPath(ctx.path, INK) }
    c.restore()
}

// ---------- 各畫面共用的小動作 ----------
private fun Game.flip() { SAVE.vs.flip = !SAVE.vs.flip; save() }
fun Game.vsExit() { if (!NET.on) go { G.scr = "vs" } else if (NET.host) netLobby() else netLeave() }
fun Game.vsAgain(swap: Boolean) { if (NET.on) netAgain(swap) else go { if (swap) flip(); startVersus() } }
fun Game.vsGo() { if (NET.on) netStart() else go { startVersus() } }
fun Game.vsMap(n: Double) { val c = vsCfg(); c.lv = (c.lv + n + LEVELS.len) % LEVELS.len; save() }
fun Game.netNumOk() = (NET.num.toIntOrNull() ?: 0) in 1..254
fun Game.netKey(c: String) { if (c == "←") NET.num = NET.num.dropLast(1) else if (c == "→") { if (netNumOk()) netJoin(NET.ip.substringBeforeLast('.') + "." + NET.num.toInt()) } else if (NET.num.length < 3) NET.num += c }
val PAD = "123456789←0→".map { "$it" }
fun Game.pauseList(n: Double, y0: Double, gap: Double) {
    val b = ArrayList<Triple<String, Int, () -> Unit>>(); b.add(Triple("繼續", BUTTER) { doPause(false) })
    if (!NET.on) { b.add(Triple("功能介紹", rgb(0x8FC7EE)) { openGuide("play") }); b.add(Triple("重新開始", MINT) { go { if (S.vs != null) startVersus() else startLevel(S.lv) } }) }
    val vs = S.vs != null; b.add(Triple(if (vs) "離開對戰" else "回到地圖", rgb(0xF7A8C4)) { if (NET.on) netLeave() else to(if (vs) "vs" else "map")() })
    b.eachI { q, i -> btn(CX - 140, y0 + i * gap, 280.0, if (n == 4.0) 42.0 else 50.0, q.first, q.third, q.second, BO(size = 20.0)) }
}
fun Game.ring(o: Over, i: Double) { if (!o.rang[i.toInt()]) { o.rang[i.toInt()] = true; sfx("star") } }
class Rule(val n: String, val d: String, val draw: (Game) -> Unit)
val RULES = listOf(
    Rule("左右對戰", "植物守左邊的果樹，殭屍從右邊的夢境門走過來。多數植物只打自己那一排，每一排都要有人守。") { g -> g.drawTower("lily", -22.0, 0.0, .62, TO(t = g.G.t)); g.drawFoe("cap", 24.0, 0.0, .6, g.G.t, FO(left = true)) },
    Rule("香味相剋", "香味有花、薄荷、草、果四種。用殭屍最愛的香味，效果是 1.5 倍，頭上會冒出愛心。") { g -> listOf("sweet", "cold", "salty", "sour").eachI { f, i -> g.flavorIcon(f, if (i % 2 > 0) 17.0 else -17.0, if (i < 2) -16.0 else 16.0, 1.1) } },
    Rule("種植與升級", "點卡片再點空地，或直接拖過去。點種好的植物可以升級到 3 級，升級會把耐啃值補滿；收回能拿回七成露珠。") { g -> g.drawTower("morning", 0.0, 0.0, .85, TO(t = g.G.t, look = 3.0)) },
    Rule("露珠", "露珠用來種植物和升級。荷葉婆婆會收集，哄睡殭屍會拿到，夜裡也會慢慢增加。") { g -> g.ICON.dew(2.4) },
    Rule("果子和星星", "殭屍走到果樹會偷吃果子，吃光就輸了。一顆都沒少拿 3 星，剩一半以上 2 星，過關 1 星。最後一波拖太久天會亮，殭屍會越來越想睡。") { g -> g.fastTree(1.0, g.G.t) },
    Rule("雙人對戰", "難度決定雙方能帶幾種角色：簡單 4、一般 8、困難 12。殭屍方點夢境門選排再派殭屍。技能有快跑、催眠、提神、造夢，開場時會說明。") { g -> g.fastPortal(0.0, 0.0, g.G.t, true) }
)
/** 手機的返回鍵。回傳 false 代表在標題，交給系統離開 App。 */
fun Game.back(): Boolean {
    if (G.fade != null) return true; val S = S0
    when (G.scr) {
        "title" -> return false
        "play" -> if (S != null && S.over == null) doPause(!S.paused)
        "vs" -> if (NET.on) netLeave() else to("vsmode")(); "net" -> if (NET.st == "idle") to("vsmode")() else netLeave()
        "set" -> to(if (G.from == "map") "map" else "title")(); "dex" -> to(G.dexFrom)(); "intro" -> to(if (G.dexBack) "dex" else "title")(); "deck" -> to(G.deck?.back ?: "title")()
        else -> to("title")()
    }
    return true
}
