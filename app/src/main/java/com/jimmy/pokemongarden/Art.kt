package com.jimmy.pokemongarden

import android.graphics.Path
import android.graphics.RectF
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** 上色選項：d 立體深度、inn 在裁切範圍內畫花紋、mat 材質（0 平滑、1 布料、2 絨毛）。 */
class VP(val d: Double = 5.0, val inn: (() -> Unit)? = null, val mat: Int = 0)
/** 植物選項：rec 攻擊動作、sad 快被啃光、low 休息中。 */
class TO(val t: Double = 0.0, val lv: Double = 0.0, val look: Double = 0.0, val rec: Double = 0.0, val sad: Boolean = false, val low: Boolean = false)
class FO(val left: Boolean = false, val slow: Boolean = false, val eat: Boolean = false)

/** 繪圖基底。每個執行緒各有一份，才能在背景先把角色圖格畫好。 */
open class Art(var ctx: Ctx) {
    var iris = rgb(0x7A4A2A)
    var blink = false
    var sadFace = false
    val ICON by lazy { Icons(this) }
    internal val inv = Path()
    internal val rf = RectF()
}

typealias PathFn = (Ctx) -> Unit

fun dk(c: Int): Int { // 外框用同色系的深色，比純黑柔和
    if (alphaOf(c) < 250) return INK
    fun ch(s: Int, k: Int) = ((c shr s and 255) * .27 + k * .62).toInt() shl s
    return rgb(ch(16, 45) or ch(8, 27) or ch(0, 61))
}
/** 保留色相的暗部，不會把綠葉染灰。 */
fun shade(c: Int): Int { val r = (c shr 16 and 255) * .66; val g = (c shr 8 and 255) * .62; val b = (c and 255) * .8 + 14; return rgb((r.toInt() shl 16) or (g.toInt() shl 8) or b.toInt().coerceAtMost(255)) }
fun lum(c: Int) = ((c shr 16 and 255) * .3 + (c shr 8 and 255) * .59 + (c and 255) * .11) / 255

fun Art.shape(fill: Int, lw: Double, fn: PathFn) { ctx.beginPath(); fn(ctx); if (lw > 0) ctx.strokePath(ctx.path, INK, lw); if (fill != 0) ctx.fillPath(ctx.path, fill) }

