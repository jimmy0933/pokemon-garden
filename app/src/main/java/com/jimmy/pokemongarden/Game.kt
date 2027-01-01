package com.jimmy.pokemongarden

import android.graphics.Canvas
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

/** 遊戲需要手機幫忙做的事：連線、語音、存檔。 */
interface Host {
    fun netHost(); fun netFind(); fun netJoin(ip: String); fun netSend(s: String); fun netClose(); fun netIp(): String
    fun say(id: String, text: String, pitch: Double, rate: Double); fun hushVoice()
    fun store(json: String)
}

/** 一局遊戲的全部狀態。規則、畫面、連線都寫成它的擴充函式，分在各個檔案。 */
class Game(val host: Host, saved: String?, maxBytes: Long = 96L shl 20, sync: Boolean = false) : Painter(Ctx(Canvas(), false), Sprites(maxBytes, sync)) {
    val G = Ui()
    var S0: St? = null
    val S: St get() = S0!!
    var SAVE = Save.read(saved)
    val NET = Net()
    val VO = Vo()
    val synth = Synth()
    val scenes = Scenes(sync)
    // 版面：高度固定 600，寬度跟著手機比例延伸；K 是每單位幾個像素
    var W = 960.0; val H = 600.0; var CX = 480.0; var BX = 84.0; var BY = 74.0; var BS = 1.0; var ox = 0.0; var oy = 0.0; var vw = 960; var vh = 600
    val PTR = HashMap<Int, Finger>()
    internal val lastSfx = HashMap<String, Long>(); internal var musAt = 0.0; internal var musI = 0
}

const val SPX = COLS * CELL + 44
const val LANE = SPX + 24
const val PORTAL = COLS * CELL + 38
const val TREE_X = -34.0
const val WORLD = COLS * CELL + 138
fun cellX(c: Double) = c * CELL + CELL / 2
fun cellY(r: Double) = r * CELL + CELL / 2
fun cellKey(c: Double, r: Double) = s(c) + "," + s(r)

fun Game.save() = host.store(SAVE.json())
fun Game.diffNow(): Diff = SAVE.custom.let { c -> if (SAVE.diff == "custom") Diff(c["hp"]!!, c["sp"]!!, c["sugar"]!!, c["cake"]!!, c["amt"]!!) else DIFFS.getValue(SAVE.diff).v!! }
fun Game.starsOf(lv: Double) = SAVE.stars[SAVE.diff]?.get(lv.toInt()) ?: 0.0

// ---------- 聲音 ----------
fun Game.tone(f: Double, dur: Double, type: String, vol: Double, f2: Double = 0.0, at: Double = 0.0) = synth.tone(f, dur, type, vol, f2, at)
fun Game.sfx(k: String) {
    if (k != "no" && k != "tap") netLog("x") { put(k) }
    val v = SAVE.sfx / 2; val n = System.nanoTime() / 1000000; if (v <= 0 || n - (lastSfx[k] ?: 0L) < 60) return; lastSfx[k] = n
    fun q(f: Double, d: Double, ty: String, vol: Double, f2: Double = 0.0, at: Double = 0.0) = tone(f, d, ty, vol * v, f2, at)
    when (k) {
        "tap" -> q(620.0, .06, "sine", .1, 820.0); "no" -> q(210.0, .13, "square", .04, 150.0)
        "place" -> { q(260.0, .12, "sine", .18, 480.0); q(780.0, .1, "triangle", .06, 0.0, .08) }
        "up" -> a(523.0, 698.0, 880.0).eachI { f, i -> q(f, .14, "triangle", .1, 0.0, i * .07) }
        "crunch" -> q(240.0, .06, "square", .03, 150.0); "sell" -> q(700.0, .14, "triangle", .08, 350.0); "hit" -> q(340.0, .05, "triangle", .035, 220.0)
        "full" -> { q(500.0, .12, "sine", .06, 760.0); q(380.0, .2, "sine", .05, 250.0, .1) }
        "boom" -> q(150.0, .25, "sine", .16, 60.0); "puff" -> q(900.0, .2, "sine", .04, 300.0)
        "bite" -> { q(170.0, .1, "square", .08, 100.0); q(130.0, .16, "square", .08, 80.0, .12) }
        "wave" -> { q(440.0, .14, "triangle", .1); q(587.0, .22, "triangle", .1, 0.0, .15) }
        "star" -> q(1046.0, .25, "triangle", .11, 1318.0); "win" -> a(392.0, 523.0, 587.0, 784.0).eachI { f, i -> q(f, .28, "triangle", .12, 0.0, i * .13) }
        "lose" -> a(370.0, 311.0, 247.0).eachI { f, i -> q(f, .34, "triangle", .12, 0.0, i * .2) }
    }
}
fun Game.music() {
    if (SAVE.music <= 0) { musAt = 0.0; return }
    val now = synth.time; val v = SAVE.music / 2 * (if (VO.on) .25 else 1.0); fun hz(n: Int) = 440 * pow(2.0, (n - 69) / 12.0)
    if (musAt < now) musAt = now + .05
    while (musAt < now + .25) {
        val at = musAt - now; val i = musI % 48; val n = TUNE[i]
        if (n > 0) tone(hz(n + 12), .5, "sine", .035 * v, 0.0, at)
        if (i % 3 == 0) tone(hz(LOW[i / 3] + 12), .6, "triangle", .04 * v, 0.0, at) else tone(hz(LOW[i / 3] + 24), .18, "sine", .012 * v, 0.0, at)
        musAt += .23; musI++
    }
}

