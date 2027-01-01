package com.jimmy.pokemongarden

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.LightingColorFilter
import android.graphics.Matrix
import android.graphics.NinePatch
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.min

/**
 * 介面材質（assets/u，由 tools/models/ui.py 算出來）：木框、釉面按鈕、羊皮紙、凹槽。
 * 每種材質有兩張九宮格：_d 乘上顏色，_o 是木框、反光和影子，直接疊上去。
 */
object Skins {
    const val Q = 4f // 材質每個遊戲單位有幾個像素
    class Skin(val d: NinePatch, val o: NinePatch, val m: Double, val c: Double)
    private val skins = HashMap<String, Skin>(); lateinit var paper: Paint; lateinit var tray: Bitmap
    private val tint = object : LinkedHashMap<Int, LightingColorFilter>(64, .75f, true) { override fun removeEldestEntry(e: MutableMap.MutableEntry<Int, LightingColorFilter>) = size > 120 }

    fun open() {
        if (skins.isNotEmpty()) return
        // 名稱：外圍留給影子的寬度、四角大小
        for ((n, m, c) in listOf(Triple("btn", 10.0, 28.0), Triple("btnp", 10.0, 28.0), Triple("card", 18.0, 47.0), Triple("slot", 7.0, 25.0), Triple("slotp", 11.0, 28.0), Triple("plaq", 5.0, 15.0), Triple("tiny", 2.0, 5.5), Triple("disc", 7.0, 26.5), Triple("well", 2.0, 12.0)))
            skins[n] = Skin(nine(Env.raw("u/${n}_d.webp"), c), nine(Env.raw("u/${n}_o.webp"), c), m, c)
        paper = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG).apply { shader = BitmapShader(Env.raw("u/paper.webp"), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT).apply { setLocalMatrix(Matrix().apply { setScale(.5f, .5f) }) } }
        tray = Env.raw("u/tray.webp")
    }
    operator fun get(n: String) = skins.getValue(n)
    fun tint(c: Int): LightingColorFilter = synchronized(tint) { tint.getOrPut(c and 0xFFFFFF) { LightingColorFilter(c and 0xFFFFFF, 0) } }
    /** 九宮格的切割資料，中間一條可以拉長。 */
    private fun nine(b: Bitmap, c: Double): NinePatch {
        b.density = Bitmap.DENSITY_NONE; val s = (c * Q).toInt(); val z = ByteBuffer.allocate(84).order(ByteOrder.nativeOrder())
        z.put(1).put(2).put(2).put(9); repeat(7) { z.putInt(0) }; z.putInt(s).putInt(b.width - s).putInt(s).putInt(b.height - s); repeat(9) { z.putInt(1) }; return NinePatch(b, z.array(), null)
    }
}

/** 用材質畫一塊面板；k 是框的粗細倍率。 */
fun Art.skin(n: String, x: Double, y: Double, w: Double, h: Double, c: Int, k0: Double = 1.0) {
    val s = Skins[n]; val k = min(k0, min(w, h) / (2 * (s.c - s.m) + .5)); val q = k / Skins.Q; val cv = ctx.canvas; val p = ctx.bp; val a = ctx.globalAlpha
    cv.save(); cv.translate((x - s.m * k).toFloat(), (y - s.m * k).toFloat()); cv.scale(q.toFloat(), q.toFloat()); val r = Rect(0, 0, ((w + 2 * s.m * k) / q + .5).toInt(), ((h + 2 * s.m * k) / q + .5).toInt())
    p.alpha = (alphaOf(c) * a + .5).toInt().coerceIn(0, 255); p.colorFilter = Skins.tint(c); s.d.draw(cv, r, p); p.colorFilter = null; p.alpha = (255 * a + .5).toInt().coerceIn(0, 255); s.o.draw(cv, r, p); cv.restore()
}
/** 木框羊皮紙面板。 */
fun Art.frame(x: Double, y: Double, w: Double, h: Double, c: Int, k: Double = 1.0) {
    skin("card", x, y, w, h, c, k); val i = (7.5 * k).toFloat(); val r = (13 * k).toFloat(); ctx.canvas.drawRoundRect(x.toFloat() + i, y.toFloat() + i, (x + w).toFloat() - i, (y + h).toFloat() - i, r, r, Skins.paper)
}
/** 木板：卡片列的底。 */
fun Art.planks(x: Double, y: Double, w: Double, h: Double) { val p = ctx.bp; p.alpha = 255; var a = x; ctx.canvas.save(); ctx.canvas.clipRect(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + h).toFloat()); while (a < x + w) { ctx.canvas.drawBitmap(Skins.tray, null, RectF(a.toFloat(), y.toFloat(), (a + 512.5).toFloat(), (y + 176).toFloat()), p); a += 512 }; ctx.canvas.restore() }
/** 書櫃的一層木板。 */
fun Art.shelf(x: Double, y: Double, w: Double, h: Double) { val p = ctx.bp; p.alpha = 255; ctx.canvas.drawBitmap(Skins.tray, Rect(0, 0, (w * 2).toInt().coerceAtMost(1024), 24), RectF(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + h).toFloat()), p) }
