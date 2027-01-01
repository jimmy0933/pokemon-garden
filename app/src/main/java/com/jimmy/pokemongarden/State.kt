package com.jimmy.pokemongarden

import org.json.JSONArray
import org.json.JSONObject

// ---------- 戰局狀態 ----------
/** 種下的植物。 */
class Tw(
    val id: Double, val k: String, val c: Double, val r: Double, val x: Double, val y: Double, var lv: Double = 1.0, var hp: Double = 0.0, var paid: Double = 0.0, var cd: Double = 0.0,
    var bitten: Double = 0.0, var born: Double = 0.0, var rec: Double = 0.0, var nap: Double = 0.0, var boost: Boolean = false
)
/** 場上的殭屍；d 是走了多遠。 */
class Fo(
    val id: Double, val k: String, val r: Double, var d: Double, var hp: Double, var max: Double, var sh: Double = 0.0, var slow: Double = 0.0, var t: Double = 0.0, var age: Double = 0.0, var act: Double = 0.0, var hit: Double = 0.0,
    var mark: Double = 0.0, var markV: Double = 1.0, var stun: Double = -9.0, var jt: Double = 0.0, var eat: Double = 0.0, var x: Double = -99.0, var y: Double = -99.0, val off: Double = 0.0,
    var love: Double = 0.0, var push: Double = 0.0, var crT: Double = 0.0, var jumped: Boolean = false, var fade: Boolean = false, var gone: Boolean = false
)
/** 飛行中的香氣。 */
class Sh(
    val k: String, val r: Double, var x: Double, var y: Double, val gy: Double, val sx: Double = 0.0, val sy: Double = 0.0, val f: Fo? = null, var tx: Double = 0.0, var ty: Double = 0.0, val dmg: Double = 0.0, val T: Plant? = null, val lv: Double = 1.0,
    var p: Double = 0.0, val dur: Double = 0.0, val roll: Boolean = false, val done: HashSet<Double> = HashSet(), val id: Double = 0.0, val home: Boolean = false, var dead: Boolean = false
)
/** 特效；kind 為 null 是小碎片。 */
class Fx(
    val kind: String? = null, var x: Double, var y: Double, var l: Double, val m: Double, val c: Int = 0, val vx: Double = 0.0, val vy: Double = 0.0, val r: Double = 0.0, val k: String = "", val rad: Double = 0.0, val x2: Double = 0.0, val y2: Double = 0.0, val left: Boolean = false
)
class Pop(val x: Double, var y: Double, val s: String, val c: Int, var l: Double = 1.0)
class Banner(var t: Double, val s: String)
class Over(val win: Boolean, val st: Double = 0.0, var unlock: String? = null, val vs: String = "") { val rang = BooleanArray(3) }
/** 冷卻時間表，沒有紀錄就是 0。 */
class Cds { val m = HashMap<String, Double>(); operator fun get(k: String) = m[k] ?: 0.0; operator fun set(k: String, v: Double) { m[k] = v } }
class Vs(val flip: Boolean, val dur: Double, var left: Double, var prep: Double, var en: Double, val bal: Double, val map: Double, var lv: Double = 0.0, var cd: Cds = Cds(), var dash: Double = 0.0, var sent: Double = 0.0, var fed: Double = 0.0, var trick: Double = 0.0, var rush: Boolean = false)

class St(val lv: Double, var d: Diff, val diff: String, var deck: List<String>, val pool: List<String>) {
    var t = 0.0; var taken = HashSet<String>(); var rows = LEVELS[lv].rows; val last = ArrayList<Double>(); var sugar = 0.0; var drip = 0.0; var cake = d.cake; var cakeMax = d.cake; var wave = 0.0; var waves = LEVELS[lv].waves
    var zdeck: List<String> = emptyList(); var next = 20.0; var queue: MutableList<String> = ArrayList(); var qT = 0.0
    var tw: MutableList<Tw> = ArrayList(); var fo: MutableList<Fo> = ArrayList(); var sh: MutableList<Sh> = ArrayList(); var fx: MutableList<Fx> = ArrayList(); var pops: MutableList<Pop> = ArrayList()
    var pick: String? = null; var drag: Int? = null; var vs: Vs? = null; var zr = 2.0; var nid = 0.0; var sel: Tw? = null; var speed = 1.0; var paused = false; var over: Over? = null; var overT = 0.0; var tip = 10.0
    var banner: Banner? = null; var shake = 0.0; var bite = 0.0; var biteR = -1.0; var mid = 0; var told = false; var late = 0.0
}

// ---------- 介面狀態 ----------
class Hit(val x: Double, val y: Double, val w: Double, val h: Double, val now: String?, val fn: (Int) -> Unit)
class Fade(var t: Double, var fn: (() -> Unit)?)
class Toast(val k: String, var t: Double)
class Finger(val x: Double, val y: Double, var cx: Double, var cy: Double, val z: Boolean)
/** 挑選角色的畫面要用的資料。 */
class DeckOpt(
    val n: Double, val avail: List<String>, val pool: List<String>, val title: String, val back: String, val ok: String, val fn: () -> Unit, var sel: List<String> = emptyList(),
    val z: Boolean = false, val vs: Boolean = false, val def: List<String>? = null, val keep: ((List<String>) -> Unit)? = null
)
class Ui {
    var seen = ""; var seenS: St? = null
    var scr = "title"; var t = 0.0; var btns = ArrayList<Hit>(); var mx = -9.0; var my = -9.0; var fade: Fade? = null; var from = "title"; var toast: Toast? = null; var ask = false; var page = 0.0
    var dexTab = 0.0; val dexSel = a(0.0, 0.0); var dexLv = 1.0; var dexAct = 0.0; var dexFrom = "title"; var dexBack = false; var score = a(0.0, 0.0); var who = "lily"; var whoT = 0.0; var deck: DeckOpt? = null; var dk: String? = null; var dkFull = -9.0
}

