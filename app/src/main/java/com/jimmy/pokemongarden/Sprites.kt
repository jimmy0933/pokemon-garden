package com.jimmy.pokemongarden

import android.graphics.Bitmap
import android.graphics.Canvas

import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter

import android.os.Handler
import android.os.Looper
import java.util.concurrent.PriorityBlockingQueue
import java.util.concurrent.ThreadFactory
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** 一張畫好的圖：x,y,w,h 是遊戲座標裡的位置。 */
class Sprite(val bmp: Bitmap, val x: Float, val y: Float, val w: Float, val h: Float) { val bytes = bmp.byteCount }

/**
 * 圖格快取。角色細節很多，每個動作只畫一次、之後直接貼。
 * 缺的圖格交給背景執行緒畫，這一格先用同一個角色的其他動作頂著，畫面不會停頓。
 */
class Sprites(private val maxBytes: Long, private val sync: Boolean) {
    private val map = object : LinkedHashMap<String, Sprite>(256, .75f, true) {}
    private var bytes = 0L
    private val last = HashMap<String, String>()
    private val busy = HashSet<String>()
    @Volatile private var gen = 0
    private val main by lazy { Handler(Looper.getMainLooper()) }
    private val pool by lazy { val n = max(1, min(3, Runtime.getRuntime().availableProcessors() - 2)); ThreadPoolExecutor(n, n, 0L, TimeUnit.MILLISECONDS, PriorityBlockingQueue<Runnable>(), ThreadFactory { r -> Thread({ android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND); r.run() }, "art") }) }
    private val local = object : ThreadLocal<Art>() { override fun initialValue() = Art(Ctx(Canvas(), true)) }
    val size get() = map.size; val used get() = bytes
    val pending get() = busy.size

    fun clear() { map.clear(); last.clear(); busy.clear(); bytes = 0; gen++ }

    /** 還沒有任何一張可用時回傳 null，那一格先不畫這個角色。now = 小圖示，直接畫好。 */
    fun get(anim: String, frame: Int, b: DoubleArray, q: Double, now: Boolean = false, fn: Art.() -> Unit) = get(anim, frame, now) { make(local.get()!!, b, q, fn) }
    fun get(anim: String, frame: Int, now: Boolean = false, mk: () -> Sprite): Sprite? {
        val key = "$anim#$frame"; map[key]?.let { last[anim] = key; return it }
        if (sync || now) return mk().also { put(anim, key, it) }
        val sub = last[anim]?.let { map[it] } ?: last[base(anim)]?.let { map[it] }
        warm(anim, frame, if (sub == null) 0 else 1, mk); return sub
    }
    /** 急的先畫；排太久的動作多半已經過去了，丟掉，需要時會再排。 */
    private inner class Job(val pri: Int, val key: String, val run: () -> Unit) : Runnable, Comparable<Job> {
        val at = System.nanoTime(); val g = gen
        override fun compareTo(other: Job) = if (pri != other.pri) pri - other.pri else at.compareTo(other.at)
        override fun run() { if (g != gen) return; if (pri > 0 && System.nanoTime() - at > 1_200_000_000L) main.post { if (g == gen) busy.remove(key) } else run.invoke() }
    }
    private fun warm(anim: String, frame: Int, pri: Int, mk: () -> Sprite) {
        val key = "$anim#$frame"; if (map.containsKey(key) || !busy.add(key)) return; val g = gen
        pool.execute(Job(pri, key) { val s = mk(); main.post { if (g == gen) { busy.remove(key); if (!map.containsKey(key)) put(anim, key, s) } } })
    }
    private fun base(anim: String) = "~" + anim.substringBefore('@')
    private fun put(anim: String, key: String, s: Sprite) {
        map[key] = s; last[anim] = key; last[base(anim)] = key; bytes += s.bytes
        val it = map.entries.iterator(); while (bytes > maxBytes && map.size > 8 && it.hasNext()) { val e = it.next(); if (e.key == key) break; bytes -= e.value.bytes; it.remove() }
    }

    companion object {
        fun make(art: Art, b: DoubleArray, q: Double, fn: Art.() -> Unit, light: Boolean = true): Sprite {
            val w = ceil(b[2] * q).toInt(); val h = ceil(b[3] * q).toInt(); val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); val c = Canvas(bmp)
            c.scale(q.toFloat(), q.toFloat()); c.translate(-b[0].toFloat(), -b[1].toFloat()); val old = art.ctx; art.ctx = Ctx(c, true); art.fn(); art.ctx = old
            if (light) relight(bmp, q)
            return crop(bmp, b, q)
        }
        /** 裁掉四周的空白，省下一半左右的記憶體。 */
        private fun crop(bmp: Bitmap, b: DoubleArray, q: Double): Sprite {
            val w = bmp.width; val h = bmp.height; val px = IntArray(w * h); bmp.getPixels(px, 0, w, 0, 0, w, h); var x0 = w; var y0 = h; var x1 = -1; var y1 = -1
            for (y in 0 until h) for (x in 0 until w) if (px[y * w + x] ushr 24 != 0) { if (x < x0) x0 = x; if (x > x1) x1 = x; if (y < y0) y0 = y; if (y > y1) y1 = y }
            if (x1 < 0) { x0 = 0; y0 = 0; x1 = 0; y1 = 0 }; x0 = max(0, x0 - 1); y0 = max(0, y0 - 1); x1 = min(w - 1, x1 + 1); y1 = min(h - 1, y1 + 1)
            val c = Bitmap.createBitmap(bmp, x0, y0, x1 - x0 + 1, y1 - y0 + 1); if (c !== bmp) bmp.recycle(); c.setHasMipMap(true); c.prepareToDraw()
            return Sprite(c, (b[0] + x0 / q).toFloat(), (b[1] + y0 / q).toFloat(), (c.width / q).toFloat(), (c.height / q).toFloat())
        }

        /**
         * 整個角色再打一次光：把輪廓當成高度，算出每個像素的朝向，
         * 左上受月光、右下轉暗並帶一點暖色反光，最後加很淡的顆粒。
         */
        private fun relight(bmp: Bitmap, q: Double) {
            val w = bmp.width; val h = bmp.height; val px = IntArray(w * h); bmp.getPixels(px, 0, w, 0, 0, w, h)
            val a = FloatArray(w * h) { (px[it] ushr 24) / 255f }; val r = max(2, (5.5 * q).toInt()); val hgt = blur(blur(a, w, h, r), w, h, r); val k = (r * 1.5f)
            for (y in 1 until h - 1) for (x in 1 until w - 1) {
                val i = y * w + x; val p = px[i]; val al = p ushr 24; if (al < 200) continue
                val nx = (hgt[i - 1] - hgt[i + 1]) * k; val ny = (hgt[i - w] - hgt[i + w]) * k // 朝外的方向
                val lit = -nx * .55f - ny * .83f; val grain = ((x * 73 xor y * 151) * 2654435 ushr 24) / 255f - .5f
                var cr = p shr 16 and 255; var cg = p shr 8 and 255; var cb = p and 255; val f = min(1f, al / 255f)
                if (lit > 0) { val e = min(.3f, lit * .28f) * f * min(1f, (cr + cg + cb) / 330f); cr += ((255 - cr) * e).toInt(); cg += ((250 - cg) * e).toInt(); cb += ((232 - cb) * e * .9f).toInt() }
                else { val e = min(.34f, -lit * .28f) * f; cr -= (cr * e).toInt(); cg -= (cg * e * 1.05f).toInt(); cb -= (cb * e * .68f).toInt() }
                val g = (grain * 7).toInt(); px[i] = (al shl 24) or ((cr + g).coerceIn(0, 255) shl 16) or ((cg + g).coerceIn(0, 255) shl 8) or (cb + g).coerceIn(0, 255)
            }
            bmp.setPixels(px, 0, w, 0, 0, w, h)
        }
        private fun blur(s: FloatArray, w: Int, h: Int, r: Int): FloatArray {
            val t = FloatArray(s.size); val o = FloatArray(s.size); val d = 1f / (2 * r + 1)
            for (y in 0 until h) { var sum = 0f; val b = y * w; for (x in -r..r) if (x in 0 until w) sum += s[b + x]; for (x in 0 until w) { t[b + x] = sum * d; if (x - r >= 0) sum -= s[b + x - r]; if (x + r + 1 < w) sum += s[b + x + r + 1] } }
            for (x in 0 until w) { var sum = 0f; for (y in -r..r) if (y in 0 until h) sum += t[y * w + x]; for (y in 0 until h) { o[y * w + x] = sum * d; if (y - r >= 0) sum -= t[(y - r) * w + x]; if (y + r + 1 < h) sum += t[(y + r + 1) * w + x] } }
            return o
        }
    }
}

