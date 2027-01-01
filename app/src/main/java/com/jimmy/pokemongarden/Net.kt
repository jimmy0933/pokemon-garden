package com.jimmy.pokemongarden

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.max

// 同一個 Wi-Fi 的連線對戰。房主負責算戰局並廣播快照；加入的人只送操作、把快照補間成順暢畫面。
class Snap(val T: Double, val at: Map<Double, Double>)
class Net {
    var on = false; var host = false; var st = "idle"; var msg = ""; val rooms = java.util.TreeMap<String, Double>(); var num = ""; var cfg: VsCfg? = null; var sent = ""; var mid = 0; var ip = ""
    val ev = ArrayList<JSONArray>(); val buf = ArrayList<Snap>(); var ct: Double? = null; var tk = 0.0
    companion object { /** 訊息格式版本，兩台要相同。 */ const val V = 6; const val LAG = .13; const val RATE = 1 / 15.0 }
}
fun r2(v: Double) = Math.round(v * 100) / 100.0
fun Game.vsCfg(): VsCfg = if (NET.on && !NET.host) NET.cfg ?: SAVE.vs else SAVE.vs
fun Game.netRole() = if (vsCfg().flip == NET.host) "z" else "d" // 房主坐左邊；flip＝房主當殭屍
fun Game.seatName(i: Double) = if (NET.on) (if ((i == 0.0) == NET.host) "你" else "對方") else "玩家 " + s(i + 1)
fun roomNo(ip: String) = ip.substringAfterLast('.').toIntOrNull() ?: 0
fun roomName(ip: String) = listOf("鈴蘭", "荷葉", "薄荷", "蒲公英", "繡球", "檸檬", "燈籠草", "楓葉")[roomNo(ip) % 8] + "花園"
private fun Game.nsend(t: String, fn: JSONObject.() -> Unit = {}) = host.netSend(JSONObject().put("t", t).apply(fn).toString())
/** 房主把特效和音效記下來，跟著下一個快照送出。 */
inline fun Game.netLog(k: String, fn: JSONArray.() -> Unit) { if (NET.on && NET.host && S0?.vs != null && NET.ev.size < 240) NET.ev.add(JSONArray().put(k).apply(fn)) }
/** 對方觸發的換頁不能被自己的轉場擋掉。 */
private fun Game.force(fn: () -> Unit) { G.fade = Fade(0.0, fn) }

fun Game.netReset(st: String, msg: String = "") { NET.on = false; NET.host = false; NET.st = st; NET.msg = msg; NET.rooms.clear(); NET.num = ""; NET.cfg = null; NET.sent = ""; NET.ev.clear(); NET.buf.clear() }
fun Game.netLeave() = go { host.netClose(); netReset("idle"); G.scr = "net" }
fun Game.netHost() { netReset("host"); NET.host = true; NET.ip = host.netIp(); if (NET.ip.isEmpty()) netReset("idle", "還沒連上 Wi-Fi，先連線或開熱點再試") else host.netHost() }
fun Game.netFind() { netReset("find"); NET.ip = host.netIp(); if (NET.ip.isEmpty()) netReset("idle", "還沒連上 Wi-Fi，先連線再試") else host.netFind() }
fun Game.netJoin(ip: String) { netReset("join"); NET.ip = ip; host.netJoin(ip) }