// ---------- 存檔 ----------
class VsCfg(var lv: Double = 0.0, var min: Double = 3.0, var bal: Double = 1.0, var flip: Boolean = false, var amt: Double = 1.0) {
    fun json(): JSONObject = JSONObject().put("lv", lv).put("min", min).put("bal", bal).put("flip", flip).put("amt", amt)
    companion object {
        /** 格式不對就回傳 null（連線時對方的資料也用這裡檢查）。 */
        fun read(o: JSONObject?): VsCfg? {
            if (o == null) return null; val v = VsCfg(o.optDouble("lv", -1.0), o.optDouble("min", -1.0), o.optDouble("bal", 1.0), o.optBoolean("flip"), o.optDouble("amt", 1.0))
            fun int(x: Double, a: Int, b: Int) = x == Math.floor(x) && x >= a && x <= b
            return if (int(v.lv, 0, LEVELS.size - 1) && (v.min == 2.0 || v.min == 3.0 || v.min == 5.0) && int(v.bal, 0, 2) && int(v.amt, 0, 2)) v else null
        }
    }
}
/** 進度與設定。格式和 6.x 網頁版相同，所以舊進度可以直接搬過來。 */
class Save {
    var cleared = 0.0; val stars = HashMap<String, HashMap<Int, Double>>(); val dex = HashSet<String>(); val fed = HashMap<String, Double>(); var diff = "normal"
    val custom = linkedMapOf("hp" to 1.0, "sp" to 1.0, "sugar" to 1.0, "cake" to 10.0, "amt" to 8.0); var music = 2.0; var sfx = 2.0; var shake = true; var voice = true
    var deck: List<String>? = null; var zdeck: List<String>? = null; val decks = HashMap<Int, List<String>>(); val vpd = HashMap<Int, List<String>>(); val vzd = HashMap<Int, List<String>>(); var vs = VsCfg()

    fun json(): String {
        val o = JSONObject().put("cleared", cleared.toInt()).put("diff", diff).put("music", music.toInt()).put("sfx", sfx.toInt()).put("shake", shake).put("voice", voice).put("custom", JSONObject(custom as Map<*, *>)).put("vs", vs.json())
        o.put("stars", JSONObject().also { q -> stars.forEach { (d, m) -> q.put(d, JSONObject().also { r -> m.forEach { (l, n) -> r.put("$l", n.toInt()) } }) } })
        o.put("dex", JSONObject().also { q -> dex.forEach { q.put(it, 1) } }).put("fed", JSONObject(fed as Map<*, *>)); deck?.let { o.put("deck", JSONArray(it)) }; zdeck?.let { o.put("zdeck", JSONArray(it)) }
        for ((n, m) in listOf("decks" to decks, "vpd" to vpd, "vzd" to vzd)) if (m.isNotEmpty()) o.put(n, JSONObject().also { q -> m.forEach { (i, l) -> q.put("$i", JSONArray(l)) } })
        return o.toString()
    }
    companion object {
        private fun list(a: JSONArray?) = a?.let { q -> List(q.length()) { q.optString(it) } }
        fun read(s: String?): Save {
            val v = Save(); val o = try { JSONObject(s ?: return v) } catch (e: Exception) { return v }
            v.cleared = o.optDouble("cleared", 0.0).let { if (it.isNaN()) 0.0 else clamp(it, 0.0, LEVELS.len) }; o.optString("diff").let { if (it in DIFFS) v.diff = it }; v.music = clamp(o.optDouble("music", 2.0), 0.0, 2.0); v.sfx = clamp(o.optDouble("sfx", 2.0), 0.0, 2.0); v.shake = o.optBoolean("shake", true); v.voice = o.optBoolean("voice", true)
            o.optJSONObject("custom")?.let { c -> for (k in CUSTOM) { val x = c.optDouble(k.k); if (k.v.any { it == x }) v.custom[k.k] = x } }
            o.optJSONObject("stars")?.let { q -> for (d in q.keys()) { val m = HashMap<Int, Double>(); q.optJSONObject(d)?.let { r -> for (l in r.keys()) l.toIntOrNull()?.let { m[it] = clamp(r.optDouble(l, 0.0), 0.0, 3.0) } }; v.stars[d] = m } }
            o.optJSONObject("dex")?.let { q -> for (k in q.keys()) v.dex.add(k) }; o.optJSONObject("fed")?.let { q -> for (k in q.keys()) v.fed[k] = q.optDouble(k, 0.0) }
            v.deck = list(o.optJSONArray("deck")); v.zdeck = list(o.optJSONArray("zdeck"))
            for ((n, m) in listOf("decks" to v.decks, "vpd" to v.vpd, "vzd" to v.vzd)) o.optJSONObject(n)?.let { q -> for (i in q.keys()) i.toIntOrNull()?.let { j -> list(q.optJSONArray(i))?.let { l -> m[j] = l } } }
            VsCfg.read(o.optJSONObject("vs"))?.let { v.vs = it }; return v
        }
    }
}