/** 圓形也帶一點球面光，遠看是色塊、近看有厚度。 */
fun Art.ell(x: Double, y: Double, a: Double, b: Double, c: Int, lw: Double = 0.0, rot: Double = 0.0) {
    ctx.beginPath(); ctx.ellipse(x, y, max(0.0, a), max(0.0, b), rot, 0.0, TAU); if (lw > 0) ctx.strokePath(ctx.path, INK, lw); if (c == 0) return
    val r = max(a, b); if (ctx.hq && min(a, b) >= 3.2 && alphaOf(c) == 255 && lum(c) > .22)
        ctx.fillPath(ctx.path, Grad(x - a * .35, y - b * .45, 0.0, 0.0, r * 1.6).addColorStop(0.0, mix(c, rgb(0xFFFFF0), .34)).addColorStop(.45, c).addColorStop(1.0, mix(c, shade(c), .8)))
    else ctx.fillPath(ctx.path, c)
}
fun Art.ell(x: Double, y: Double, a: Double, b: Double, c: Double, lw: Double = 0.0, rot: Double = 0.0) = ell(x, y, a, b, c.toInt(), lw, rot)
fun Art.circ(x: Double, y: Double, r: Double, c: Int, lw: Double = 0.0) = ell(x, y, r, r, c, lw)
fun Art.circ(x: Double, y: Double, r: Double, c: Double, lw: Double = 0.0) = ell(x, y, r, r, c.toInt(), lw)
/** 面板。有框線（lw）的一律用立體材質：細條、牌子、木框卡片；選取中的卡片是金框。 */
fun Art.box(x: Double, y: Double, w: Double, h: Double, r: Double, c: Int, lw: Double = 0.0) {
    if (lw > 0 && alphaOf(c) > 200 && r > 0) { skin(if (h < 14) "tiny" else if (lw >= 6 && w < 260) "slotp" else if (lw >= 5 && h > 30) "slot" else "plaq", x, y, w, h, c); return }
    ctx.beginPath(); ctx.roundRect(x, y, w, h, min(r, w / 2, h / 2)); if (lw > 0) ctx.strokePath(ctx.path, INK, lw); if (c != 0) ctx.fillPath(ctx.path, c)
}
fun Art.poly(p: List<DoubleArray>, c: Int, lw: Double = 0.0) = shape(c, lw, pPoly(p))
fun Art.line(p: List<DoubleArray>, c: Int, w: Double) {
    if (p.size == 2) {
        val (x, y) = p[0]; val (x2, y2) = p[1]; ctx.seg(x, y, x2, y2, c, w)
        if (ctx.hq && w >= 2.8 && alphaOf(c) == 255 && lum(c) > .22) { // 莖、木棍：一側亮、一側暗
            val l = max(.01, kotlin.math.hypot(x2 - x, y2 - y)); var nx = -(y2 - y) / l * w * .24; var ny = (x2 - x) / l * w * .24; if (nx + ny > 0) { nx = -nx; ny = -ny }
            ctx.seg(x - nx, y - ny, x2 - nx, y2 - ny, mix(c, rgb(0x3A1450), .3), w * .42); ctx.seg(x + nx, y + ny, x2 + nx, y2 + ny, mix(c, -1, .5), w * .24)
        }
        return
    }
    ctx.beginPath(); p.forEachIndexed { i, q -> if (i > 0) ctx.lineTo(q[0], q[1]) else ctx.moveTo(q[0], q[1]) }; ctx.strokePath(ctx.path, c, w)
}
fun Art.arc(x: Double, y: Double, r: Double, a: Double, b: Double, c: Int, w: Double) { if (r <= 0) return; ctx.beginPath(); ctx.arc(x, y, r, a, b); ctx.strokePath(ctx.path, c, w) }
fun Art.text(s: String, x: Double, y: Double, size: Double, c: Int, al: String = "left", out: Int = 0) = ctx.text(s, x, y, size, c, al, out)
fun Art.textW(s: String, size: Double) = ctx.textW(s, size)
fun Art.lines(s: String, w: Double, size: Double): List<String> {
    val out = ArrayList<String>(); var l = ""; for (ch in s) { if (ctx.textW(l + ch, size) > w && ch !in "，。！？、") { out.add(l); l = "" + ch } else l += ch }; out.add(l); return out
}
fun Art.wrap(s: String, x: Double, y: Double, w: Double, size: Double, lh: Double, c: Int, al: String = "left") = lines(s, w, size).forEachIndexed { i, q -> text(q, x, y + i * lh, size, c, al) }
inline fun Art.at(x: Double, y: Double, s: Double, fn: () -> Unit) { ctx.save(); ctx.translate(x, y); ctx.scale(s, s); fn(); ctx.restore() }
fun starPts(x: Double, y: Double, r: Double) = List(10) { i -> val a = -PI / 2 + i * PI / 5; val q = if (i % 2 > 0) r * .52 else r; a(x + cos(a) * q, y + sin(a) * q) }
fun Art.star(x: Double, y: Double, r: Double, c: Int, lw: Double = 0.0) {
    if (c == BUTTER && lw > 0 && r >= 6) { at(x, y, 1.0) { icon("i_star", r / 14.5) }; return }
    shape(c, lw, pPoly(starPts(x, y, r))); if (r >= 4 && alphaOf(c) == 255) { ctx.beginPath(); pPoly(starPts(x - r * .08, y - r * .1, r * .62))(ctx); ctx.fillPath(ctx.path, rgba(0xFFFFFF, .38)) }
}

fun pCirc(x: Double, y: Double, r: Double): PathFn = { k -> k.ellipse(x, y, r, r, 0.0, 0.0, TAU) }
fun pEll(x: Double, y: Double, a: Double, b: Double, r: Double = 0.0): PathFn = { k -> k.ellipse(x, y, a, b, r, 0.0, TAU) }
fun pPoly(p: List<DoubleArray>): PathFn = { k -> p.forEachIndexed { i, q -> if (i > 0) k.lineTo(q[0], q[1]) else k.moveTo(q[0], q[1]) }; k.closePath() }
fun pBox(x: Double, y: Double, w: Double, h: Double, r: Double): PathFn = { k -> k.roundRect(x, y, w, h, min(r, w / 2, h / 2)) }

/**
 * 立體上色：外框、依形狀大小調整的球面漸層、花紋、柔邊暗部、左上亮邊、右下反光與高光。
 * 畫圖格時（hq）陰影是真的柔邊；直接上螢幕時用簡化版。
 */