// ---------- 關卡 ----------
fun towersFor(lv: Double) = T_ORDER.take(UNLOCK[lv.toInt()])
/** 第一次出現在第幾關。 */
fun firstLv(k: String): Double = if (k in FOES) LEVELS.indexOfFirst { (if (k == "mini") "twins" else k).let { q -> q in it.pool || q in it.boss } } + 1.0 else UNLOCK.indexOfFirst { it > T_ORDER.indexOf(k) } + 1.0

/** 每關的殭屍種類隨難度增減：角色數量 4 時最多 4 種，超過 8 時每多 2 種角色就多混進 1 種已登場的殭屍。 */
fun poolOf(lv: Double, amt: Double): List<String> {
    val P = LEVELS[lv].pool; if (amt < 8) { val top = (P.filter { firstLv(it) == lv + 1 } + P.filter { firstLv(it) != lv + 1 }).take(amt.toInt()); return P.filter { it in top } }
    return P + F_ORDER.filter { it != "mini" && !FOES.getValue(it).big && it !in P && firstLv(it) <= lv + 1 }.sortedByDescending { firstLv(it) }.take(floor((amt - 8) / 2).toInt())
}
fun Game.startLevel(lv: Double) {
    val d = diffNow(); val s = St(lv, d, SAVE.diff, deckFor(towersFor(lv), d.amt), poolOf(lv, d.amt)); LEVELS[lv].block.each { s.taken.add(cellKey(it[0], it[1])) }
    for (r in rng(0.0, ROWS)) if (r !in s.rows) for (c in rng(0.0, COLS)) s.taken.add(cellKey(c, r))
    s.sugar = jround((175 + lvPow(lv) * 9) * d.sugar); S0 = s; layout(); G.scr = "play"
}
/** 第二章的成長放緩，靠更多殭屍種類提高變化。 */
fun lvPow(lv: Double) = if (lv < 10) lv else 7 + (lv - 10) * .45

object BAL { const val base = 2.0; const val wave = 1.15; const val lv = .55; const val hpw = .09; const val hpl = .05; const val drip = 2.4 }