const val TF = 8 // 植物一圈幾格
const val FN = 24 // 殭屍走一圈幾格
const val EN = 6 // 啃一圈幾格
// 動畫一圈的長度
const val T_LOOP = TAU / 2.6
const val F_LOOP = TAU / 3.5

/** 依畫面上的大小挑解析度，放大的角色也一樣清楚。 */
fun sizeOf(s: Double) = when { s <= .8 -> .9; s <= 1.15 -> 1.2; s <= 1.5 -> 1.6; s <= 2.1 -> 2.1; else -> 3.5 }

/** 畫面用的畫家：角色與圖示都走圖格快取。 */
open class Painter(ctx: Ctx, val sprites: Sprites) : Art(ctx) { var K = 1.0 }

private fun Art.paste(s: Sprite?, flash: Paint? = null) { if (s == null) return; val r = this.rf; r.set(s.x, s.y, s.x + s.w, s.y + s.h); val p = flash ?: ctx.bp; p.alpha = (255 * ctx.globalAlpha + .5).toInt().coerceIn(0, 255); ctx.canvas.drawBitmap(s.bmp, null, r, p) }

/** 不會動的小圖：畫一次之後直接貼。畫圖格時則直接畫進去。 */
fun Art.still(key: String, b: DoubleArray, fn: Art.() -> Unit) { val p = this as? Painter; if (p == null) fn() else paste(p.sprites.get("i$key", 0, b, p.K * 1.5, true, fn)) }

