package com.jimmy.pokemongarden

import android.graphics.Bitmap
import android.graphics.Canvas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

open class FakeHost : Host {
    var saved: String? = null; val said = ArrayList<Pair<String, String>>(); val sent = ArrayList<String>()
    override fun netHost() {} ; override fun netFind() {} ; override fun netJoin(ip: String) {} ; override fun netSend(s: String) { sent.add(s) } ; override fun netClose() {} ; override fun netIp() = "192.168.1.23"
    override fun say(id: String, text: String, pitch: Double, rate: Double) { said.add(id to text) } ; override fun hushVoice() {} ; override fun store(json: String) { saved = json }
}
/** 像真的手機一樣操作：點、拖、跑時間、截圖。 */
class Rig(val w: Int = 1600, val h: Int = 720, saved: String? = null, val host: FakeHost = FakeHost()) {
    init { Chars.open(org.robolectric.RuntimeEnvironment.getApplication().assets) }
    val g = Game(host, saved, 400L shl 20, true).also { it.resize(w, h) }; val bmp: Bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); val c = Canvas(bmp)
    fun frame() { c.save(); g.draw(c); c.restore() }
    fun run(s: Double, dt: Double = 1 / 30.0, draw: Boolean = false) { var t = 0.0; while (t < s) { g.update(dt); if (draw) frame(); t += dt }; frame() }
    fun px(x: Double) = x * g.K + g.ox; fun py(y: Double) = y * g.K + g.oy
    fun tap(x: Double, y: Double, id: Int = 1) { g.down(id, px(x), py(y)); g.up(id, px(x), py(y)) }
    fun shot(n: String) { frame(); ArtTest.out(bmp, n) }
    fun full() { g.SAVE.cleared = 20.0 }
}
@RunWith(RobolectricTestRunner::class) @Config(sdk = [34])
class ShotTest {
    @Test fun menus() { val r = Rig(); r.full(); r.g.SAVE.stars["normal"] = hashMapOf(0 to 3.0, 1 to 2.0); r.run(1.0); r.shot("title"); r.g.G.scr = "map"; r.shot("map"); r.g.G.scr = "set"; r.shot("set"); r.g.G.scr = "dex"; r.shot("dex0"); r.g.G.dexTab = 1.0; r.g.G.dexSel[1] = 16.0; r.shot("dex1"); r.g.G.dexTab = 2.0; r.shot("dex2") }
    @Test fun cast() { val r = Rig(); r.full(); r.g.G.scr = "intro"; r.g.G.who = "lily"; r.run(1.0); r.shot("intro0"); r.g.introGo("boss", true); r.run(1.0); r.shot("intro1"); r.g.enterLevel(12.0); r.shot("deck"); r.g.vsOpenDeck(true); r.shot("deckz"); r.g.G.scr = "vsmode"; r.shot("vsmode"); r.g.G.scr = "net"; r.shot("net"); r.g.G.scr = "vs"; r.shot("vs") }
    @Test fun play() {
        val r = Rig(); r.full(); val g = r.g; g.startLevel(3.0); g.S.sugar = 9999.0; listOf("lily", "lotus", "mint", "taro", "hydra", "puff", "foxtail").forEachIndexed { i, k -> g.place(k, (i % 4).toDouble(), (i % 5).toDouble()) }; g.S.tw[0].lv = 3.0; g.callWave(); r.run(16.0); g.S.tip = 0.0; r.shot("play"); g.S.sel = g.S.tw[2]; r.shot("play_sel"); g.S.sel = null; g.S.paused = true; r.shot("pause")
        g.S.paused = false; g.end(true); r.run(2.0); r.shot("win"); g.startLevel(12.0); g.SAVE.diff = "insane"; g.startLevel(12.0); r.shot("play2"); g.end(false); r.run(1.0); r.shot("lose")
    }
    /** 每個角色都要說出自己是哪一型，語音唸的和畫面上的一樣。 */
    @Test fun types() {
        val r = Rig(1280, 800); r.full(); r.g.G.scr = "intro"
        for (k in T_ORDER + F_ORDER) { r.g.introGo(k, true); assertTrue(k, r.host.said.last().second.contains(ROLES.getValue(ROLE.getValue(k)).n + "型")); assertTrue(k, r.g.lines(INTRO.getValue(k).line, 420.0, 12.0).size <= 7) }
        assertEquals(36, r.host.said.size); r.g.introGo("duke", false); r.run(1.0); r.shot("type_duke"); val q = Rig(); q.full(); q.g.G.scr = "intro"; q.g.introGo("lotus", false); q.run(1.0); q.shot("type_lotus")
    }
    @Test fun versus() { val r = Rig(); r.full(); val g = r.g; g.startVersus(); g.S.sugar = 9999.0; for (i in 0..4) { g.place("lily", 1.0, i.toDouble()); g.place("taro", 4.0, i.toDouble()); g.place("hydra", 2.0, i.toDouble()) }; r.run(13.0); g.S.vs!!.en = 300.0; listOf("cap", "slipper", "blanket", "cloud").forEachIndexed { i, k -> g.vsSend(k, i.toDouble()) }; g.vsSend("boss", 4.0); r.run(9.0); r.shot("versus"); g.S.cake = 0.0; r.run(1.5); r.shot("vsresult") }
}
/** 和手機上一樣由背景執行緒畫圖格：確認補得上、記憶體有上限，並量每格時間。 */
@RunWith(RobolectricTestRunner::class) @Config(sdk = [34])
class AsyncTest {
    @Test fun async() {
        Chars.open(org.robolectric.RuntimeEnvironment.getApplication().assets); val g = Game(FakeHost(), null, 96L shl 20, false); g.resize(2400, 1080); g.SAVE.cleared = 20.0; g.SAVE.diff = "insane"; val b = Bitmap.createBitmap(2400, 1080, Bitmap.Config.ARGB_8888); val c = Canvas(b); val loop = org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
        var worst = 0.0; fun run(s: Double): Double { var n = 0; var sum = 0.0; val e = System.nanoTime() + (s * 1e9).toLong(); while (System.nanoTime() < e) { loop.idle(); val t = System.nanoTime(); g.update(1 / 60.0); g.draw(c); val d = (System.nanoTime() - t) / 1e6; sum += d; n++; worst = maxOf(worst, d) }; return sum / n }
        run(1.0); worst = 0.0; g.G.scr = "intro"; println("PG 介紹頁第一次開 ${run(.1)} ms，最慢 $worst"); run(3.0); ArtTest.out(b, "async_intro"); worst = 0.0; g.startVersus(); g.startLevel(13.0); run(2.0); worst = 0.0
        g.S.sugar = 99999.0; var i = 0; for (r in 0..4) for (x in 0..4) { g.place(g.S.deck[i++ % g.S.deck.size], x.toDouble(), r.toDouble()) }; F_ORDER.take(12).forEachIndexed { q, k -> g.spawn(k, (q % 5).toDouble(), 0.0) }
        val first = run(3.0); val w1 = worst; worst = 0.0; val next = run(6.0); ArtTest.out(b, "async_play"); println("PG 滿場 2400x1080（CPU 繪圖）前三秒 $first ms 最慢 $w1；之後 $next ms 最慢 $worst；圖格 ${g.sprites.size} 張 ${g.sprites.used shr 20} MB 排隊 ${g.sprites.pending}")
        val p = android.graphics.Picture(); val one = ArrayList<Double>(); for (q in 0 until 200) { loop.idle(); g.update(1 / 60.0); val t = System.nanoTime(); g.draw(p.beginRecording(2400, 1080)); p.endRecording(); one.add((System.nanoTime() - t) / 1e6) }; one.sort(); println("PG 只記錄繪圖指令（手機畫面執行緒的工作）中位數 ${one[100]} ms，95% ${one[190]} ms")
        assertTrue(g.sprites.used <= 100L shl 20); assertTrue(g.sprites.size > 60)
    }
}