fun Game.waveList(lv: Double, w: Double): MutableList<String> {
    val L = LEVELS[lv]; val out = ArrayList<String>(); var b = BAL.base + w * BAL.wave + lvPow(lv) * BAL.lv; if (w == L.waves - 1) b *= 1.3
    val P = S.pool; val open = P.take(max(1, ceil(P.size * min(1.0, (w + 1) / (L.waves * .55))).toInt())) // 新的種類隨波次逐步加入
    while (b > .3) { val k = open.random(); out.add(k); b -= FOES.getValue(k).w }
    if (w == L.waves - 1) L.boss.forEachIndexed { i, k -> out.add(out.size * (i + 1) / (L.boss.size + 1), k) }
    return out
}
/** 輪流出現在不同排，避免全擠在同一條。 */
fun Game.freeRow(): Double { val r = S.rows.filter { it !in S.last }.random(); S.last.add(r); if (S.last.size > S.rows.size - 2) S.last.removeAt(0); return r }
fun Game.callWave() {
    val S = S0 ?: return; if (S.over != null || S.wave >= S.waves || S.queue.isNotEmpty()) return
    if (S.wave > 0 && S.next > 1) { val b = jround(S.next * 1.5); S.sugar += b; pop(COLS * CELL / 2, 40.0, "提早開始 +" + s(b), BUTTER) }
    S.queue = waveList(S.lv, S.wave); S.wave++; S.qT = 0.0; S.next = 0.0; S.banner = Banner(0.0, if (S.wave == S.waves) "最後一波！" else "第 " + s(S.wave) + " 波"); sfx("wave")
}
fun Game.spawn(k: String, r: Double, d: Double = 0.0): Fo {
    val F = FOES.getValue(k); val v = S.vs; val m = S.d.hp * (if (v != null) vsHp(v) else 1 + (S.wave - 1) * BAL.hpw + lvPow(S.lv) * BAL.hpl); val hp = F.hp * m
    val f = Fo(++S.nid, k, r, d, hp, hp, sh = F.shield * m, t = rnd() * 9, act = or(F.nap) { or(F.heal) { F.call } } * .6, x = SPX - d, y = cellY(r), off = (rnd() - .5) * 10)
    S.fo.add(f); if (v == null && SAVE.dex.add(k)) { save(); G.toast = Toast(k, 3.5) }; return f
}
fun Game.pop(x: Double, y: Double, s: String, c: Int) { netLog("p") { put(r2(x)).put(r2(y)).put(s).put(c) }; S.pops.add(Pop(x, y, s, c)) }
fun Game.addFx(o: Fx) { netLog("f") { put(o.kind).put(o.k).put(r2(o.x)).put(r2(o.y)).put(r2(o.l)).put(o.c).put(r2(o.rad)).put(r2(o.x2)).put(r2(o.y2)) }; S.fx.add(o) }
fun Game.burst(x: Double, y: Double, c: Int, n: Int, v: Double) {
    netLog("b") { put(r2(x)).put(r2(y)).put(c).put(n).put(v) }
    repeat(n) { val a = rnd() * TAU; val q = v * (.4 + rnd()); S.fx.add(Fx(null, x, y, .5, .5, c, cos(a) * q, sin(a) * q, 2 + rnd() * 4)) }
}
private val WHITE = -1

