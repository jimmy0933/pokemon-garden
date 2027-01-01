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
/** 夢遊殭屍的穿著。 */
class SO(
    val pj: Int = 0, val pat: String = "dot", val pc: Int = 0, val cap: Int = 0, val skin: Int = rgb(0xB7B2EC), val hair: String? = null, val hc: Int = rgb(0x5B4A86),
    val eyes: String = "half", val iris: Int = rgb(0xFFB52E), val dry: Boolean = false, val shoe: Boolean = false, val noFeet: Boolean = false, val noHair: Boolean = false,
    val arm1: Boolean = false, val arm2: Boolean = false, val belly: Boolean = false, val bare: Boolean = false, val top: ((Double) -> Unit)? = null
)

/** 繪圖基底。每個執行緒各有一份，才能在背景先把角色圖格畫好。 */
open class Art(var ctx: Ctx) {
    var iris = rgb(0x7A4A2A)
    var blink = false
    var sadFace = false
    var eating = false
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
fun Art.box(x: Double, y: Double, w: Double, h: Double, r: Double, c: Int, lw: Double = 0.0) {
    ctx.beginPath(); ctx.roundRect(x, y, w, h, min(r, w / 2, h / 2)); if (lw > 0) ctx.strokePath(ctx.path, INK, lw); if (c == 0) return
    if (h >= 24 && w >= 24 && alphaOf(c) == 255 && lum(c) > .25) {
        ctx.fillPath(ctx.path, Grad(0.0, y, 0.0, y + h).addColorStop(0.0, mix(c, rgb(0xFFFFFF), .2)).addColorStop(.35, c).addColorStop(1.0, mix(c, rgb(0x7A3A8A), .1)))
        if (r >= 8) { ctx.beginPath(); ctx.roundRect(x + 2, y + 2, w - 4, h - 4, min(r, w / 2, h / 2) - 1.6); ctx.strokePath(ctx.path, rgba(0xFFFFFF, .42), 1.4) }
    } else ctx.fillPath(ctx.path, c)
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
fun Art.flower(x: Double, y: Double, s: Double, c: Int) = at(x, y, s) {
    for (i in 0..4) { val a = i * TAU / 5 - 1.57; circ(cos(a) * 5, sin(a) * 5, 4.0, dk(c)) }
    for (i in 0..4) { val a = i * TAU / 5 - 1.57; ctx.save(); ctx.rotate(a); ell(5.0, 0.0, 3.3, 2.9, c); ctx.seg(2.6, 0.0, 6.4, 0.0, rgba(0xB0407A, .3), .7); ctx.seg(3.2, .9, 5.8, 1.5, rgba(0xB0407A, .18), .5); ctx.restore() }
    circ(0.0, 0.0, 2.9, rgb(0xC9821F)); circ(0.0, 0.0, 2.4, BUTTER); for (i in 0..4) { val a = i * 1.26 + .4; circ(cos(a) * 1.3, sin(a) * 1.3, .42, rgb(0xFFF3B8)) }
}
fun Art.kiss(x: Double, y: Double, r: Double) { ctx.beginPath(); ctx.ellipse(x, y, r * 1.5, r, 0.0, 0.0, TAU); ctx.fillPath(ctx.path, rgba(0xFF5A82, .42), r * .5) } // 腮紅

/** 植物的臉：虹膜有漸層和放射紋、睫毛、眉毛、眨眼。mood＝攻擊中，"zz"＝睡著。 */
fun Art.face(x: Double, y: Double, s: Double, mood: Any? = null) = at(x, y, s) {
    val zz = mood == "zz"; val mad = mood == true
    for (a in doubleArrayOf(-12.5, 12.5)) { kiss(a, 5.4, 2.6); ctx.seg(a - 1.5, 4.6, a - 2.1, 6.2, rgba(0xE0406A, .5), .7); ctx.seg(a + .7, 4.6, a + .1, 6.2, rgba(0xE0406A, .5), .7) }
    if (zz) for (a in doubleArrayOf(-7.0, 7.0)) { arc(a, -.5, 3.4, .2, PI - .2, INK, 2.1); for (i in -1..1) ctx.seg(a + i * 2.1, 2.7 - abs(i) * .5, a + i * 2.8, 4.3 - abs(i) * .5, INK, .9) }
    else if (blink && !mad) for (a in doubleArrayOf(-7.0, 7.0)) arc(a, 1.6, 3.6, PI + .3, TAU - .3, INK, 2.2)
    else for (a in doubleArrayOf(-7.0, 7.0)) eye(a, 0.0, 4.5, 5.4, .5, .4)
    if (mad) {
        for (a in doubleArrayOf(-7.0, 7.0)) line(listOf(a(a - 3.4, if (a > 0) -6.4 else -8.6), a(a + 3.2, if (a > 0) -8.6 else -6.4)), INK, 2.1)
        ell(0.0, 6.6, 4.0, 4.4, INK); ell(0.0, 6.8, 3.1, 3.5, rgb(0xA8344F)); ell(0.0, 8.7, 2.3, 1.5, rgb(0xFF97A8)); ctx.fillStyle = -1; ctx.fillRect(-1.9, 3.4, 3.8, 1.3)
    } else if (sadFace) { for (a in doubleArrayOf(-7.0, 7.0)) line(listOf(a(a - 3, if (a > 0) -8.8 else -6.4), a(a + 3, if (a > 0) -6.4 else -8.8)), INK, 1.9); arc(0.0, 8.4, 3.0, PI + .3, TAU - .3, INK, 1.9); dewdrop(12.0, -2.0) }
    else { arc(0.0, 3.6, 3.1, .2, PI - .2, INK, 2.0); if (!zz) ctx.seg(-1.2, 7.9, 1.2, 7.9, rgba(0xFF6A8A, .55), .9); if (!zz) for (a in doubleArrayOf(-7.0, 7.0)) arc(a, -4.4, 4.2, PI + .75, TAU - .75, rgba(0x2D1B3D, .5), 1.1) }
}
private fun Art.eye(x: Double, y: Double, w: Double, h: Double, px: Double, py: Double) {
    ell(x, y, w, h, INK); val ix = x + px * .5; val iy = y + py * .6; val iw = w - .75; val ih = h - .8
    ctx.beginPath(); ctx.ellipse(ix, iy, iw, ih, 0.0, 0.0, TAU)
    ctx.fillPath(ctx.path, Grad(0.0, iy - ih, 0.0, iy + ih).addColorStop(0.0, mix(iris, INK, .55)).addColorStop(.5, iris).addColorStop(1.0, mix(iris, rgb(0xFFF6D8), .62)))
    if (ctx.hq) for (i in 0 until 14) { val a = i * TAU / 14; ctx.seg(ix + cos(a) * iw * .5, iy + sin(a) * ih * .5, ix + cos(a) * iw * .86, iy + sin(a) * ih * .86, if (i % 2 > 0) rgba(0xFFFFFF, .24) else rgba(0x1A0A2A, .2), .45) }
    ell(x + px * 1.5, y + .1, w * .44, h * .47, rgb(0x1A0E26)); arc(ix, iy, iw * .72, .5, PI - .5, rgba(0xFFFFFF, .5), .8)
    circ(x - 1.1, y - 2.0, w * .37, -1); circ(x + 1.9, y + 2.1, w * .19, -1); circ(x + 1.5, y - 2.5, w * .11, rgba(0xFFFFFF, .85))
    val q = if (x < 0) -1 else 1; for (i in 0..1) ctx.seg(x + q * (w - .5 - i * .9), y - h * (.45 + i * .27), x + q * (w + 1.5 - i * .9), y - h * (.68 + i * .3), INK, 1.15)
}
fun Art.dewdrop(x: Double, y: Double) { shape(rgb(0xA9DCFF), 1.5) { k -> k.moveTo(x, y - 4); k.quadraticCurveTo(x + 3.5, y + 2, x, y + 3); k.quadraticCurveTo(x - 3.5, y + 2, x, y - 4) }; circ(x - .5, y + .9, .7, -1) }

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
fun Art.curve(p: DoubleArray, c: Int, w: Double) {
    fun go(col: Int, lw: Double, o: Double) { ctx.beginPath(); ctx.moveTo(p[0] + o, p[1]); ctx.bezierCurveTo(p[2] + o, p[3], p[4] + o, p[5], p[6] + o, p[7]); ctx.strokePath(ctx.path, col, lw) }
    go(dk(c), w + 3.6, 0.0); go(c, w, 0.0); go(mix(c, rgb(0x103A2A), .35), w * .34, w * .24); go(mix(c, -1, .5), w * .26, -w * .22)
}
fun Art.pot(c: Int, w: Double, y: Double) {
    vol(c, 4.0, pPoly(listOf(a(-w * .82, y + 5), a(w * .82, y + 5), a(w * .62, 27.0), a(-w * .62, 27.0))), VP(d = 4.0, inn = {
        val q = mix(c, -1, .55); ctx.seg(-w, y + 12, w, y + 12, mix(c, INK, .25), 1.0); for (i in -3..3) { circ(i * w * .24, y + 16.2, 1.3, q); ctx.seg(i * w * .24 + 1.8, y + 14.6, i * w * .24 + 1.8, y + 18, rgba(0xFFFFFF, .3), .6) }
    })); vol(c, 4.0, pBox(-w, y, w * 2, 8.0, 3.0), VP(d = 3.0, inn = { ctx.seg(-w, y + 5.8, w, y + 5.8, mix(c, INK, .2), .8) }))
    ell(0.0, y + .4, w * .78, 1.6, rgb(0x5B3A2E)) // 盆土
}
fun Art.bell(x: Double, y: Double, s: Double, c: Int, r: Double = 0.0) {
    ctx.save(); ctx.translate(x, y); ctx.rotate(r); ctx.scale(s, s)
    vol(c, 4.0 / max(.6, s), { k -> k.moveTo(-6.0, -18.0); k.bezierCurveTo(-17.0, -16.0, -13.0, 2.0, -21.0, 10.0); k.quadraticCurveTo(-18.0, 17.0, -11.0, 12.0); k.quadraticCurveTo(-5.5, 20.0, 0.0, 13.0); k.quadraticCurveTo(5.5, 20.0, 11.0, 12.0); k.quadraticCurveTo(18.0, 17.0, 21.0, 10.0); k.bezierCurveTo(13.0, 2.0, 17.0, -16.0, 6.0, -18.0); k.closePath() }, VP(d = 5.0, inn = {
        for (a in doubleArrayOf(-11.0, 0.0, 11.0)) { ctx.beginPath(); ctx.moveTo(a * .35, -18.0); ctx.quadraticCurveTo(a * .9, -4.0, a, 13.0); ctx.strokePath(ctx.path, rgba(0x8FB89A, .38), 1.0) }
        ctx.beginPath(); ctx.moveTo(-22.0, 9.0); ctx.quadraticCurveTo(0.0, 18.0, 22.0, 9.0); ctx.strokePath(ctx.path, rgba(0xB7DD9A, .5), 1.4)
    })); ctx.restore()
}
fun Art.dew(x: Double, y: Double, s: Double) = at(x, y, s) {
    vol(rgb(0x8FD6FA), 3.2, { k -> k.moveTo(0.0, -12.0); k.bezierCurveTo(3.0, -5.0, 9.0, -1.0, 9.0, 4.0); k.arc(0.0, 4.0, 9.0, 0.0, PI); k.bezierCurveTo(-9.0, -1.0, -3.0, -5.0, 0.0, -12.0) }, VP(d = 3.0, inn = { ctx.beginPath(); ctx.ellipse(1.5, 9.0, 6.5, 3.6, 0.0, 0.0, TAU); ctx.fillPath(ctx.path, rgba(0xE9FBFF, .7), 1.2) }))
    shine(-3.2, 2.6, 1.8, 3.3, .3); circ(-.6, -5.0, .9, -1)
}
fun Art.fruit(x: Double, y: Double, s: Double) = at(x, y, s) {
    vol(rgb(0xFF7F5E), 3.2, { k -> k.moveTo(0.0, -5.0); k.bezierCurveTo(9.0, -11.0, 13.0, 6.0, 0.0, 9.0); k.bezierCurveTo(-13.0, 6.0, -9.0, -11.0, 0.0, -5.0) }, VP(d = 3.0, inn = { for (p in listOf(a(3.0, 1.0), a(5.5, -2.5), a(1.0, 5.0), a(-4.0, 4.0), a(6.0, 3.0), a(-1.0, -1.0))) circ(p[0], p[1], .5, rgba(0xFFF0B0, .85)) }))
    shine(-3.6, -2.0, 1.4, 2.3, .5); line(listOf(a(0.0, -5.0), a(1.0, -10.0)), rgb(0x5B3A2E), 2.2); leaf(1.0, -8.0, 9.0, 4.0, -.4, LEAF, 0.0)
}
fun Art.lemon(x: Double, y: Double, s: Double, r: Double = 0.0) {
    ctx.save(); ctx.translate(x, y); ctx.rotate(r); ctx.scale(s, s)
    vol(rgb(0xFFDD3C), 3.6, { k -> k.moveTo(-12.0, 0.0); k.quadraticCurveTo(-7.0, -9.0, 0.0, -8.0); k.quadraticCurveTo(7.0, -9.0, 12.0, 0.0); k.quadraticCurveTo(7.0, 9.0, 0.0, 8.0); k.quadraticCurveTo(-7.0, 9.0, -12.0, 0.0) }, VP(d = 3.0, inn = { for (i in 0 until 16) circ(-9.0 + i * 7 % 19, -6.0 + i * 5 % 13, .5, if (i % 2 > 0) rgba(0xC98A10, .5) else rgba(0xFFFFE0, .8)) })); shine(-3.0, -3.2, 2.8, 1.2, -.3); ctx.restore()
}
fun Art.hand(x: Double, y: Double, r: Double, sk: Int) { // 張開的小手
    ctx.save(); ctx.translate(x, y); ctx.rotate(r)
    for (q in listOf(a(-3.4, -.35), a(0.0, 0.0), a(3.4, .35))) { vol(sk, 2.8, pEll(6.0, q[0], 4.7, 2.3, q[1]), VP(d = 1.4)); ell(9.3, q[0] * 1.35, 1.25, 1.0, mix(sk, -1, .72)) }
    vol(sk, 3.0, pCirc(0.0, 0.0, 5.0), VP(d = 2.0)); arc(.6, .4, 2.4, -.9, .9, rgba(0x3C1E64, .3), .9); ctx.restore()
}
fun Art.nightcap(c: Int, st: Double, x: Double = 0.0, y: Double = 0.0, s: Double = 1.0) = at(x, y, s) {
    vol(c, 3.8, { k -> k.moveTo(-17.0, -20.0); k.bezierCurveTo(-16.0, -44.0, -22.0, -46.0, -30.0, -33 + st * 2); k.bezierCurveTo(-32.0, -58.0, 10.0, -56.0, 17.0, -20.0); k.closePath() }, VP(d = 5.0, mat = 1, inn = {
        for (i in 0..3) { ctx.beginPath(); ctx.moveTo(-14.0 + i * 9, -20.0); ctx.quadraticCurveTo(-14.0 + i * 7, -40.0, -20.0 + i * 2, -50.0); ctx.strokePath(ctx.path, rgba(0x200A40, .2), 1.3) }
        for (p in listOf(a(-8.0, -34.0), a(6.0, -38.0), a(9.0, -27.0), a(-20.0, -42.0))) star(p[0], p[1], 3.0, rgb(0xFFF3C0), 0.0)
    }))
    vol(-1, 3.6, pBox(-20.0, -24.5, 40.0, 9.5, 4.7), VP(d = 3.0, mat = 2)); vol(-1, 3.2, pCirc(-30.0, -31 + st * 2, 5.8), VP(d = 2.5, mat = 2))
}
/** 向外淡出的光暈。 */
fun Art.glow(x: Double, y: Double, r: Double, c: Int) { ctx.beginPath(); ctx.arc(x, y, r, 0.0, TAU); ctx.fillPath(ctx.path, Grad(x, y, 0.0, 0.0, r).addColorStop(0.0, c).addColorStop(.45, rgba(c, (c ushr 24) / 255.0 * .55)).addColorStop(1.0, c and 0xFFFFFF)) }