/** 連線狀態與訊息都從這裡進來（在畫面執行緒呼叫）。 */
fun Game.onNet(type: String, data: String) {
    when (type) {
        "ready" -> if (data.isNotEmpty()) NET.ip = data
        "room" -> if (NET.st == "find") NET.rooms[data] = G.t
        "err" -> netReset("idle", if (data == "join") "連不上這個房間，確認兩台在同一個 Wi-Fi、房號正確" else if (data == "port") "開房失敗，請關掉 App 再試一次" else "找房間失敗，請檢查 Wi-Fi")
        "open" -> nsend("hi") { put("v", Net.V) }
        "close" -> {
            val was = NET.on; val m = NET.msg
            if (!NET.host) { if (NET.st == "idle") return; host.netClose(); netReset("idle", m.ifEmpty { "連線中斷了" }) }
            else { val ip = NET.ip; netReset("host", m.ifEmpty { if (was) "對方離開了，等待重新加入" else "" }); NET.host = true; NET.ip = ip }
            if (was) { G.scr = "net"; G.fade = Fade(.2, null); if (S0 != null) { S0 = null; layout() } } // 立刻離開戰場，不留半套狀態
        }
        "msg" -> try { netMsg(JSONObject(data)) } catch (e: JSONException) { /* 壞掉的封包直接略過 */ } catch (e: IllegalArgumentException) { }
    }
}
private fun whole(v: Double, a: Double, b: Double) = v == Math.floor(v) && v in a..b
private fun Game.netMsg(m: JSONObject) {
    val T = m.optString("t")
    if (T == "hi") {
        if (m.optInt("v") != Net.V) { NET.msg = "兩台的遊戲版本不同，請都更新到最新版"; if (!NET.host) { host.netClose(); netReset("idle", NET.msg) }; return }
        G.score = a(0.0, 0.0); if (NET.host) { NET.on = true; NET.msg = ""; NET.sent = ""; force { G.scr = "vs" } } else NET.st = "hi"; return
    }
    val S = S0; val play = NET.on && S?.vs != null && G.scr == "play"
    if (T == "pause") { if (play && S!!.over == null) S.paused = m.optBoolean("b"); return }
    if (NET.host) {
        if (!play || S == null) return
        if (T == "again") { if (S.over != null && G.fade == null) netAgain(m.optBoolean("swap")); return }
        if (S.over != null || S.paused) return; val k = m.optString("k"); val r = m.optDouble("r")
        if (netRole() == "d") { if (T == "send" && (k in VCARD || k in VSKILL) && vsCan(k)) vsSend(k, if (whole(r, 0.0, ROWS - 1)) r else 2.0); return } // 對方是殭屍方
        if (T == "place") { val c = m.optDouble("c"); if (k in TOWERS && whole(c, 0.0, COLS - 1) && whole(r, 0.0, ROWS - 1) && canPlace(c, r) && S.sugar >= TOWERS.getValue(k).cost) place(k, c, r); return }
        val w = S.tw.firstOrNull { it.id == m.optDouble("id") } ?: return
        if (T == "up" && upCost(w) > 0 && S.sugar >= upCost(w)) upgrade(w) else if (T == "sell") sell(w)
        return
    }
    // 以下是加入者收到房主的訊息
    when (T) {
        "cfg", "start" -> {
            if (!NET.on && NET.st != "hi") return; val cfg = VsCfg.read(m.optJSONObject("c")) ?: return
            if (T == "start") { NET.on = true; val id = m.optInt("m"); force { NET.cfg = cfg; NET.mid = id; startVersus() }; return }
            NET.cfg = cfg; if (!NET.on) { NET.on = true; force { G.scr = "vs" } }
        }
        "lobby" -> if (NET.on) force { G.scr = "vs" }
        "s" -> if (play && S!!.mid == m.optInt("m")) netApply(m)
    }
}

// ---------- 房主 ----------
fun Game.netStart() { NET.mid++; nsend("start") { put("m", NET.mid).put("c", SAVE.vs.json()) }; force { startVersus() } }
fun Game.netAgain(swap: Boolean) { if (!NET.host) { nsend("again") { put("swap", swap) }; return }; if (swap) { SAVE.vs.flip = !SAVE.vs.flip; save() }; netStart() }
fun Game.netLobby() { nsend("lobby"); go { G.scr = "vs" } }
private fun bit(vararg b: Boolean) = b.foldIndexed(0) { i, a, v -> if (v) a or (1 shl i) else a }
private fun row(vararg v: Any) = JSONArray().also { a -> v.forEach { a.put(if (it is Double) r2(it) else it) } }
fun Game.netTick(dt: Double) {
    if (NET.st == "find") NET.rooms.entries.removeAll { G.t - it.value > 4 }
    if (!NET.on || !NET.host) return
    if (G.scr == "vs") { val c = SAVE.vs.json(); val s = c.toString(); if (s != NET.sent) { NET.sent = s; nsend("cfg") { put("c", c) } }; return }
    val S = S0 ?: return; val v = S.vs ?: return; if (G.scr != "play" || S.told || S.paused) return
    NET.tk -= dt; if (NET.tk > 0 && S.over == null) return; NET.tk = Net.RATE; if (S.over != null) S.told = true
    nsend("s") {
        put("m", S.mid).put("T", r2(S.t)).put("su", r2(S.sugar)).put("ck", S.cake).put("en", r2(v.en)).put("pr", r2(v.prep)).put("le", r2(v.left)).put("lv", v.lv).put("da", r2(v.dash)).put("ru", v.rush).put("se", v.sent).put("fe", v.fed)
        put("cd", JSONObject().also { q -> v.cd.m.forEach { (k, x) -> if (x > 0) q.put(k, r2(x)) } })
        put("tw", JSONArray().also { q -> S.tw.each { w -> q.put(row(w.id, T_ORDER.indexOf(w.k), w.c, w.r, w.lv, max(0.0, w.nap), bit(w.rec > 0, w.boost, w.bitten > 0), w.paid, jround(w.hp), if (w.T.trap) w.cd else 0.0)) } })
        put("fo", JSONArray().also { q -> S.fo.each { f -> q.put(row(f.id, F_ORDER.indexOf(f.k), f.d, f.off, f.hp, f.max, bit(f.slow > 0, f.stun > 0, f.mark > 0, f.sh > 0, f.fade, f.jt > 0, f.eat > 0, f.love > 0), f.r)) } })
        put("ev", JSONArray(NET.ev)).put("ov", S.over?.vs ?: "").put("sc", JSONArray().put(G.score[0]).put(G.score[1]))
    }
    NET.ev.clear()
}