/** 讓殭屍聞到香氣。thru：1 無視枕頭和雨傘、2 只繞過雨傘。 */
/** 最後一波拖太久時天漸漸亮，殭屍越來越想睡，不會僵持不下。 */
private const val DAWN = 90.0
fun Game.feed(f: Fo, dmg0: Double, fl: String?, thru: Int = 0) {
    if (f.hp <= 0 || f.fade) return; var dmg = dmg0 * (1 + max(0.0, S.late - DAWN) / 30); val F = FOES.getValue(f.k)
    if (f.mark > 0) dmg *= f.markV; if (fl == F.love) { dmg *= 1.5; f.love = .4 }
    if (F.armor > 0 && thru != 1) dmg = max(dmg * .25, dmg - F.armor)
    f.hit = .12; if (f.sh > 0 && thru == 0) { f.sh -= dmg; if (f.sh <= 0) { f.sh = 0.0; burst(f.x - 20, f.y - 10, rgb(0xFFD95E), 14, 130.0); sfx("boom") }; return }
    f.hp -= dmg
    if (f.hp <= 0) {
        var luck = 1.0; for (w in S.tw) if (w.k == "clover" && w.nap <= 0 && w.r == f.r) luck = max(luck, 1 + TOWERS.getValue("clover").luck * (1 + (w.lv - 1) * .5))
        val v = S.vs; val g = max(1.0, jround(F.gold * S.d.sugar * (if (v != null) VT.gold else 1.0) * luck)); S.sugar += g; pop(f.x, f.y - 30, "+" + s(g), WHITE); sfx("full"); if (v != null) v.fed++ else SAVE.fed[f.k] = (SAVE.fed[f.k] ?: 0.0) + 1
        addFx(Fx("sleep", f.x, f.y, 1.1, 1.1, k = f.k))
        if (F.split) { spawn("mini", f.r, max(0.0, f.d - 16)); spawn("mini", f.r, f.d + 12) }
    }
}
val Tw.T get() = TOWERS.getValue(k)
fun hpOf(T: Plant) = or(T.hp) { T_HP }
fun hpMax(w: Tw) = hpOf(w.T) * LV_HP[w.lv - 1]
fun rangeOf(w: Tw) = if (w.T.range > 0) w.T.range * LV_RANGE[w.lv - 1] else 9999.0
fun upCost(w: Tw) = if (w.lv >= 3) 0.0 else jround(w.T.cost * (if (w.lv == 1.0) .9 else 1.5) / 5) * 5
fun sellVal(w: Tw) = jround(w.paid * .7)
fun Game.canPlace(c: Double, r: Double) = c >= 0 && r >= 0 && c < COLS && r < ROWS && cellKey(c, r) !in S.taken && S.tw.none { it.c == c && it.r == r }
fun Game.place(k: String, c: Double, r: Double): Boolean {
    val T = TOWERS.getValue(k); if (S.sugar < T.cost || !canPlace(c, r)) { sfx("no"); return false }
    S.sugar -= T.cost; S.tw.add(Tw(++S.nid, k, c, r, cellX(c), cellY(r), hp = hpOf(T), paid = T.cost, cd = if (T.every > 0) T.every * .6 else if (T.trap) 1.0 else .3)); burst(cellX(c), cellY(r) + 18, WHITE, 8, 80.0); sfx("place"); return true
}
fun Game.upgrade(w: Tw) { val c = upCost(w); if (c <= 0 || S.sugar < c) { sfx("no"); return }; S.sugar -= c; w.paid += c; w.lv++; w.hp = hpMax(w); w.born = 0.0; burst(w.x, w.y, BUTTER, 16, 120.0); sfx("up") }
fun Game.sell(w: Tw) { S.sugar += sellVal(w); pop(w.x, w.y - 20, "+" + s(sellVal(w)), BUTTER); S.tw.remove(w); S.sel = null; sfx("sell") }

