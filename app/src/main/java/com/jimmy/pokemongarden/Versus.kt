package com.jimmy.pokemongarden

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

// 雙人對戰：一人放植物、一人派殭屍。殭屍方吃光果子就贏，植物方撐到天亮就贏。
val VCARD: Map<String, Double> = F_ORDER.filter { it != "mini" }.associateWith { k -> FOES.getValue(k).let { if (it.big) 230.0 else jround(it.w * 14) } }
/** 難度：越難，雙方能帶的角色越多；c 種類數、m 殭屍精神修正（由自動對戰校正）。 */
class Amt(val n: String, val c: Double, val m: Double)
val VAMT = listOf(Amt("簡單", 4.0, 1.06), Amt("一般", 8.0, .96), Amt("困難", 12.0, .92))
val VD0 = listOf("lily lotus taro hydra", "lily lotus taro mint hydra lemon morning bamboo", "lily lotus taro mint puff hydra lemon lantern morning pomeg mimosa bamboo").map { it.split(" ") }
val VZ0 = listOf("cap slipper blanket boss", "cap slipper blanket pillow tramp twins cloud boss", "cap slipper blanket pillow tramp twins bubble umbrella cloud milk music boss").map { it.split(" ") }
class Skill(val n: String, val cost: Double, val cd: Double, val d: String)
val VSKILL = linkedMapOf("dash" to Skill("快跑", 40.0, 18.0, "全體加速 5 秒"), "nap" to Skill("催眠", 55.0, 24.0, "最強 3 個植物睡 5 秒"), "wake" to Skill("提神", 50.0, 22.0, "全體恢復四成精神"), "dream" to Skill("造夢", 45.0, 0.0, "夢能量變快"))
class Bal(val n: String, val v: Double)
val VBAL = listOf(Bal("幫植物方", .9), Bal("公平", 1.0), Bal("幫殭屍方", 1.12))
const val VMAX = 300.0
const val VPREP = 12.0
/** 殭屍精神倍率（由自動對戰校正，依對戰分鐘數）。 */
val VMAP = mapOf(2.0 to 1.4, 3.0 to .93, 5.0 to .75)
/** 平衡參數：en 能量基本速度、up 造夢加成、grow 隨時間成長、hp 每分鐘精神成長、gold 哄睡賺露珠倍率、sugar 植物方固定收入。 */
object VT { const val en = 6.0; const val up = 1.3; const val grow = .04; const val hp = .6; const val gold = .4; const val sugar = 5.0 }

