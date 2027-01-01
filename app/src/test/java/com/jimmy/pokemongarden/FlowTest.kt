package com.jimmy.pokemongarden

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.random.Random

/** 照著真人的手勢走一遍主要流程。 */
@RunWith(RobolectricTestRunner::class) @Config(sdk = [34])
class FlowTest {
    private fun bx(g: Game, c: Double) = g.BX + cellX(c) * g.BS
    private fun by(g: Game, r: Double) = g.BY + cellY(r) * g.BS

    @Test fun titleToPlayByTouch() {
        val r = Rig(); val g = r.g; r.run(.5)
        r.tap(g.CX, 275.0); r.run(1.0); assertEquals("map", g.G.scr)
        r.tap(g.CX - 380, 180.0); r.run(1.0); assertEquals("play", g.G.scr); assertEquals(0.0, g.S.lv, 0.0)
        // 點卡片再點空地
        r.frame(); val b = g.G.btns.first { it.now == "d" }; r.tap(b.x + b.w / 2, b.y + b.h / 2); assertEquals("lily", g.S.pick)
        r.tap(bx(g, 2.0), by(g, 2.0)); assertEquals(1, g.S.tw.size)
        // 拖過去
        r.run(.2); g.S.sugar = 500.0; r.run(9.0); g.down(3, r.px(b.x + 20), r.py(b.y + 20)); g.move(3, r.px(bx(g, 3.0)), r.py(by(g, 1.0) - 100)); r.frame(); g.move(3, r.px(bx(g, 3.0)), r.py(by(g, 1.0)))
        g.up(3, r.px(bx(g, 3.0)), r.py(by(g, 1.0))); assertEquals("拖曳種下 ${g.S.pick}", 2, g.S.tw.size)
        // 點種好的植物 → 升級
        r.run(.1); val w = g.S.tw[0]; r.tap(bx(g, w.c), by(g, w.r)); assertSame(w, g.S.sel); g.doUp(w); assertEquals(2.0, w.lv, 0.0)
        // 返回鍵暫停、再按繼續；切到背景會暫停
        g.back(); assertTrue(g.S.paused); g.back(); assertFalse(g.S.paused); g.hide(); assertTrue(g.S.paused)
    }
    @Test fun twoFingersVersus() {
        val r = Rig(); val g = r.g; g.startVersus(); r.run(13.0); g.S.sugar = 500.0; g.S.vs!!.en = 200.0; r.frame()
        val d = g.G.btns.first { it.now == "d" }; val z = g.G.btns.first { it.now == "z" }
        g.down(1, r.px(d.x + 20), r.py(d.y + 20)); g.down(2, r.px(z.x + 20), r.py(z.y + 20)); g.move(1, r.px(bx(g, 2.0)), r.py(by(g, 2.0))); g.up(2, r.px(z.x + 20), r.py(z.y + 20)); g.up(1, r.px(bx(g, 2.0)), r.py(by(g, 2.0)))
        assertEquals("左手種植物", 1, g.S.tw.size); assertEquals("右手派殭屍", 1, g.S.fo.size)
    }
    @Test fun cardsFitEveryScreen() {
        for ((w, h) in listOf(1280 to 720, 1600 to 720, 2400 to 1080, 1024 to 768, 2176 to 1812, 2640 to 1080)) for (amt in 0..2) {
            val r = Rig(w, h); val g = r.g; g.SAVE.vs.amt = amt.toDouble(); g.startVersus(); r.frame(); val n = listOf(4, 8, 12)[amt]
            assertEquals(n, g.S.deck.size); assertEquals(n, g.S.zdeck.size); val c = g.G.btns.filter { it.now != null }; assertTrue(c.size >= n * 2)
            for (a in c) { assertTrue("$w x $h 卡片出界", a.x >= -6 && a.y >= -6 && a.x + a.w <= g.W + 6 && a.y + a.h <= 606); for (b in c) assertFalse("$w x $h 重疊", a !== b && a.x + 4 < b.x + b.w - 4 && b.x + 4 < a.x + a.w - 4 && a.y + 4 < b.y + b.h - 4 && b.y + 4 < a.y + a.h - 4) }
            g.S0 = null; g.SAVE.cleared = 20.0
            for (d in listOf("easy" to 4, "normal" to 8, "hard" to 12, "insane" to 16)) { g.SAVE.diff = d.first; g.startLevel(19.0); r.frame(); assertEquals(d.second, g.S.deck.size); val t = g.G.btns.filter { it.now == "d" }; assertEquals(d.second, t.size); for (a in t) assertTrue("$w x $h 單人卡片出界", a.x >= 0 && a.x + a.w <= g.W && a.y + a.h <= 606) }
        }
    }
    @Test fun oldSaveMovesOver() {
        val old = """{"cleared":12,"stars":{"normal":{"0":3,"4":2},"easy":{"0":1}},"dex":{"cap":1},"fed":{"cap":31},"diff":"hard","custom":{"hp":1.35,"sp":1,"sugar":1,"cake":10},"music":0,"sfx":1,"shake":false,"voice":false,"deck":["lily","bamboo","taro"],"zdeck":["ghost","cap"],"decks":{"12":["lily","taro"]},"vpd":{"1":["lily"]},"vs":{"lv":3,"min":5,"bal":2,"flip":true}}"""
        val h = FakeHost(); val g = Rig(saved = old, host = h).g; val v = g.SAVE
        assertEquals(12.0, v.cleared, 0.0); assertEquals("hard", v.diff); assertEquals(0.0, v.music, 0.0); assertFalse(v.shake); assertEquals(3.0, v.stars["normal"]!![0]!!, 0.0); assertEquals(listOf("lily", "bamboo", "taro"), v.deck); assertEquals(3.0, v.vs.lv, 0.0); assertEquals(1.0, v.vs.amt, 0.0)
        g.save(); val a = JSONObject(h.saved!!); val b = JSONObject(Save.read(h.saved).json()); assertEquals(a.toString(), b.toString()); assertEquals("""["lily","taro"]""", a.getJSONObject("decks").getJSONArray("12").toString())
        for (bad in listOf("", "null", "{", "[]", """{"cleared":"x","stars":5,"vs":{"lv":99},"diff":"zzz","deck":[1,2],"custom":3}""")) { val q = Rig(saved = bad).g; q.SAVE.cleared = 20.0; q.startLevel(5.0); q.startVersus() }
        assertEquals(old, OldSave.unquote(JSONObject.quote(old))); assertNull(OldSave.unquote("null")); assertNull(OldSave.unquote(null))
    }
    /** 亂按亂滑，任何畫面都不能當掉。 */
    private fun monkey(seed: Int) {
        val R = Random(seed); val r = Rig(listOf(800, 1000, 1066)[seed % 3], listOf(450, 450, 600)[seed % 3]); val g = r.g; r.full(); val seen = HashSet<String>(); val pages = listOf("title", "map", "set", "dex", "intro", "vsmode", "vs", "net"); val end = System.nanoTime() + 22_000_000_000L; var i = 0
        while (System.nanoTime() < end) {
            if (i % 60 == 0) when (R.nextInt(5)) { 0 -> g.enterLevel(R.nextInt(20).toDouble()); 1 -> g.startVersus(); 2 -> { g.startLevel(R.nextInt(20).toDouble()); g.S.sugar = 9999.0; g.callWave() }; else -> { g.G.scr = pages.random(R) } }
            if (g.G.scr == "play" && R.nextInt(30) == 0) g.S0?.let { it.sugar = 9999.0; it.vs?.en = 300.0; if (R.nextInt(6) == 0) it.cake = 0.0 }
            val n = R.nextInt(1, 4); val b = g.G.btns.randomOrNull(R); val x = if (b != null && R.nextInt(3) > 0) b.x + b.w * R.nextDouble() else R.nextDouble() * g.W; val y = if (b != null && R.nextInt(3) > 0) b.y + b.h * R.nextDouble() else R.nextDouble() * 600
            g.down(n, r.px(x), r.py(y)); if (R.nextInt(3) == 0) g.move(n, r.px(R.nextDouble() * g.W), r.py(R.nextDouble() * 600)); if (R.nextInt(9) == 0) g.cancel(n) else g.up(n, r.px(x), r.py(y)); if (R.nextInt(40) == 0) g.back(); if (R.nextInt(80) == 0) g.hide()
            for (q in 0..3) g.update(.05); r.frame(); seen.add(g.G.scr); i++
        }
        println("PG 亂按 $seed：$i 次，畫面 $seen"); assertTrue(i > 60 && seen.size >= 5)
    }
    @Test fun monkey1() = monkey(1)
    @Test fun monkey2() = monkey(2)
}