/** f 有值時追著牠飛（拋物線、狙擊）。 */
private fun Game.shoot(w: Tw, T: Plant, r: Double, dmg: Double, f: Fo? = null) {
    val y = w.y - 10; val dur = if (T.splash > 0) .85 else 0.0; S.sh.add(Sh(w.k, r, w.x + 16, y, cellY(r) - 10, w.x + 16, y, f, f?.x ?: 0.0, f?.y ?: 0.0, dmg, T, w.lv, dur = dur))
    netLog("s") { put(w.k).put(r2(w.x + 16)).put(r2(y)).put(r).put(r2(f?.x ?: -1.0)).put(r2(f?.y ?: 0.0)).put(f?.id ?: 0.0).put(dur) }
}
fun flyMove(b: Sh, dt: Double, sp: Double) { b.x += sp * dt; b.y += (b.gy - b.y) * min(1.0, dt * 9); if (b.x > PORTAL) b.dead = true }
fun lob(b: Sh, dt: Double) { b.p += dt / b.dur; val q = min(1.0, b.p); b.x = b.sx + (b.tx - b.sx) * q; b.y = b.sy + (b.ty - b.sy) * q - sin(q * PI) * 95; if (b.p >= 1) b.dead = true }
fun homing(b: Sh, dt: Double): Boolean { val a = atan2(b.ty - 8 - b.y, b.tx - b.x); val m = 760 * dt; if (hypot(b.tx - b.x, b.ty - 8 - b.y) > m + 8) { b.x += cos(a) * m; b.y += sin(a) * m; return false }; b.dead = true; return true }
private fun seen(f: Fo) = f.hp > 0 && !f.gone && !f.fade && f.d > 26
private val BURST = mapOf("mint" to rgb(0xA5EAD0), "foxtail" to rgb(0xFFE08A), "pomeg" to rgb(0xFF5F7D), "lavender" to rgb(0xB39AF5), "clover" to rgb(0xB5EC9A), "euca" to rgb(0xC9EBE0), "bamboo" to rgb(0xA5D468))
private fun Game.hitFoe(b: Sh, f: Fo) {
    val T = b.T!!; val F = FOES.getValue(f.k); if (T.mark > 0) { f.markV = max(if (f.mark > 0) f.markV else 1.0, 1 + T.mark + b.lv * .05); f.mark = 3.0 }
    val shut = f.sh > 0 && !T.snipe
    if (T.stun > 0 && !shut && !F.immune && f.stun < -1.6) f.stun = (T.stun + b.lv * .25) * (if (F.big) .4 else 1.0)
    if (T.slow > 0 && !shut && !F.immune) f.slow = T.slow + b.lv * .4
    feed(f, b.dmg, T.fl, if (T.snipe) 1 else 0); burst(f.x - 8, b.y, BURST[b.k] ?: WHITE, 4, 80.0); sfx("hit")
}
fun hopY(f: Fo) = if (f.jt > 0) sin(f.jt / .7 * PI) * 62 else 0.0
private fun Game.foeStep(f: Fo, dt: Double) {
    val F = FOES.getValue(f.k); f.t += dt; f.age += dt; f.hit -= dt; f.slow -= dt; f.love -= dt; f.mark -= dt; f.stun -= dt; f.eat -= dt
    if (F.fade) f.fade = f.age > 2.5 && f.age % 6 < 2.2
    val dash = if ((S.vs?.dash ?: 0.0) > 0) 1.55 else 1.0; var v = F.sp * S.d.sp * (if (f.slow > 0) .5 else 1.0) * dash
    if (!F.haste && S.fo.any { it.hp > 0 && FOES.getValue(it.k).haste && hypot(it.x - f.x, it.y - f.y) < 125 }) v *= 1.4
    if (f.stun <= 0) {
        var w: Tw? = null; if (!F.fly && f.jt <= 0) for (q in S.tw) if (q.r == f.r && f.x - q.x < 50 && f.x - q.x > -14 && (w == null || q.x > w.x)) w = q
        if (f.push > 0) { val m = min(f.push, 170 * dt); f.push -= m; f.d = max(0.0, f.d - m) }
        else if (f.jt > 0) { f.jt -= dt; f.d += 112 / .7 * dt }
        else if (w != null && F.jump && !f.jumped) { f.jumped = true; f.jt = .7; sfx("puff") }
        else if (w != null) { w.hp -= F.eat * dt * (if (f.slow > 0) .6 else 1.0) * dash; w.bitten = .15; f.eat = .2; f.crT -= dt; if (f.crT <= 0) { f.crT = .55; sfx("crunch") } }
        else f.d += v * dt
        // 特殊能力
        val each = or(F.nap) { or(F.heal) { F.call } }
        if (f.d > 60 && each > 0) { f.act -= dt; if (f.act <= 0) {
            f.act = each
            if (F.nap > 0) {
                val can = S.tw.filter { it.nap <= 0 && !it.T.wall && (F.big || it.r == f.r && f.x - it.x > -10 && f.x - it.x < CELL * 4) }; val c = if (F.big) can.shuffled().take(2) else can.sortedByDescending { it.x }.take(1)
                c.each { it.nap = 3.0; burst(it.x, it.y, rgb(0xC3A8F5), 8, 80.0) }; if (c.isNotEmpty()) { addFx(Fx("ring", f.x, f.y - 10, .5, .5, rgb(0xC3A8F5), rad = 70.0)); sfx("puff") }
            }
            if (F.heal > 0) { addFx(Fx("ring", f.x, f.y, .5, .5, WHITE, rad = 135.0)); for (o in S.fo) if (hypot(o.x - f.x, o.y - f.y) < 135) o.hp = min(o.max, o.hp + min(120.0, o.max * .16)) }
            if (F.call > 0 && S.fo.size < 60) { spawn("mini", S.rows.filter { abs(it - f.r) <= 1 }.random(), max(0.0, f.d - 20)); if (F.big) spawn("mini", f.r, f.d + 20); addFx(Fx("ring", f.x, f.y, .4, .4, rgb(0xFFE08A), rad = 60.0)) }
        } }
    }
    f.x = SPX - f.d; f.y = cellY(f.r) + f.off - hopY(f)
    if (f.d >= LANE) { f.gone = true; S.cake -= F.bite; S.shake = .3; S.bite = .5; S.biteR = f.r; burst(f.x, f.y, rgb(0xFF8F6B), 12, 120.0); sfx("bite") }
}
val GAIN = a(1.0, 1.7, 2.6)
private fun Game.towerStep(w: Tw, dt: Double) {
    val T = w.T; w.born += dt; w.rec -= dt; w.bitten -= dt; if (w.nap > 0) { w.nap -= dt; return }; if (T.boost > 0 || T.wall) return
    if (T.gain > 0) { if (S.wave > 0 || S.vs != null) { w.cd -= dt; if (w.cd <= 0) { w.cd = T.every; val g = jround(T.gain * GAIN[w.lv - 1] * S.d.sugar); S.sugar += g; w.rec = .2; pop(w.x, w.y - 30, "+" + s(g), WHITE) } }; return }
    var b = 1.0; for (o in S.tw) if (o.k == "lantern" && o.nap <= 0 && hypot(o.x - w.x, o.y - w.y) < rangeOf(o)) b = max(b, 1 + o.T.boost * o.lv)
    w.boost = b > 1; w.cd -= dt * b; if (w.cd > 0) return
    val R = rangeOf(w); val reach = if (T.multi) 1 else 0; val inR = S.fo.filter { seen(it) && (if (T.area) hypot(it.x - w.x, it.y - w.y) < R else abs(it.r - w.r) <= reach && it.x > w.x - 16 && it.x - w.x < R) }.sortedBy { it.x }; if (inR.isEmpty()) { w.cd = 0.0; return }
    val dmg = T.dmg * LV_DMG[w.lv - 1]; val first = inR[0]; w.cd = T.rate; w.rec = .2
    if (T.trap) { addFx(Fx("ring", first.x, first.y, .4, .4, rgb(0xFFB3D0), rad = 60.0)); burst(first.x, first.y - 8, rgb(0xFF9CC4), 14, 130.0); feed(first, dmg, T.fl, 1); sfx("boom") }
    else if (T.beam) { addFx(Fx("beam", w.x + 20, w.y - 6, .4, .4, rgb(0xFFE08A), x2 = min(PORTAL, w.x + R), y2 = w.y - 6)); sfx("puff"); inR.each { feed(it, dmg, T.fl, 2) } }
    else if (T.pulse > 0) { addFx(Fx("ring", w.x, w.y, .5, .5, rgb(0xDFF6FF), rad = R)); sfx("puff"); for (f in inR) { feed(f, dmg, T.fl); if (!FOES.getValue(f.k).immune) f.slow = max(f.slow, T.pulse + w.lv * .3) } }
    else if (T.push > 0) { addFx(Fx("beam", w.x + 16, w.y - 4, .45, .45, rgb(0xF2FFE6), x2 = w.x + R, y2 = w.y - 4)); sfx("puff"); for (f in inR) { feed(f, dmg, T.fl); val F = FOES.getValue(f.k); if (!F.immune) f.push = max(f.push, if (F.big) 8.0 else (T.push + w.lv * 8) * (if (F.heavy) .5 else 1.0)) } }
    else if (T.multi) S.rows.each { r -> if (abs(r - w.r) <= 1) shoot(w, T, r, dmg) }
    else if (T.roll) { S.sh.add(Sh(w.k, w.r, w.x + 20, w.y, w.y, dmg = dmg, T = T, roll = true)); netLog("r") { put(w.k).put(r2(w.x + 20)).put(w.r) }; sfx("place") }
    else if (T.snipe) shoot(w, T, w.r, dmg, inR.maxByOrNull { it.hp })
    else if (T.splash > 0) shoot(w, T, w.r, dmg, first)
    else if (T.chain > 0) {
        var cur: Fo? = first; var fx = w.x; var fy = w.y; val done = HashSet<Fo>(); var i = 0
        while (i < T.chain + w.lv - 1) { val c = cur ?: break; addFx(Fx("zap", fx, fy - 6, .22, .22, x2 = c.x, y2 = c.y)); feed(c, dmg * pow(.85, i.toDouble()), T.fl, 2); done.add(c); fx = c.x; fy = c.y; cur = S.fo.firstOrNull { it !in done && seen(it) && hypot(it.x - fx, it.y - fy) < 125 }; i++ }
        sfx("hit")
    }
    else shoot(w, T, w.r, dmg)
}
private fun Game.shotStep(b: Sh, dt: Double) {
    if (b.roll) { flyMove(b, dt, 260.0); for (f in S.fo.toList()) if (f.r == b.r && seen(f) && f.id !in b.done && abs(f.x - b.x) < 32) { b.done.add(f.id); feed(f, b.dmg, b.T!!.fl, 2); burst(f.x, f.y, rgb(0xFFE14A), 5, 90.0); sfx("boom") }; return }
    val g = b.f; if (g != null && g.hp > 0 && !g.gone) { b.tx = g.x; b.ty = g.y }
    if (b.dur > 0) {
        lob(b, dt); if (!b.dead) return; val r = b.T!!.splash * (1 + (b.lv - 1) * .12); for (f in S.fo.toList()) if (!f.gone && hypot(f.x - b.tx, f.y - b.ty) < r) feed(f, b.dmg * (if (f.r == b.r) 1.0 else .6), b.T.fl, 2)
        addFx(Fx("ring", b.tx, b.ty, .3, .3, WHITE, rad = r)); burst(b.tx, b.ty, WHITE, 10, 120.0); sfx("boom"); return
    }
    if (g != null) { if (homing(b, dt) && g.hp > 0 && !g.gone) hitFoe(b, g); return }
    flyMove(b, dt, 430.0); var q: Fo? = null; for (f in S.fo) if (f.r == b.r && seen(f) && f.x > b.x - 26 && f.x < b.x + 14 && (q == null || f.x < q.x)) q = f
    if (q != null) { b.dead = true; hitFoe(b, q) }
}
fun Game.step(dt: Double) {
    val S = S0 ?: return; val v = S.vs; if (S.paused) return; if (NET.on && !NET.host && v != null) { netStep(dt); return }
    if (S.over != null) { S.overT += dt; stepFx(dt); return }
    S.t += dt; S.tip -= dt; if (S.shake > 0) S.shake -= dt; if (S.bite > 0) S.bite -= dt; S.banner?.let { it.t += dt; if (it.t > 2) S.banner = null }
    if (v != null) vsStep(v, dt)
    else {
        if (S.wave > 0) { S.drip += dt * BAL.drip * S.d.sugar; if (S.drip >= 1) { S.sugar += floor(S.drip); S.drip %= 1.0 } } // 夜裡慢慢凝結的露珠
        if (S.queue.isNotEmpty()) { S.qT -= dt; if (S.qT <= 0) { val k = S.queue.removeAt(0); spawn(k, freeRow()); S.qT = (if (FOES.getValue(k).big) 4.0 else max(1.3, 2.8 - lvPow(S.lv) * .1 - S.wave * .08)) / S.d.sp; if (S.queue.isEmpty()) S.next = 20.0 } }
        else if (S.wave < S.waves) { S.next -= dt; if (S.fo.isEmpty() && S.wave > 0) S.next = min(S.next, 5.0); if (S.next <= 0) callWave() }
        else { val was = S.late; S.late += dt; if (was < DAWN && S.late >= DAWN) { S.banner = Banner(0.0, "天快亮了！"); } }
    }
    for (f in S.fo.toList()) foeStep(f, dt)
    S.tw.removeAll { w -> if (w.hp > 0) false else { burst(w.x, w.y, rgb(0x8FDC78), 16, 130.0); pop(w.x, w.y - 24, "被吃掉了", rgb(0xFFD0D0)); sfx("bite"); if (S.sel === w) S.sel = null; true } }
    for (w in S.tw) towerStep(w, dt)
    for (b in S.sh) shotStep(b, dt)
    S.sh.removeAll { it.dead }; S.fo.removeAll { it.hp <= 0 || it.gone }; stepFx(dt)
    if (v != null) { if (S.cake <= 0) { S.cake = 0.0; vsEnd(v, "z") } else if (v.left <= 0) vsEnd(v, "d") }
    else if (S.cake <= 0) { S.cake = 0.0; end(false) } else if (S.wave >= S.waves && S.queue.isEmpty() && S.fo.isEmpty()) end(true)
}
fun Game.stepFx(dt: Double) {
    for (f in S.fx) { f.l -= dt; f.x += f.vx * dt; f.y += f.vy * dt }; S.fx.removeAll { it.l <= 0 }
    for (p in S.pops) { p.l -= dt; p.y -= 28 * dt }; S.pops.removeAll { it.l <= 0 }
}
fun Game.end(win: Boolean) {
    S.overT = 0.0; S.sel = null; S.pick = null; val st = if (!win) 0.0 else if (S.cake == S.cakeMax) 3.0 else if (S.cake >= S.cakeMax / 2) 2.0 else 1.0
    val o = Over(win, st); S.over = o; sfx(if (win) "win" else "lose"); save(); if (!win) return
    val n = S.lv.toInt(); if (n + 1 > SAVE.cleared) { SAVE.cleared = n + 1.0; if (n + 1 < LEVELS.size && UNLOCK[n + 1] > UNLOCK[n]) o.unlock = T_ORDER[UNLOCK[n + 1] - 1] }
    val m = SAVE.stars.getOrPut(S.diff) { HashMap() }; m[n] = max(m[n] ?: 0.0, st); save()
}