/** 每種難度各記一套陣容。 */
fun Game.vsDeck(z: Boolean, a: Double): List<String> {
    val all = if (z) SAVE.vzd else SAVE.vpd; val own = all[a.toInt()] ?: if (a == 1.0) (if (z) SAVE.zdeck else SAVE.deck) else null; val D = if (z) VCARD.keys else TOWERS.keys
    return (own ?: emptyList()).filter { it in D }.distinct().take(VAMT[a].c.toInt()).ifEmpty { (if (z) VZ0 else VD0)[a] }
}
fun Game.vsOpenDeck(z: Boolean) {
    val a = vsCfg().amt; val n = VAMT[a].c
    openDeck(DeckOpt(n, if (z) VCARD.keys.toList() else T_ORDER, if (z) emptyList() else vsDeck(true, a), VAMT[a].n + "：" + (if (z) "殭屍方" else "植物方") + "選 " + s(n) + " 種", "vs", "選好了", { G.scr = "vs" }, vsDeck(z, a), z, true, (if (z) VZ0 else VD0)[a]) { L -> (if (z) SAVE.vzd else SAVE.vpd)[a.toInt()] = L })
}
fun Game.startVersus() {
    val c = vsCfg(); startLevel(c.lv); val S = S; S.deck = vsDeck(false, c.amt); S.zdeck = vsDeck(true, c.amt); S.rows = listOf(0.0, 1.0, 2.0, 3.0, 4.0); S.taken = HashSet(LEVELS[c.lv].block.map { cellKey(it[0], it[1]) })
    S.d = Diff(1.0, 1.25, 1.0, 10.0, 8.0); S.cake = 10.0; S.cakeMax = 10.0; S.sugar = 220.0; S.wave = 1.0; S.waves = 1.0; S.tip = 0.0
    S.vs = Vs(c.flip, c.min * 60, c.min * 60, VPREP, 40.0, VBAL[c.bal].v, VMAP.getValue(c.min) * VAMT[c.amt].m)
    S.banner = Banner(0.0, "準備時間"); S.mid = NET.mid; NET.buf.clear(); NET.ev.clear(); NET.ct = null; layout()
}
fun vsRate(v: Vs) = (VT.en + v.lv * VT.up + (v.dur - v.left) * VT.grow) * v.bal * (if (v.rush) 1.5 else 1.0)
fun vsHp(v: Vs) = v.map * (1 + (v.dur - v.left) / 60 * VT.hp)
fun vsCost(k: String, v: Vs) = if (k == "dream") 45 + v.lv * 30 else VCARD[k] ?: VSKILL.getValue(k).cost
fun Game.vsCan(k: String): Boolean { val v = S.vs!!; return S.over == null && !S.paused && v.prep <= 0 && v.en >= vsCost(k, v) && v.cd[k] <= 0 && !(k == "dream" && v.lv >= 6) && !((k == "dash" || k == "wake") && S.fo.isEmpty()) && !(k == "nap" && S.tw.all { it.T.gain > 0 }) }
fun Game.vsBan(t: Double, s: String) { S.banner = Banner(t, s); netLog("n") { put(t).put(s) } }
fun Game.vsSend(k: String, r: Double): Boolean {
    val v = S.vs!!; if (!vsCan(k)) { sfx("no"); return false }; v.en -= vsCost(k, v)
    if (k in VCARD) { spawn(k, if (r in S.rows) r else S.zr); v.sent++; v.cd[k] = if (FOES.getValue(k).big) 25.0 else .5; sfx("tap"); return true }
    v.cd[k] = VSKILL.getValue(k).cd
    when (k) {
        "dream" -> v.lv++
        "dash" -> v.dash = 5.0
        "wake" -> for (f in S.fo) { f.hp = min(f.max, f.hp + f.max * .4); burst(f.x, f.y - 10, rgb(0xC3A8F5), 5, 60.0) }
        "nap" -> S.tw.filter { it.T.gain <= 0 && it.nap <= 0 }.sortedByDescending { it.paid }.take(3).each { it.nap = 5.0; burst(it.x, it.y, rgb(0xC3A8F5), 12, 90.0) }
    }
    if (k != "dream") vsBan(.5, VSKILL.getValue(k).n + "！"); sfx(if (k == "dream") "up" else "wave"); return true
}
fun Game.vsStep(v: Vs, dt: Double) {
    if (v.dash > 0) v.dash -= dt; for (e in v.cd.m.entries) if (e.value > 0) e.setValue(e.value - dt)
    if (v.prep > 0) { v.prep -= dt; if (v.prep <= 0) { vsBan(0.0, "開始！"); sfx("wave") }; return }
    v.left -= dt; v.en = min(VMAX, v.en + vsRate(v) * dt)
    v.trick += dt * VT.sugar; if (v.trick >= 1) { val n = floor(v.trick); S.sugar += n; v.trick -= n }
    if (!v.rush && v.left <= 30) { v.rush = true; vsBan(0.0, "最後 30 秒！"); sfx("wave") }
}
fun Game.vsEnd(v: Vs, who: String) {
    S.over = Over(true, vs = who); S.overT = 0.0; S.sel = null; S.pick = null; S.drag = null; v.left = max(0.0, v.left)
    G.score[if ((who == "d") == !v.flip) 0 else 1]++; sfx("win")
}