// ---------- 加入者 ----------
private fun JSONArray.n(i: Int, a: Double, b: Double): Double { val x = getDouble(i); require(!x.isNaN() && !x.isInfinite()); return clamp(x, a, b) }
private fun JSONObject.n(k: String, a: Double, b: Double): Double { val x = getDouble(k); require(!x.isNaN() && !x.isInfinite()); return clamp(x, a, b) }
private val SFX_OK = setOf("place", "up", "sell", "hit", "full", "boom", "puff", "bite", "wave", "win", "crunch")
private fun Game.netApply(m: JSONObject) {
    val S = S; val v = S.vs!!; val T = m.n("T", 0.0, 1e5); S.sugar = m.n("su", 0.0, 1e7); val ck = m.n("ck", 0.0, 10.0)
    v.en = m.n("en", 0.0, VMAX); v.prep = m.n("pr", -9.0, 99.0); v.left = m.n("le", 0.0, 999.0); v.lv = m.n("lv", 0.0, 6.0); v.dash = m.n("da", -9.0, 9.0); v.rush = m.optBoolean("ru"); v.sent = m.n("se", 0.0, 1e5); v.fed = m.n("fe", 0.0, 1e5)
    v.cd = Cds().also { q -> val c = m.getJSONObject("cd"); for (k in c.keys()) if (k in VCARD || k in VSKILL) q[k] = c.n(k, -9.0, 60.0) }
    val old = S.tw.associateBy { it.id }; val tw = m.getJSONArray("tw")
    S.tw = MutableList(minOf(tw.length(), 66)) { i ->
        val a = tw.getJSONArray(i); val id = a.getDouble(0); val k = T_ORDER[a.n(1, 0.0, T_ORDER.len - 1)]; val c = a.n(2, 0.0, COLS - 1); val r = a.n(3, 0.0, ROWS - 1); val lv = a.n(4, 1.0, 3.0); val w = old[id] ?: Tw(id, k, c, r, cellX(c), cellY(r), lv); val fl = a.getInt(6)
        if (w.lv != lv) { w.lv = lv; w.born = 0.0 }; w.nap = a.n(5, 0.0, 9.0); if ((fl and 1) != 0) w.rec = .2; w.boost = (fl and 2) != 0; w.bitten = if ((fl and 4) != 0) .15 else 0.0; w.paid = a.n(7, 0.0, 1e5); w.hp = a.n(8, 0.0, 1e5); w.cd = a.n(9, -99.0, 99.0); w
    }
    S.sel?.let { if (it !in S.tw) S.sel = null }
    val fold = S.fo.associateBy { it.id }; val at = HashMap<Double, Double>(); val fo = m.getJSONArray("fo")
    S.fo = MutableList(minOf(fo.length(), 400)) { i ->
        val a = fo.getJSONArray(i); val id = a.getDouble(0); val d = a.n(2, 0.0, 1e4); val hp = a.n(4, 0.0, 1e6); val b = a.getInt(6); val f = fold[id] ?: Fo(id, F_ORDER[a.n(1, 0.0, F_ORDER.len - 1)], a.n(7, 0.0, ROWS - 1), d, hp, hp, off = a.n(3, -9.0, 9.0), t = rnd() * 9)
        if (hp < f.hp) f.hit = .12; f.hp = hp; f.max = a.n(5, 1.0, 1e6); fun on(q: Int) = if ((b and q) != 0) 1.0 else 0.0
        f.slow = on(1); f.stun = on(2); f.mark = on(4); f.sh = on(8); f.fade = on(16) > 0; f.eat = on(64); if (on(32) > 0) { if (f.jt <= 0) f.jt = .7 } else f.jt = 0.0; if (on(128) > 0) f.love = .3; at[id] = d; f
    }
    NET.buf.add(Snap(T, at)); if (NET.buf.size > 30) NET.buf.removeAt(0)
    val want = T - Net.LAG; val ct = NET.ct; NET.ct = if (ct == null || abs(want - ct) > .5) want else ct + (want - ct) * .06
    if (ck < S.cake) { S.shake = .3; S.bite = .5 }; S.cake = ck
    val ev = m.getJSONArray("ev"); for (i in 0 until minOf(ev.length(), 240)) netEvent(ev.getJSONArray(i))
    val ov = m.optString("ov"); if (ov == "d" || ov == "z") { S.over = Over(true, vs = ov); S.overT = 0.0; S.sel = null; S.pick = null; S.drag = null; val sc = m.getJSONArray("sc"); G.score = a(sc.n(0, 0.0, 999.0), sc.n(1, 0.0, 999.0)) }
}
private fun Game.netEvent(e: JSONArray) {
    fun p(i: Int) = e.n(i, -99.0, 999.0)
    when (e.optString(0)) {
        "x" -> e.optString(1).let { if (it in SFX_OK) sfx(it) }
        "n" -> S.banner = Banner(e.n(1, 0.0, 2.0), e.optString(2).take(12))
        "p" -> pop(p(1), p(2), e.optString(3).take(12), e.getInt(4))
        "b" -> burst(p(1), p(2), e.getInt(3), e.n(4, 0.0, 20.0).toInt(), e.n(5, 0.0, 200.0))
        "s" -> { val k = e.optString(1); if (k in TOWERS) { val r = e.n(4, 0.0, ROWS - 1); val h = p(5) >= 0; S.sh.add(Sh(k, r, p(2), p(3), cellY(r) - 10, p(2), p(3), tx = if (h) p(5) else 0.0, ty = p(6), id = e.getDouble(7), home = h, dur = e.n(8, 0.0, 1.0))) } }
        "r" -> { val k = e.optString(1); val r = e.n(3, 0.0, ROWS - 1); if (k in TOWERS) S.sh.add(Sh(k, r, p(2), cellY(r), cellY(r), roll = true)) }
        "f" -> { val kd = e.optString(1); val k = e.optString(2); if (kd == "sleep" && k in FOES || kd == "ring" || kd == "zap" || kd == "beam") { val l = e.n(5, .05, 2.0); S.fx.add(Fx(kd, p(3), p(4), l, l, e.getInt(6), k = k, rad = e.n(7, 0.0, 300.0), x2 = p(8), y2 = p(9))) } }
    }
}
/** 加入者每格：只做補間與特效，不計算勝負。 */
fun Game.netStep(dt: Double) {
    val S = S; if (S.over != null) { S.overT += dt; stepFx(dt); return }
    if (S.shake > 0) S.shake -= dt; if (S.bite > 0) S.bite -= dt; S.banner?.let { it.t += dt; if (it.t > 2) S.banner = null }
    for (w in S.tw) { w.born += dt; w.rec -= dt }
    val B = NET.buf; val ct = (NET.ct ?: 0.0) + dt; if (NET.ct != null) NET.ct = ct; while (B.size > 2 && B[1].T <= ct) B.removeAt(0)
    for (f in S.fo) {
        f.t += dt; f.hit -= dt; f.love -= dt; val p = B.getOrNull(0)?.at?.get(f.id); val q = B.getOrNull(1)?.at?.get(f.id)
        if (p != null && q != null) f.d = p + (q - p) * clamp((ct - B[0].T) / max(.01, B[1].T - B[0].T), 0.0, 1.5) else if (q != null) f.d = q
        if (f.jt > 0) f.jt = max(.01, f.jt - dt); f.x = SPX - f.d; f.y = cellY(f.r) + f.off - hopY(f)
    }
    for (b in S.sh) {
        if (b.roll) { flyMove(b, dt, 260.0); continue }
        if (b.home) { S.fo.firstOrNull { it.id == b.id }?.let { b.tx = it.x; b.ty = it.y }; if (b.dur > 0) lob(b, dt) else homing(b, dt); continue }
        flyMove(b, dt, 430.0); if (S.fo.any { it.r == b.r && !it.fade && it.x > b.x - 26 && it.x < b.x + 14 }) b.dead = true
    }
    S.sh.removeAll { it.dead }; stepFx(dt)
}

// ---------- 玩家操作：本機直接做，加入者送給房主 ----------
fun Game.isGuest() = NET.on && !NET.host && S0?.vs != null
fun Game.doPlace(k: String, c: Double, r: Double): Boolean { if (!isGuest()) return place(k, c, r); if (S.sugar < TOWERS.getValue(k).cost || !canPlace(c, r)) { sfx("no"); return false }; nsend("place") { put("k", k).put("c", c).put("r", r) }; return true }
fun Game.doUp(w: Tw) { if (!isGuest()) upgrade(w) else if (upCost(w) <= 0 || S.sugar < upCost(w)) sfx("no") else nsend("up") { put("id", w.id) } }
fun Game.doSell(w: Tw) { if (!isGuest()) { sell(w); return }; nsend("sell") { put("id", w.id) }; S.sel = null }
fun Game.doSend(k: String) { if (!isGuest()) { vsSend(k, S.zr); return }; if (!vsCan(k)) sfx("no") else { nsend("send") { put("k", k).put("r", S.zr) }; sfx("tap") } }
fun Game.doPause(b: Boolean) { S.paused = b; if (NET.on && S.vs != null) nsend("pause") { put("b", b) } }