/** 兩個遊戲用真正的網路連線對打。 */
@RunWith(RobolectricTestRunner::class) @Config(sdk = [34])
class LanTest {
    private class Net1(w: Int, h: Int) : FakeHost() { val q = ConcurrentLinkedQueue<Pair<String, String>>(); val link = NetLink { t, d -> q.add(t to (d ?: "")) }; var bytes = 0L; val r = Rig(w, h, host = this); val g get() = r.g
        override fun netHost() = link.host(); override fun netFind() = link.find(); override fun netJoin(ip: String) = link.join(ip); override fun netSend(s: String) { bytes += s.length; link.send(s) }; override fun netClose() = link.close(); override fun netIp() = NetLink.myIp() ?: "127.0.0.1"
        fun tick(dt: Double) { while (true) { val m = q.poll() ?: break; g.onNet(m.first, m.second) }; g.update(dt) } }
    @Test fun lan() {
        val A = Net1(1000, 450); val B = Net1(900, 500); var last = System.nanoTime(); fun tick() { Thread.sleep(12); val n = System.nanoTime(); val d = minOf(.05, (n - last) / 1e9); last = n; A.tick(d); B.tick(d) }
        fun until(what: String, s: Double = 6.0, f: () -> Boolean) { val e = System.nanoTime() + (s * 1e9).toLong(); while (!f()) { assertTrue("等不到：$what", System.nanoTime() < e); tick() }; println("PG ok $what") }; fun wait(s: Double) { val e = System.nanoTime() + (s * 1e9).toLong(); while (System.nanoTime() < e) tick() }
        val a = A.g; val b = B.g
        try {
            a.G.scr = "net"; b.G.scr = "net"; a.netHost(); b.netFind(); until("廣播找到房間") { b.NET.rooms.isNotEmpty() }; b.netJoin(b.NET.rooms.keys.first()); until("進入大廳") { a.G.scr == "vs" && b.G.scr == "vs" && a.NET.on && b.NET.on }
            a.SAVE.vs.amt = 2.0; a.SAVE.vs.lv = 6.0; until("設定同步") { b.NET.cfg?.amt == 2.0 && b.NET.cfg?.lv == 6.0 }; a.netStart(); until("同時開局") { a.S0?.vs != null && b.S0?.vs != null }; assertEquals("d", a.netRole()); assertEquals("z", b.netRole()); assertEquals(12, b.S.zdeck.size)
            a.S.vs!!.prep = .1; a.S.sugar = 3000.0; wait(.4); assertTrue(a.doPlace("hydra", 2.0, 3.0)); until("加入者看到植物") { b.S.tw.size == 1 }; b.S.zr = 4.0; until("加入者可以派") { b.vsCan("cap") }; b.doSend("cap"); until("殭屍走選的那排") { a.S.fo.any { it.r == 4.0 } && b.S.fo.isNotEmpty() }
            val sent = a.S.vs!!.sent; b.host.netSend("""{"t":"place","k":"hydra","c":5,"r":3}"""); b.host.netSend("""{"t":"send","k":"constructor","r":1}"""); b.host.netSend("""{"t":"sell","id":1}"""); b.host.netSend("壞掉{"); wait(.4); assertEquals(1, a.S.tw.size); assertEquals(sent, a.S.vs!!.sent, 0.0); println("PG ok 作弊與壞封包被擋")
            var max = 0.0; var min = 9.0; var p = b.S.fo.first().d; val by0 = A.bytes; wait(.3); p = b.S.fo.first().d; for (i in 0 until 120) { tick(); val d = b.S.fo.firstOrNull()?.d ?: break; max = maxOf(max, d - p); min = minOf(min, d - p); p = d }; println("PG 加入者每格位移 $min..$max，房主送出 ${(A.bytes - by0) / 1024 / 1.9} KB/s"); assertTrue(min > -.01 && max < 3)
            b.doPause(true); until("加入者暫停兩邊停") { a.S.paused }; a.doPause(false); until("房主繼續") { !b.S.paused }; B.r.shot("lanB"); A.r.shot("lanA")
            a.S.cake = 0.0; until("同一結果") { b.S.over?.vs == "z" && a.S.over?.vs == "z" }; wait(1.0); b.netAgain(true); until("交換角色重開") { a.S0?.over == null && b.S0?.over == null && a.netRole() == "z" && b.netRole() == "d" }
            until("加入者能種") { b.S.vs != null && b.S.sugar >= 50 }; b.doPlace("lily", 2.0, 3.0); until("房主收到種植") { a.S.tw.size == 1 }; a.S.sugar = 900.0; until("露珠同步") { b.S.sugar > 300 }; b.doUp(b.S.tw[0]); until("升級") { b.S.tw[0].lv == 2.0 }
            until("轉場結束") { b.G.fade == null }; b.netLeave(); until("離開後房主等待") { a.G.scr == "net" && a.NET.st == "host" && !a.NET.on }; b.netFind(); b.netJoin(a.NET.ip); until("重新加入") { a.NET.on && b.NET.on && b.G.scr == "vs" }; a.netStart(); wait(1.0); A.link.close(); until("斷線回報") { !b.NET.on && b.G.scr == "net" }
        } finally { A.link.close(); B.link.close() }
    }
}