// ---------- 出場植物 ----------
const val DECK = 8.0
/** 單人每種角色數量各記一套；8 種沿用舊存檔。 */
fun Game.soloDeck(n: Double): List<String>? = SAVE.decks[n.toInt()] ?: if (n == DECK) SAVE.deck else null
fun Game.deckFor(avail: List<String>, n: Double): List<String> { if (avail.size <= n) return avail; return (soloDeck(n) ?: emptyList()).filter { it in avail }.distinct().take(n.toInt()).ifEmpty { avail.take(n.toInt()) } }
fun autoDeck(avail: List<String>, pool: List<String>, n: Double): List<String> {
    val love = pool.groupingBy { FOES.getValue(it).love }.eachCount(); val out = listOf("lotus", "lily", "taro").filter { it in avail }.toMutableList()
    fun sc(k: String) = TOWERS.getValue(k).let { T -> (if (T.fl != null) (love[T.fl] ?: 0) * 1.2 else 2.2) + T.cost / 90 }
    val rest = avail.filter { it !in out }.sortedByDescending { sc(it) }; val per = HashMap<String, Int>()
    for (k in rest) { if (out.size >= n) break; val f = TOWERS.getValue(k).fl ?: "-"; if ((per[f] ?: 0) >= 2) continue; per[f] = (per[f] ?: 0) + 1; out.add(k) }
    for (k in rest) if (out.size < n && k !in out) out.add(k); return T_ORDER.filter { it in out }
}
fun Game.enterLevel(lv: Double) {
    val a = towersFor(lv); val n = diffNow().amt; if (a.size <= n) return startLevel(lv)
    openDeck(DeckOpt(n, a, (poolOf(lv, n) + LEVELS[lv].boss).distinct(), "第 " + s(lv + 1) + " 關　" + LEVELS[lv].n, "map", "出發", { startLevel(lv) }))
}
fun Game.openDeck(o: DeckOpt) {
    G.deck = o; G.dk = null
    if (o.sel.isEmpty()) { val auto = autoDeck(o.avail, o.pool, o.n); o.sel = if (soloDeck(o.n) == null) auto else deckFor(o.avail, o.n).let { d -> d + auto.filter { it !in d }.take(max(0, o.n.toInt() - d.size)) } }
    G.scr = "deck"
}
