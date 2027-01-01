package com.jimmy.pokemongarden

import android.graphics.Bitmap
import android.graphics.Canvas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class) @Config(sdk = [34])
class ArtTest {
    private fun open() = Chars.open(org.robolectric.RuntimeEnvironment.getApplication().assets)
    /** 每個角色、等級、動作需要的圖一張都不能少。 */
    @Test fun complete() {
        open(); val need = ArrayList<String>()
        for (k in TOWERS.keys) for (l in 1..3) { for (f in 0 until TF) need.add("$k${l}i$f"); for (e in listOf("m0", "s0", "l0", "h0", "h1")) need.add("$k$l$e") }
        for (k in FOES.keys + "umbrella0") { for (f in 0 until FN) need.add("f${k}w$f"); for (f in 0 until EN) need.add("f${k}e$f"); need.add("f${k}h0") }
        for (n in 0..10) need.add("tree${n}x0"); need.add("portalx0")
        assertEquals(emptyList<String>(), need.filter { !Chars.has(it) }); for (n in need) { val s = Chars.load(n, 1.0); assertTrue(n, s.bmp.width > 10 && s.w > 15 && s.y + s.h > 20 && s.y > -86) }
    }
    /** 每個主題的地面、花台、道具，還有圖示和投射物都要在。 */
    @Test fun scenes() {
        open(); val am = org.robolectric.RuntimeEnvironment.getApplication().assets; val files = am.list("e")!!.toSet()
        assertEquals(emptyList<String>(), (LEVELS.map { it.th }.distinct().flatMap { t -> listOf("bg_$t", "st0_$t", "st1_$t", "st2_$t") } + "night" + "day").filter { "$it.webp" !in files })
        val need = TH.values.map { "p_${it.prop}" } + "p_rock" + "p_cloud" + listOf("dew", "fruit", "gear", "pause", "back", "lock", "star").map { "i_$it" } + FLAVORS.keys.map { "i_fl$it" } + listOf("pomeg", "lavender", "clover", "euca", "bamboo", "lily", "mint", "foxtail", "pomelo", "bouquet").map { "s_$it" }
        assertEquals(emptyList<String>(), need.filter { !Chars.has(it) }); for (n in need) { val s = Chars.load(n, 1.0); assertTrue(n, s.bmp.width > 5 && s.w > 5) }
    }
    /** 把全部角色畫成總表。 */
    @Test fun sheet() {
        open(); val cw = 260; val ch = 290
        for (n in listOf("plants1", "plants2", "plants3", "poses", "foes", "eat")) {
            val p = n[0] == 'p'; val L = (if (p) TOWERS.keys else FOES.keys).toList(); val b = Bitmap.createBitmap(cw * 6, ch * 3, Bitmap.Config.ARGB_8888); val c = Canvas(b); c.drawColor(rgb(if (p) 0x8BB077 else 0x5B5088)); val art = Art(Ctx(c, true))
            L.forEachIndexed { i, k -> val x = (i % 6 + .5) * cw; val y = (i / 6) * ch + 190.0; if (!p) art.drawFoe(k, x, y, 2.2, .4, FO(eat = n == "eat", left = i % 2 == 0)) else if (n == "poses") art.drawTower(k, x, y, 2.2, TO(t = .3, look = 2.0, rec = if (i % 3 == 0) .1 else 0.0, sad = i % 3 == 1, low = i % 3 == 2)) else art.drawTower(k, x, y, 2.2, TO(t = .3, look = n.last().digitToInt().toDouble())) }
            out(b, "sheet_$n")
        }
    }
    companion object { fun out(b: Bitmap, n: String) { val d = java.io.File(System.getProperty("pg.out") ?: "build/shots"); d.mkdirs(); java.io.FileOutputStream(java.io.File(d, "$n.png")).use { b.compress(Bitmap.CompressFormat.PNG, 100, it) } } }
}
