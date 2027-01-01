package com.jimmy.pokemongarden

import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import kotlin.math.abs

/** 漸層：先收集色標，用到時才建立 Shader。 */
class Grad(private val x0: Double, private val y0: Double, private val x1: Double, private val y1: Double, private val r: Double = 0.0) {
    private val pos = ArrayList<Float>()
    private val col = ArrayList<Int>()
    private var made: Shader? = null
    fun addColorStop(p: Double, c: Int): Grad { pos.add(p.toFloat()); col.add(c); return this }
    fun shader(): Shader = made ?: (if (r > 0) RadialGradient(x0.toFloat(), y0.toFloat(), r.toFloat(), col.toIntArray(), pos.toFloatArray(), Shader.TileMode.CLAMP)
    else LinearGradient(x0.toFloat(), y0.toFloat(), x1.toFloat(), y1.toFloat(), col.toIntArray(), pos.toFloatArray(), Shader.TileMode.CLAMP)).also { made = it }
}

/**
 * 畫筆：包住 Android 原生 Canvas。
 * hq＝畫到記憶體圖片（角色圖格、背景），可以用柔邊等較花時間的效果；直接上螢幕時為 false，走 GPU。
 */
class Ctx(var canvas: Canvas, val hq: Boolean) {
    val path = Path()
    var fillStyle: Any = INK
    var strokeStyle: Int = INK
    var lineWidth = 1.0
    var globalAlpha = 1.0
    private val fp = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG)
    private val sp = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
    private val tp = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply { typeface = FACE; strokeJoin = Paint.Join.ROUND }
    val bp = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG)
    private val rf = RectF()
    private var al = DoubleArray(32)
    private var n = 0

    fun save() { canvas.save(); if (n == al.size) al = al.copyOf(n * 2); al[n++] = globalAlpha }
    fun restore() { canvas.restore(); globalAlpha = al[--n] }
    fun translate(x: Double, y: Double) = canvas.translate(x.toFloat(), y.toFloat())
    fun scale(x: Double, y: Double) = canvas.scale(x.toFloat(), y.toFloat())
    fun rotate(r: Double) = canvas.rotate(Math.toDegrees(r).toFloat())
    /** 底部不動、上面左右搖。 */
    fun sway(k: Double, sy: Double = 1.0) { canvas.skew(k.toFloat(), 0f); canvas.scale(1f, sy.toFloat()) }
    fun reset() { n = 0; globalAlpha = 1.0 }

    fun createLinearGradient(x0: Double, y0: Double, x1: Double, y1: Double) = Grad(x0, y0, x1, y1)
    /** 只支援同心（或近似）的放射漸層，r0 以內維持第一個顏色。 */
    fun createRadialGradient(x0: Double, y0: Double, r0: Double, x1: Double, y1: Double, r: Double) = Grad(x1, y1, 0.0, 0.0, r)

    fun beginPath() { path.rewind(); path.fillType = Path.FillType.WINDING }
    fun closePath() = path.close()
    fun moveTo(x: Double, y: Double) = path.moveTo(x.toFloat(), y.toFloat())
    fun lineTo(x: Double, y: Double) = if (path.isEmpty) path.moveTo(x.toFloat(), y.toFloat()) else path.lineTo(x.toFloat(), y.toFloat())
    fun quadraticCurveTo(a: Double, b: Double, x: Double, y: Double) = path.quadTo(a.toFloat(), b.toFloat(), x.toFloat(), y.toFloat())
    fun bezierCurveTo(a: Double, b: Double, c: Double, d: Double, x: Double, y: Double) = path.cubicTo(a.toFloat(), b.toFloat(), c.toFloat(), d.toFloat(), x.toFloat(), y.toFloat())
    fun rect(x: Double, y: Double, w: Double, h: Double) = path.addRect(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + h).toFloat(), Path.Direction.CW)
    fun roundRect(x: Double, y: Double, w: Double, h: Double, r: Double) { rf.set(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + h).toFloat()); path.addRoundRect(rf, r.toFloat(), r.toFloat(), Path.Direction.CW) }
    fun arc(x: Double, y: Double, r: Double, a: Double, b: Double) = ellipse(x, y, r, r, 0.0, a, b)
    fun ellipse(x: Double, y: Double, rx: Double, ry: Double, rot: Double, a: Double, b: Double) {
        rf.set((x - rx).toFloat(), (y - ry).toFloat(), (x + rx).toFloat(), (y + ry).toFloat())
        val full = abs(b - a) >= TAU - 1e-6
        if (rot != 0.0) {
            val q = Path(); if (full) q.addOval(rf, Path.Direction.CW) else q.arcTo(rf, deg(a), deg(b - a))
            val m = android.graphics.Matrix(); m.setRotate(deg(rot), x.toFloat(), y.toFloat()); q.transform(m); path.addPath(q); return
        }
        if (full) path.addOval(rf, Path.Direction.CW) else { var s = b - a; if (s < 0) s += TAU; path.arcTo(rf, deg(a), deg(s), path.isEmpty) }
    }
    private fun deg(r: Double) = Math.toDegrees(r).toFloat()

    private fun Paint.tint(c: Int) { color = c; alpha = ((c ushr 24) * globalAlpha + .5).toInt().coerceIn(0, 255) }
    fun fill() = fillPath(path, fillStyle)
    fun fill(rule: String) { if (rule == "evenodd") path.fillType = Path.FillType.EVEN_ODD; fill() }
    fun fillPath(p: Path, st: Any, blur: Double = 0.0) {
        if (st is Grad) { fp.shader = st.shader(); fp.alpha = (255 * globalAlpha + .5).toInt().coerceIn(0, 255) } else { fp.shader = null; fp.tint(st as Int) }
        if (blur > 0 && hq) fp.maskFilter = BlurMaskFilter(blur.toFloat(), BlurMaskFilter.Blur.NORMAL)
        canvas.drawPath(p, fp); fp.maskFilter = null
    }
    fun stroke() = strokePath(path, strokeStyle, lineWidth)
    fun strokePath(p: Path, c: Int, w: Double) { sp.tint(c); sp.strokeWidth = w.toFloat(); canvas.drawPath(p, sp) }
    fun clip() { canvas.clipPath(path) }
    fun fillRect(x: Double, y: Double, w: Double, h: Double) {
        val st = fillStyle; if (st is Grad) { fp.shader = st.shader(); fp.alpha = (255 * globalAlpha + .5).toInt().coerceIn(0, 255) } else { fp.shader = null; fp.tint(st as Int) }
        canvas.drawRect(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + h).toFloat(), fp)
    }
    fun seg(x: Double, y: Double, x2: Double, y2: Double, c: Int, w: Double) { sp.tint(c); sp.strokeWidth = w.toFloat(); canvas.drawLine(x.toFloat(), y.toFloat(), x2.toFloat(), y2.toFloat(), sp) }

    fun text(s: String, x: Double, y: Double, size: Double, c: Int, al: String, out: Int) {
        tp.textSize = size.toFloat(); tp.textAlign = when (al) { "center" -> Paint.Align.CENTER; "right" -> Paint.Align.RIGHT; else -> Paint.Align.LEFT }
        val by = (y + size * .355).toFloat()
        if (out != 0) { tp.style = Paint.Style.STROKE; tp.strokeWidth = maxOf(4.0, size / 5).toFloat(); tp.tint(out); canvas.drawText(s, x.toFloat(), by, tp); tp.style = Paint.Style.FILL }
        tp.tint(c); canvas.drawText(s, x.toFloat(), by, tp)
    }
    fun gradText(s: String, x: Double, y: Double, size: Double, g: Grad) {
        tp.textSize = size.toFloat(); tp.textAlign = Paint.Align.CENTER; tp.color = -1; tp.shader = g.shader(); canvas.drawText(s, x.toFloat(), (y + size * .355).toFloat(), tp); tp.shader = null
    }
    fun textW(s: String, size: Double): Double { tp.textSize = size.toFloat(); return tp.measureText(s).toDouble() }

    companion object {
        val FACE: Typeface = if (Build.VERSION.SDK_INT >= 28) Typeface.create(Typeface.DEFAULT, 800, false) else Typeface.DEFAULT_BOLD
    }
}