/** 角色圖：畫面上走快取，畫進別的圖裡時直接讀。 */
private fun Art.pic(anim: String, n: String, f: Int, z: Double): Sprite? { val p = this as? Painter ?: return Chars.still(n); val q = p.K * z; return p.sprites.get("$anim@$z", f) { Chars.load(n, q) } }
/** 單張的立體小圖：圖示、道具、投射物。 */
fun Art.icon(n: String, s: Double) { ctx.save(); ctx.scale(s, s); paste(pic("e$n", n, 0, if (s < .8) .8 else if (s <= 1.25) 1.25 else 2.5)); ctx.restore() }
/** 兩格之間用淡入接起來，動作不會一頓一頓。 */
private fun Art.blend(n: Int, at: Double, get: (Int) -> Sprite?) { val u = at * n; val f = Math.floorMod(floor(u).toInt(), n); val s = get(f); paste(s); val d = u - floor(u); if (d > .04) { val b = get((f + 1) % n); if (b !== s) { ctx.globalAlpha *= d; paste(b); ctx.globalAlpha /= d } } }
private fun hero(z: Double) = z > 2.5

fun Art.drawTower(k: String, x: Double, y: Double, s: Double, o: TO = TO()) {
    val t = o.t; val L = (if (o.look > 0) o.look else if (o.lv > 0) o.lv else 1.0).toInt(); val m = o.rec > 0; val r = if (m) o.rec * 5 else 0.0; val br = sin(t * 2.6) * .022; val z = sizeOf(s); val n = "$k$L"
    ctx.save(); ctx.translate(x, y); ctx.scale(s, s); ctx.translate(0.0, 26.0); ctx.scale(1 + br + r * .1, 1 - br - r * .12); ctx.sway(sin(t * 1.3) * .02); ctx.translate(0.0, -26.0)
    when {
        hero(z) -> paste(pic(n + (if (m) "M" else "H"), n + (if (m) "h1" else "h0"), 0, z))
        m -> paste(pic(n + "m", n + "m0", 0, z))
        o.low -> paste(pic(n + "l", n + "l0", 0, z))
        o.sad -> paste(pic(n + "s", n + "s0", 0, z))
        else -> blend(TF, t / T_LOOP) { f -> pic(n, n + "i$f", f, z) }
    }
    ctx.restore(); for (i in 0 until o.lv.toInt()) star(x + (i - (o.lv - 1) / 2) * 13 * s, y + 32 * s, 6.5 * s, BUTTER, 3.0)
}
private const val BODY = .87 // 殭屍比植物高，整體縮一點才不會蓋到上一排
fun Art.drawFoe(k: String, x: Double, y: Double, s: Double, t: Double, o: FO = FO()) { // 原圖朝左
    ctx.save(); ctx.translate(x, y); ctx.translate(0.0, 27.0 * s); ctx.scale(s * BODY * (if (o.left) 1 else -1), s * BODY); ctx.translate(0.0, -27.0); val z = sizeOf(s); val n = "f$k"
    when {
        hero(z) -> { ctx.translate(0.0, 27.0); ctx.sway(sin(t * 1.75) * .035, 1 + sin(t * 3.5) * .008); ctx.translate(0.0, -27.0); paste(pic(n + "H", n + "h0", 0, z)) }
        o.eat -> { val f = Math.floorMod(floor(t / F_LOOP * 2 * EN).toInt(), EN); paste(pic(n + "e", n + "e$f", f, z)); for (i in 0..2) { val q = (t / F_LOOP * 2 + i / 3.0) % 1; ctx.globalAlpha *= 1 - q; leaf(-24 - q * 12, -8 - sin(q * 3) * 12 + i * 3, 7.0, 3.0, i + q * 3, LEAF, 0.0); ctx.globalAlpha /= max(1e-6, 1 - q) } }
        else -> { val f = Math.floorMod(floor(t / F_LOOP * FN).toInt(), FN); paste(pic(n, n + "w$f", f, z)) }
    }
    if (o.slow) { ctx.globalAlpha *= .35; circ(0.0, -4.0, 30.0, rgb(0x9FE0FF)); ctx.globalAlpha /= .35; for (q in listOf(a(-17.0, -30.0), a(17.0, -26.0), a(-20.0, 6.0))) for (i in 0..2) { val w = i * Math.PI / 3 + t; val c = kotlin.math.cos(w) * 5; val d = sin(w) * 5; ctx.seg(q[0] + c, q[1] + d, q[0] - c, q[1] - d, -1, 2.2) } }
    ctx.restore()
}
private val SHADE = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { colorFilter = PorterDuffColorFilter(rgb(0x1D0F2B), PorterDuff.Mode.SRC_IN) }
/** 未解鎖的剪影。 */
fun Painter.drawShade(k: String, x: Double, y: Double, s: Double) { ctx.save(); ctx.translate(x, y); ctx.scale(s, s); ctx.globalAlpha = .55; paste(pic(k + "1", k + "1i0", 0, sizeOf(s)), SHADE); ctx.restore() }

// 對戰場上每排都有果樹和夢境門
private const val PO_L = Math.PI / 1.3
fun Painter.fastTree(f: Double, t: Double) { val n = if (f > 0) max(1.0, jround(f * 10)).toInt() else 0; ctx.save(); ctx.translate(0.0, 27.0); ctx.sway(sin(t * 1.6) * .022); ctx.translate(0.0, -27.0); paste(pic("tree$n", "tree${n}x0", 0, 1.2)); ctx.restore() }
fun Painter.fastPortal(x: Double, y: Double, t: Double, on: Boolean) {
    val i = Math.floorMod(floor(t / PO_L * 18).toInt(), 18); ctx.save(); ctx.translate(x, y); if (on) { ctx.translate(0.0, 27.0); ctx.scale(1.12, 1.12); ctx.translate(0.0, -27.0) }
    paste(sprites.get("po$on", i, a(-44.0, -58.0, 88.0, 108.0), K) { portalGlow(i / 18.0 * PO_L, on) }); paste(pic("portal", "portalx0", 0, 1.2)); ctx.restore()
}