/** 每個難度、每一關用機器人打一遍，確認過得了也不會太簡單。 */
abstract class Balance(val diff: String) {
    private fun bot(g: Game): () -> Unit { var i = 0; val deck = g.S.deck; val atk = deck.filter { TOWERS.getValue(it).let { T -> T.dmg > 0 && !T.trap && !T.area } }
        return fn@{ val S = g.S; if (++i % 10 > 0) return@fn
            fun n(k: String) = S.tw.count { it.k == k }
            fun dps(w: Tw) = if (w.T.dmg > 0) w.T.dmg * LV_DMG[w.lv - 1] / w.T.rate else 0.0
            class Q(val r: Double, val th: Double, val pw: Double)
            val rows = S.rows.map { r -> Q(r, S.fo.filter { it.r == r && !it.gone }.sumOf { (it.hp + it.sh) * (1.6 - it.x / 800) }, S.tw.filter { it.r == r }.sumOf { dps(it) }) }.sortedByDescending { (it.th + 60) / (it.pw + 4) }
            fun cell(r: Double, vararg c: Double) = c.firstOrNull { g.canPlace(it, r) }
            val danger = rows[0].th > rows[0].pw * 14
            if ("lotus" in deck && n("lotus") < 6 && (!danger || n("lotus") < 2)) { if (S.sugar >= 50) for (r in S.rows.shuffled()) cell(r, 0.0, 1.0)?.let { g.place("lotus", it, r); return@fn } else if (n("lotus") < 3) return@fn }
            if ("taro" in deck && S.sugar >= 60) for (q in rows) { val near = S.fo.filter { it.r == q.r && it.x < 560 }; if (near.isNotEmpty() && S.tw.none { it.r == q.r && it.k == "taro" }) { val mx = near.minOf { it.x }; listOf(6.0, 5.0, 4.0, 3.0).firstOrNull { g.canPlace(it, q.r) && cellX(it) < mx - 40 }?.let { g.place("taro", it, q.r); return@fn } } }
            val q = if (Math.random() < .8) rows[0] else rows.random(); val love = S.fo.filter { it.r == q.r }.map { FOES.getValue(it.k).love }; val c = cell(q.r, 2.0, 3.0, 1.0, 4.0, 5.0); val up = S.tw.filter { it.r == q.r && upCost(it) > 0 && it.k != "taro" }.minByOrNull { upCost(it) }
            if (q.pw > 40 && up != null && (c == null || c > 3 || i % 20 == 0)) { if (S.sugar >= upCost(up)) g.upgrade(up); return@fn }
            val k = atk.maxByOrNull { k -> val T = TOWERS.getValue(k); (if (T.fl in love) .5 else 0.0) + (if (q.pw < 10 && T.cost < 100) 1.5 else 0.0) + Math.random() * 1.5 - S.tw.count { it.r == q.r && it.k == k } * .7 }
            if (c != null && k != null) { if (S.sugar >= TOWERS.getValue(k).cost) g.place(k, c, q.r) } else if (up != null && S.sugar >= upCost(up)) g.upgrade(up) } }
    @Test fun levels() { val g = Rig(400, 180).g; g.SAVE.cleared = 20.0; g.SAVE.diff = diff; val out = StringBuilder(); var win = 0
        for (lv in 0 until 20) { out.append(" ${lv + 1}:"); for (q in 0..1) { g.startLevel(lv.toDouble()); val b = bot(g); var t = 0; while (g.S.over == null && t++ < 30000) { g.step(.05); b() }; val o = g.S.over; assertNotNull("第 ${lv + 1} 關沒結束 波 ${g.S.wave}/${g.S.waves} 等待 ${g.S.queue.size} 果子 ${g.S.cake} 露珠 ${g.S.sugar} " + g.S.fo.map { "${it.k} r${it.r} x${it.x.toInt()} hp${it.hp.toInt()}/${it.max.toInt()} d${it.d.toInt()} gone${it.gone}" } + g.S.tw.map { "${it.k}${it.lv.toInt()}@${it.c.toInt()},${it.r.toInt()}hp${it.hp.toInt()}" }, o); if (o!!.win) win++; out.append(if (o.win) "${o.st.toInt()}" else "x") } }
        println("PG 平衡 $diff 勝 $win/40$out"); if (diff == "easy") assertTrue(win >= 38); if (diff == "normal") assertTrue(win >= 26) }
}
@RunWith(RobolectricTestRunner::class) @Config(sdk = [34]) class EasyBalance : Balance("easy")
@RunWith(RobolectricTestRunner::class) @Config(sdk = [34]) class NormalBalance : Balance("normal")
@RunWith(RobolectricTestRunner::class) @Config(sdk = [34]) class HardBalance : Balance("hard")
@RunWith(RobolectricTestRunner::class) @Config(sdk = [34]) class InsaneBalance : Balance("insane")