fun Art.vol(c: Int, lw: Double, fn: PathFn) = vol(c, lw, fn, VP())
fun Art.vol(c: Double, lw: Double, fn: PathFn, o: VP) = vol(c.toInt(), lw, fn, o)
fun Art.vol(c: Int, lw: Double, fn: PathFn, o: VP) {
    ctx.beginPath(); fn(ctx); val p = Path(ctx.path); if (lw > 0) ctx.strokePath(p, dk(c), lw)
    val b = RectF(); p.computeBounds(b, true); val w = b.width().toDouble(); val h = b.height().toDouble(); val r = max(w, h); val m = min(w, h); val l = lum(c)
    val lit = mix(c, rgb(0xFFFFEC), if (l > .9) .7 else .4); val dim = if (l > .85) mix(c, rgb(0x8A7FC8), .34) else shade(c)
    ctx.fillPath(p, Grad(b.left + w * .3, b.top + h * .2, 0.0, 0.0, r * .98).addColorStop(0.0, lit).addColorStop(.42, c).addColorStop(1.0, dim))
    ctx.save(); ctx.canvas.clipPath(p); val d = min(o.d, m * .34)
    o.inn?.invoke()
    fun cut(dx: Double, dy: Double, col: Int, blur: Double) {
        inv.rewind(); inv.fillType = Path.FillType.EVEN_ODD; inv.addRect(b.left - 30, b.top - 30, b.right + 30, b.bottom + 30, Path.Direction.CW); inv.addPath(p); ctx.save(); ctx.translate(dx, dy); ctx.fillPath(inv, col, blur); ctx.restore()
    }
    if (ctx.hq) {
        if (o.mat > 0 && m > 9) fabric(b, o.mat)
        cut(-d * .75, -d * .85, rgba(0x3C0F5A, .25), d * .85); cut(-d * .2, -d * .22, rgba(0x3C0F5A, .16), d * .3)
        cut(d * .36, d * .44, rgba(0xFFFFFF, if (l > .8) .9 else .62), d * .32); cut(-.55, -.6, rgba(0xFFC4E0, .34), .5)
        if (m > 12) { ctx.beginPath(); ctx.ellipse(b.left + w * .3, b.top + h * .2, w * .15, h * .075, -.45, 0.0, TAU); ctx.fillPath(ctx.path, rgba(0xFFFFFF, .5), m * .05) }
    } else { cut(-d * .7, -d * .7, rgba(0x46145A, .17), 0.0); cut(d * .42, d * .42, rgba(0xFFFFFF, .5), 0.0) }
    ctx.restore()
}
/** 布料的織紋、絨毛的短毛。 */
private fun Art.fabric(b: RectF, mat: Int) {
    val x0 = b.left.toDouble(); val y0 = b.top.toDouble(); val w = b.width().toDouble(); val h = b.height().toDouble()
    if (mat == 1) { var i = 0.0; while (i < w + h) { ctx.seg(x0 + i, y0, x0 + i - h, y0 + h, rgba(0xFFFFFF, .13), .45); ctx.seg(x0 + i - h, y0, x0 + i, y0 + h, rgba(0x3C0F5A, .09), .45); i += 1.9 } }
    else { val n = (w * h / 9).toInt().coerceAtMost(260); for (i in 0 until n) { val x = x0 + (i * 37 % 101) / 101.0 * w; val y = y0 + (i * 53 % 97) / 97.0 * h; ctx.seg(x, y, x + 1.0, y + 2.3, if (i % 2 > 0) rgba(0xFFFFFF, .34) else rgba(0x3C1050, .13), .55) } }
}
fun Art.shine(x: Double, y: Double, a: Double, b: Double, r: Double = 0.0) { ctx.beginPath(); ctx.ellipse(x, y, a, b, r, 0.0, TAU); ctx.fillPath(ctx.path, rgba(0xFFFFFF, .85), .35) }

// ---------- 共用零件 ----------


/** 葉子：主脈、側脈、鋸齒光澤與偶爾的小露珠。 */
fun Art.leaf(x: Double, y: Double, len: Double, w: Double, rot: Double, c: Int, vein: Double = 1.0) {
    ctx.save(); ctx.translate(x, y); ctx.rotate(rot)
    vol(c, if (len < 13) 2.6 else 3.6, { k -> k.moveTo(0.0, 0.0); k.quadraticCurveTo(len * .35, -w, len, 0.0); k.quadraticCurveTo(len * .35, w, 0.0, 0.0) }, VP(d = 3.0, inn = {
        if (len > 10) {
            val v = mix(c, rgb(0x0F3A2A), .42); val lt = mix(c, rgb(0xFBFFD0), .5); ctx.beginPath(); ctx.moveTo(0.0, 0.0); ctx.quadraticCurveTo(len * .35, w, len, 0.0); ctx.fillPath(ctx.path, rgba(0x0F3A2A, .13))
            val n = (len / 4.2).toInt().coerceIn(2, 7); for (i in 1..n) { val a = len * i / (n + 1.4); for (q in intArrayOf(-1, 1)) { ctx.beginPath(); ctx.moveTo(a, 0.0); ctx.quadraticCurveTo(a + len * .05, q * w * .2, a + len * .15, q * w * .48); ctx.strokePath(ctx.path, mix(c, v, .62), .75) } }
            if (vein != 0.0) { ctx.seg(len * .05, .3, len * .86, .3, v, 1.5); ctx.seg(len * .08, -.5, len * .78, -.5, lt, .7) }
        }
    })); ctx.restore()
}
/** 向外淡出的光暈。 */
fun Art.glow(x: Double, y: Double, r: Double, c: Int) { ctx.beginPath(); ctx.arc(x, y, r, 0.0, TAU); ctx.fillPath(ctx.path, Grad(x, y, 0.0, 0.0, r).addColorStop(0.0, c).addColorStop(.45, rgba(c, (c ushr 24) / 255.0 * .55)).addColorStop(1.0, c and 0xFFFFFF)) }
