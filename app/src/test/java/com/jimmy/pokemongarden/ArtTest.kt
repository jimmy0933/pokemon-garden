package com.jimmy.pokemongarden

import android.graphics.Bitmap
import android.graphics.Canvas
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class) @Config(sdk = [34])
class ArtTest {
    /** 把全部角色畫成一張總表。 */
    @Test fun sheet() {
        val T = IRIS.keys.toList(); val F = listOf("cap", "slipper", "blanket", "pillow", "tramp", "twins", "mini", "bubble", "umbrella", "clock", "cloud", "snore", "milk", "ghost", "music", "bed", "boss", "duke"); val q = 2.6; val cw = 320; val ch = 330
        for ((n, L) in listOf("plants" to T, "foes" to F)) {
            val b = Bitmap.createBitmap(cw * 6, ch * 3, Bitmap.Config.ARGB_8888); val c = Canvas(b); c.drawColor(rgb(if (n == "plants") 0x8BB077 else 0x5B5088)); val art = Art(Ctx(c, true)); val t0 = System.nanoTime()
            L.forEachIndexed { i, k -> val s = Sprites.make(art, if (n == "plants") TB else FB, q, { if (n == "plants") rawTower(k, TO(t = .3, look = 1.0 + i % 3)) else rawFoe(k, .4, false) }); c.drawBitmap(s.bmp, (i % 6 * cw + (cw - s.bmp.width) / 2).toFloat(), (i / 6 * ch + (ch - s.bmp.height) / 2).toFloat(), null) }
            println("$n ${(System.nanoTime() - t0) / 1e6 / L.size} ms/張"); out(b, "sheet_$n")
        }
    }
    companion object { fun out(b: Bitmap, n: String) { val d = java.io.File(System.getProperty("pg.out") ?: "build/shots"); d.mkdirs(); java.io.FileOutputStream(java.io.File(d, "$n.png")).use { b.compress(Bitmap.CompressFormat.PNG, 100, it) } } }
}
