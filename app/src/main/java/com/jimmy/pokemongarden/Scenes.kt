package com.jimmy.pokemongarden

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Handler
import android.os.Looper
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/** 整張背景。以手機的真實解析度在背景執行緒畫好，之後每格只要貼上。 */
class Scenes(private val sync: Boolean) {
    private val map = LinkedHashMap<String, Bitmap>(); private val busy = HashSet<String>(); private var gen = 0
    private val main by lazy { Handler(Looper.getMainLooper()) }
    private val pool by lazy { Executors.newSingleThreadExecutor { r -> Thread(r, "scene") } }
    val pending get() = busy.isNotEmpty()
    fun clear() { map.clear(); busy.clear(); gen++ }
    fun get(key: String, w: Int, h: Int, k: Double, fn: Art.() -> Unit): Bitmap? {
        map.remove(key)?.let { map[key] = it; return it }
        fun make(): Bitmap { val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); val c = Canvas(b); c.scale(k.toFloat(), k.toFloat()); Art(Ctx(c, true)).fn(); b.prepareToDraw(); return b }
        fun put(b: Bitmap) { map[key] = b; while (map.size > 2) map.remove(map.keys.first()) } // 只留夜空和目前的戰場
        if (sync) return make().also { put(it) }
        if (busy.add(key)) { val g = gen; pool.execute { val b = make(); main.post { if (g == gen) { busy.remove(key); put(b) } } } }
        return null
    }
}

private fun Art.blob(x: Double, y: Double, a: Double, b: Double, c: Int, blur: Double) { ctx.beginPath(); ctx.ellipse(x, y, a, b, 0.0, 0.0, TAU); ctx.fillPath(ctx.path, c, blur) }
private fun Random.at(a: Double, b: Double) = a + nextDouble() * (b - a)
/** 一撮草：幾片彎彎的葉子，根部深、尖端亮。 */
private fun Art.tuft(R: Random, x: Double, y: Double, h: Double, c: Int, n: Int) {
    for (i in 0 until n) {
        val a = (i - (n - 1) / 2.0) * .32 + R.at(-.18, .18); val l = h * R.at(.7, 1.15); val w = h * .13; val tx = x + sin(a) * l; val ty = y - cos(a) * l; val col = mix(c, if (R.nextInt(3) > 0) rgb(0xF6FFB8) else rgb(0x0F3A30), R.at(.1, .34))
        ctx.beginPath(); ctx.moveTo(x - w + i, y); ctx.quadraticCurveTo(x + sin(a) * l * .25 - w, y - l * .6, tx, ty); ctx.quadraticCurveTo(x + sin(a) * l * .25 + w, y - l * .55, x + w + i, y); ctx.fillPath(ctx.path, col)
    }
}
private fun Art.moon(x: Double, y: Double, r: Double) {
    blob(x, y, r * 2.9, r * 2.9, rgba(0xFFE2A0, .16), r); blob(x, y, r * 1.5, r * 1.5, rgba(0xFFEDB8, .34), r * .4)
    ctx.beginPath(); ctx.arc(x, y, r, 0.0, TAU); ctx.fillPath(ctx.path, Grad(x - r * .35, y - r * .4, 0.0, 0.0, r * 1.7).addColorStop(0.0, rgb(0xFFFBE6)).addColorStop(.5, rgb(0xFFE9A8)).addColorStop(1.0, rgb(0xDDAE62)))
    ctx.save(); ctx.clip(); for (q in listOf(a(-.4, -.25, .17), a(.3, .25, .25), a(.05, -.55, .1), a(-.2, .5, .14), a(.58, -.2, .12), a(-.68, .2, .1), a(.15, -.1, .07))) { val cx = x + q[0] * r; val cy = y + q[1] * r; val c = q[2] * r; blob(cx, cy, c, c * .92, rgba(0xC99A4E, .42), c * .16); ctx.beginPath(); ctx.arc(cx, cy, c, .4, PI - .2); ctx.strokePath(ctx.path, rgba(0xFFFBE0, .55), r * .03) }; ctx.restore()
}
/** 花園夜景：銀河、月亮、雲、層層山丘、小屋、籬笆、草地與會發光的花。 */
fun Art.nightScene(W: Double, H: Double) {
    val R = Random(7); ctx.fillStyle = Grad(0.0, 0.0, 0.0, H).addColorStop(0.0, rgb(0x171140)).addColorStop(.38, rgb(0x35286E)).addColorStop(.66, rgb(0x74509A)).addColorStop(.84, rgb(0xC9748F)).addColorStop(1.0, rgb(0xF0A98C)); ctx.fillRect(0.0, 0.0, W, H)
    for (i in 0 until 26) { val q = i / 25.0; blob(W * (-.05 + q * .95), 40 + sin(q * 4) * 38 + q * 150 + R.at(-22.0, 22.0), R.at(50.0, 110.0), R.at(18.0, 42.0), rgba(listOf(0xB9A4FF, 0x8FB4FF, 0xF2B4E4)[i % 3], .1), 26.0) } // 銀河
    for (i in 0 until 460) { val y = R.nextDouble().pow(1.4) * 400; circ(R.at(0.0, W), y, R.at(.35, 1.25), rgba(listOf(0xFFFFFF, 0xFFF0C8, 0xCFE0FF)[i % 3], R.at(.3, .95) * (1 - y / 520))) }
    for (i in 0 until 16) { val x = R.at(20.0, W - 20); val y = R.at(14.0, 250.0); val r = R.at(3.0, 7.0); blob(x, y, r, r, rgba(0xFFFFFF, .4), r * .6); ctx.seg(x - r, y, x + r, y, rgba(0xFFFFFF, .7), .6); ctx.seg(x, y - r, x, y + r, rgba(0xFFFFFF, .7), .6); circ(x, y, 1.1, -1) }
    moon(W - 130, 108.0, 52.0)
    fun cloud(x: Double, y: Double, s: Double, a: Double) { for (i in 0 until 9) { val q = i / 8.0; val r = (16 + sin(q * PI) * 22 + R.at(-5.0, 5.0)) * s; blob(x + (q - .5) * 190 * s, y - sin(q * PI) * 13 * s, r * 1.3, r * .62, rgba(0xE9CDF2, a), 7 * s) }; for (i in 0 until 6) { val q = i / 5.0; blob(x + (q - .5) * 130 * s - 4, y - 12 * s - sin(q * PI) * 15 * s, 20 * s, 9 * s, rgba(0xFFF3E0, a * .9), 6 * s) } }
    cloud(W - 190, 168.0, .95, .26); cloud(W * .16, 120.0, 1.1, .2); cloud(W * .5, 62.0, .7, .15)
    // 山丘：一層比一層近，月光打在稜線上
    val hill = listOf(a(0x6B4A8C.toDouble(), 176.0, 30.0, 210.0), a(0x4D3A78.toDouble(), 138.0, 28.0, 160.0), a(0x35406A.toDouble(), 102.0, 18.0, 120.0))
    hill.forEachIndexed { n, h ->
        val c = rgb(h[0].toInt()); fun top(x: Double) = H - h[1] - sin(x / h[3] + n * 2) * h[2] - sin(x / 47 + n) * 3
        ctx.beginPath(); ctx.moveTo(0.0, H + 9); var x = 0.0; while (x <= W + 12) { ctx.lineTo(x, top(x)); x += 8 }; ctx.lineTo(W + 20, H + 9); ctx.closePath(); ctx.fillPath(ctx.path, Grad(0.0, H - h[1] - h[2], 0.0, H).addColorStop(0.0, mix(c, rgb(0xF0B0C8), .28)).addColorStop(.35, c).addColorStop(1.0, mix(c, rgb(0x120A30), .35)))
        ctx.beginPath(); x = 0.0; while (x <= W + 12) { ctx.lineTo(x, top(x) + .8); x += 8 }; ctx.strokePath(ctx.path, rgba(0xFFD9E8, .32), 1.5)
        x = R.at(0.0, 30.0); while (x < W) { // 樹叢
            val y = top(x); val s = R.at(.7, 1.25) * (1 + n * .18); val cc = mix(c, rgb(0x0F0A2C), .22)
            if (R.nextInt(3) == 0) for (j in 0..3) { ctx.beginPath(); pPoly(listOf(a(x - (13 - j * 2.6) * s, y + 3 - j * 9 * s), a(x + (13 - j * 2.6) * s, y + 3 - j * 9 * s), a(x, y - 15 * s - j * 9 * s)))(ctx); ctx.fillPath(ctx.path, mix(cc, rgb(0xC8A0E0), j * .05)) }
            else { ctx.seg(x, y + 5, x, y - 12 * s, mix(cc, INK, .4), 3 * s); for (j in 0 until 8) circ(x + R.at(-14.0, 14.0) * s, y - 20 * s + R.at(-11.0, 9.0) * s, R.at(6.0, 11.0) * s, mix(cc, rgb(0xC8A0E0), R.at(0.0, .2))) }
            x += R.at(22.0, 64.0)
        }
        blob(W / 2, H - h[1] + 46, W * .7, 20.0, rgba(0xE9A8D0, .13), 20.0) // 山間的霧
    }
    // 遠方亮著燈的小屋
    at(W * .9, H - 138, 1.0) { blob(0.0, -4.0, 46.0, 34.0, rgba(0xFFC46A, .22), 16.0); poly(listOf(a(-21.0, -10.0), a(21.0, -10.0), a(21.0, 20.0), a(-21.0, 20.0)), rgb(0x3A2858)); box(9.0, -38.0, 7.0, 18.0, 1.0, rgb(0x2E1F4A)); poly(listOf(a(-28.0, -8.0), a(0.0, -34.0), a(28.0, -8.0)), rgb(0x5A2F5E)); ctx.seg(-27.0, -8.5, 0.0, -33.5, rgba(0xFFD0E0, .6), 1.2); for (x in doubleArrayOf(-12.0, 4.0)) { box(x, -2.0, 9.0, 10.0, 1.5, rgb(0xFFE08A)); ctx.seg(x + 4.5, -2.0, x + 4.5, 8.0, rgb(0x6A4030), 1.0); ctx.seg(x, 3.0, x + 9, 3.0, rgb(0x6A4030), 1.0) } }
    // 近處草地
    ctx.beginPath(); ctx.moveTo(0.0, H + 9); var x = 0.0; while (x <= W + 12) { ctx.lineTo(x, H - 62 - sin(x / 130 + 1) * 11); x += 8 }; ctx.lineTo(W + 20, H + 9); ctx.closePath(); ctx.fillPath(ctx.path, Grad(0.0, H - 74, 0.0, H).addColorStop(0.0, rgb(0x3F7468)).addColorStop(.4, rgb(0x2C5458)).addColorStop(1.0, rgb(0x1B2E44)))
    x = 14.0; while (x < W) { val y = H - 66 - sin(x / 130 + 1) * 11; ctx.seg(x, y + 7, x, y - 17, rgb(0x2A1C40), 5.2); ctx.seg(x, y + 7, x, y - 17, rgb(0xA98A9E), 3.6); ctx.seg(x - 1, y + 6, x - 1, y - 16, rgba(0xFFF0F4, .5), .9); x += 27 }
    for (dy in doubleArrayOf(-9.0, 1.0)) { ctx.beginPath(); x = 0.0; while (x <= W + 12) { ctx.lineTo(x, H - 66 - sin(x / 130 + 1) * 11 + dy); x += 9 }; val p = android.graphics.Path(ctx.path); ctx.strokePath(p, rgb(0x2A1C40), 4.4); ctx.strokePath(p, rgb(0xB898AC), 2.8) }
    for (j in 0 until 5) { val y0 = H - 56 + j * 13; for (i in 0 until (W / 7).toInt()) tuft(R, R.at(0.0, W), y0 + R.at(0.0, 13.0), R.at(7.0, 11.0) + j * 1.4, mix(rgb(0x3F7A66), rgb(0x1E3A48), j / 6.0), 3) }
    for (i in 0 until (W / 30).toInt()) { // 發光的小花
        val fx = 10 + i * 30.0 + R.at(-9.0, 9.0); val y = H - R.at(14.0, 50.0); val c = rgb(listOf(0xFFE08A, 0xF7A8C4, 0xB79BF2, 0x8FE3CB)[i % 4]); blob(fx, y - 9, 11.0, 11.0, rgba(c, .5), 7.0); ctx.seg(fx, y + 8, fx - 1, y - 7, rgb(0x5A9A74), 1.8); leaf(fx, y + 3, 8.0, 4.0, -.6, rgb(0x5A9A74), 0.0)
        for (q in 0..4) { val a = q * TAU / 5 - 1.57 + i; circ(fx + cos(a) * 3.1, y - 9 + sin(a) * 3.1, 2.3, c) }; circ(fx, y - 9, 1.8, rgb(0xFFFBE0))
    }
    ctx.fillStyle = Grad(0.0, 0.0, 0.0, 90.0).addColorStop(0.0, rgba(0x0C0626, .5)).addColorStop(1.0, 0x0C0626); ctx.fillRect(0.0, 0.0, W, 90.0)
}

/** 提高飽和度。 */
private fun vivid(c: Int): Int { val r = c shr 16 and 255; val g = c shr 8 and 255; val b = c and 255; val m = (r + g + b) / 3.0; fun q(v: Int) = (m + (v - m) * 1.38).toInt().coerceIn(0, 255)
    return rgb((q(r) shl 16) or (q(g) shl 8) or q(b)) }
private fun grassy(c: Int) = (c shr 8 and 255).let { it > (c shr 16 and 255) + 8 && it > (c and 255) + 8 }
/** 石板、沙地、雪地、木棧：顆粒、裂痕與斜邊，不長草。 */
private fun Art.paving(R: Random, x: Double, y: Double, c: Int) {
    for (i in 0 until 130) circ(x + R.at(5.0, CELL - 5), y + R.at(10.0, CELL - 19), R.at(.35, 1.0), if (i % 2 > 0) mix(c, -1, R.at(.2, .5)) else mix(c, rgb(0x1E1440), R.at(.1, .34)))
    for (k in 0 until 1 + R.nextInt(2)) { var a = x + R.at(14.0, 70.0); var b = y + 9; ctx.beginPath(); ctx.moveTo(a, b); for (i in 0 until 3 + R.nextInt(3)) { a += R.at(-7.0, 7.0); b += R.at(4.0, 9.0); ctx.lineTo(a, b) }; val p = android.graphics.Path(ctx.path); ctx.strokePath(p, mix(c, rgb(0x1E1440), .3), 1.1); ctx.save(); ctx.translate(.8, .7); ctx.strokePath(p, rgba(0xFFFFFF, .3), .7); ctx.restore() }
    ctx.seg(x + 7, y + CELL - 17, x + CELL - 7, y + CELL - 17, mix(c, rgb(0x1E1440), .32), 2.0); ctx.seg(x + 9, y + 8.5, x + CELL - 9, y + 8.5, rgba(0xFFFFFF, .5), 1.4)
}

/** 畫戰場需要的資料，先複製一份給背景執行緒。 */
class BoardInfo(val L: Level, val rows: List<Double>, val vs: Boolean, val W: Double, val H: Double, val BX: Double, val BY: Double, val BS: Double)

/** 戰場：修剪過的草皮、泥土邊、石頭、兩側的果園暖光和夢境紫霧。 */
fun Art.boardScene(b: BoardInfo) {
    val th = TH.getValue(b.L.th); val R = Random(b.L.n.hashCode()); val green = grassy(th.tile); val lawn = grassy(th.bg); val W = b.W; val H = b.H; val LW = COLS * CELL
    ctx.fillStyle = Grad(0.0, 0.0, 0.0, H).addColorStop(0.0, mix(th.bg, rgb(0x241650), .34)).addColorStop(.35, vivid(th.bg)).addColorStop(1.0, mix(vivid(th.bg), rgb(0x1C1440), .24)); ctx.fillRect(0.0, 0.0, W, H)
    for (i in 0 until 46) blob(R.at(0.0, W), R.at(0.0, H), R.at(30.0, 90.0), R.at(12.0, 34.0), if (i % 2 > 0) rgba(0xFFFFFF, .06) else rgba(0x1A1040, .09), 12.0)
    val g1 = mix(th.bg, rgb(0x103A2C), .16); val many = (W * H / (if (lawn) 190 else 620)).toInt(); for (i in 0 until many) { val y = H * i / many; val x = R.at(0.0, W); if (lawn) tuft(R, x, y + 4, R.at(5.0, 10.0), if (i % 3 == 0) mix(g1, rgb(0xE8FF9A), .2) else g1, 2 + R.nextInt(2)) else circ(x, y, R.at(.4, 1.6), if (i % 2 > 0) rgba(0xFFFFFF, .16) else rgba(0x1A1040, .2)) }
    for (i in 0 until 46) { val x = R.at(0.0, W); val y = R.at(60.0, H); if (i % 3 == 0) flower(x, y, R.at(.34, .6), rgb(listOf(0xFFFFFF, 0xFFD0E0, 0xFFE9A0, 0xD8C8FF)[i % 4])) else { val r = R.at(2.0, 4.6); blob(x + 1, y + r * .6, r * 1.1, r * .6, rgba(0x1A1030, .4), 1.2); ell(x, y, r, r * .74, rgb(listOf(0xB8B2C6, 0x9F98B2, 0xCFC8DA)[i % 3])) } }
    ctx.fillStyle = Grad(0.0, 0.0, max(1.0, b.BX), 0.0).addColorStop(0.0, rgba(0xFFD678, .4)).addColorStop(1.0, 0xFFD678); ctx.fillRect(0.0, 0.0, b.BX, H)
    val ex = b.BX + LW * b.BS; ctx.fillStyle = Grad(ex - 70, 0.0, min(W, ex + 120), 0.0).addColorStop(0.0, 0x46287E).addColorStop(1.0, rgba(0x3A2078, .8)); ctx.fillRect(ex - 70, 0.0, W - ex + 70, H)
    for (i in 0 until 16) blob(ex + R.at(44.0, max(60.0, W - ex + 30)), R.at(40.0, H), R.at(30.0, 70.0), R.at(14.0, 30.0), rgba(listOf(0xB79BF2, 0x7A5AC8, 0xE0A8E8)[i % 3], .17), 15.0)
    for (i in 0 until ((W - ex) / 5).toInt()) { val x = ex + 62 + R.at(0.0, max(20.0, W - ex - 70)); val y = R.at(64.0, H - 20); val r = R.at(.8, 2.6); blob(x, y, r * 2.4, r * 2.4, rgba(0xFFF0C0, .24), r * 1.4); star(x, y, r, rgba(0xFFF3C8, .85)) }
    ctx.save(); ctx.translate(b.BX, b.BY); ctx.scale(b.BS, b.BS)
    b.rows.each { r ->
        val y = r * CELL; ctx.beginPath(); ctx.roundRect(-50.0, y + 8, LW + 92, CELL - 6, 20.0); ctx.fillPath(ctx.path, rgba(0x1E1030, .5), 7.0)
        // 泥土邊：顆粒、小石子
        ctx.beginPath(); ctx.roundRect(-52.0, y + 2, LW + 92, CELL - 6, 18.0); ctx.strokePath(ctx.path, dk(th.edge), 4.0); ctx.fillPath(ctx.path, Grad(0.0, y, 0.0, y + CELL).addColorStop(0.0, mix(th.edge, rgb(0xFFF3D0), .3)).addColorStop(.3, th.edge).addColorStop(1.0, mix(th.edge, rgb(0x2A1030), .38)))
        ctx.save(); ctx.clip(); for (i in 0 until 420) { val x = R.at(-50.0, LW + 38); val yy = y + CELL - 4 - R.at(0.0, 11.0); circ(x, yy, R.at(.4, 1.3), if (i % 2 > 0) rgba(0xFFF0D0, .3) else rgba(0x2A1030, .34)) }
        for (i in 0 until 26) { val x = R.at(-48.0, LW + 36); val q = R.at(1.6, 3.1); ell(x, y + CELL - 9 + R.at(-2.0, 2.0), q, q * .7, mix(th.edge, rgb(0xF4ECFF), .5)) }; ctx.restore()
        // 草皮
        ctx.beginPath(); ctx.roundRect(-48.0, y + 4, LW + 84, CELL - 17, 15.0); ctx.fillPath(ctx.path, Grad(0.0, y, 0.0, y + CELL).addColorStop(0.0, mix(th.road, -1, .14)).addColorStop(1.0, mix(th.road, rgb(0x123A30), .16)))
        ctx.save(); ctx.clip()
        for (c in rng(0.0, COLS)) {
            val x = c * CELL; val k = ((c + r) % 2).toInt(); val base = if (green) mix(vivid(th.tile), if (k == 0) rgb(0xF2FF9A) else rgb(0x0E5A34), .13) else if (k == 0) mix(th.tile, -1, .12) else mix(th.tile, rgb(0x2A2050), .1)
            ctx.fillStyle = Grad(0.0, y + 4, 0.0, y + CELL - 12).addColorStop(0.0, mix(base, rgb(0xFFFFD8), .2)).addColorStop(.5, base).addColorStop(1.0, mix(base, rgb(0x1A3A48), .18)); ctx.fillRect(x, y + 4, CELL, CELL - 17)
            for (i in 0 until 5) blob(x + R.at(8.0, 76.0), y + R.at(12.0, 60.0), R.at(8.0, 17.0), R.at(4.0, 8.0), if (i % 2 > 0) rgba(0xFFFFFF, .1) else rgba(0x123A30, .08), 4.0)
            if (!green) paving(R, x, y, base) else for (i in 0 until 210) { val yy = y + 9 + i * 62 / 210.0; val xx = x + R.at(1.0, CELL - 1); val h = R.at(3.6, 6.6); val lean = if (k == 0) R.at(.2, 1.6) else R.at(-1.6, -.2); ctx.seg(xx, yy, xx + lean, yy - h, mix(base, if (i % 3 == 0) rgb(0x14483A) else rgb(0xF8FFC0), R.at(.1, .36)), R.at(.6, 1.15)) }
            ctx.beginPath(); ctx.roundRect(x + 3, y + 7, CELL - 6, CELL - 23, 11.0); ctx.strokePath(ctx.path, rgba(0xFFFFFF, .15), 1.2); ctx.seg(x, y + 6, x, y + CELL - 14, rgba(0x123A30, .16), 1.4)
            if (!green) continue
            if (R.nextInt(4) == 0) flower(x + R.at(10.0, 74.0), y + R.at(14.0, 62.0), .34, rgb(listOf(0xFFFFFF, 0xFFE08A, 0xFFC8DA)[R.nextInt(3)])) else if (R.nextInt(3) == 0) { val cx = x + R.at(10.0, 74.0); val cy = y + R.at(14.0, 62.0); for (i in 0..2) { val a = i * 2.1; circ(cx + cos(a) * 1.9, cy + sin(a) * 1.9, 1.7, mix(base, rgb(0x1E6A3A), .45)) } }
        }
        ctx.beginPath(); ctx.roundRect(-48.0, y + 2, LW + 84, CELL - 15, 15.0); ctx.strokePath(ctx.path, rgba(0xFFFFE0, .34), 2.2); ctx.restore()
        var x = -46.0; while (green && x < LW + 34) { tuft(R, x, y + CELL - 10, R.at(5.0, 9.0), mix(th.tile, rgb(0x1E6A40), .2), 3); x += R.at(6.0, 15.0) } // 垂在泥土上的草
    }
    b.L.block.each { q -> if (q[1] in b.rows) { val x = cellX(q[0]); val y = cellY(q[1]); blob(x, y + 17, 34.0, 9.0, rgba(0x1E1030, .42), 5.0)
        listOf(a(-15.0, 6.0, 17.0, 12.0), a(14.0, 9.0, 18.0, 13.0), a(2.0, -9.0, 18.0, 12.0)).forEachIndexed { i, p -> vol(rgb(listOf(0xA9A4B8, 0xBDB8CC, 0xC9C5D6)[i]), 4.0, pEll(x + p[0], y + p[1], p[2], p[3]), VP(d = 5.0, inn = {
            for (j in 0 until 26) circ(x + p[0] + R.at(-p[2], p[2]), y + p[1] + R.at(-p[3], p[3]), R.at(.4, 1.1), if (j % 2 > 0) rgba(0x3A2A58, .3) else rgba(0xFFFFFF, .5)); line(listOf(a(x + p[0] - 5, y + p[1] - 6), a(x + p[0] - 1, y + p[1] - 1), a(x + p[0] - 4, y + p[1] + 5)), rgba(0x3A2A58, .4), .9); blob(x + p[0] - 4, y + p[1] - p[3] + 2, p[2] * .5, 3.4, rgba(0x6FA860, .75), 1.2)
        })) }; flower(x + 20, y - 4, .8, -1); tuft(R, x - 26, y + 20, 8.0, th.tile, 4); tuft(R, x + 30, y + 23, 7.0, th.tile, 4) } }
    for (r in rng(0.0, ROWS)) if (r !in b.rows) for (c in 0 until 7) drawProp(th.prop, 54.0 + c * 108, cellY(r))
    ctx.restore()
    val m = b.BX - 66 * b.BS; if (m > 84 && !b.vs) for (i in 0 until 6) at(m / 2 + (if (i % 2 > 0) 12 else -12), 112.0 + i * 76, 1.05) { drawProp(th.prop, 0.0, 0.0) }
    for (q in listOf(a(0.0, 0.0), a(W, 0.0), a(0.0, H), a(W, H))) { val r = W * .34; ctx.beginPath(); ctx.arc(q[0], q[1], r, 0.0, TAU); ctx.fillPath(ctx.path, Grad(q[0], q[1], 0.0, 0.0, r).addColorStop(0.0, rgba(0x120830, .42)).addColorStop(1.0, 0x120830)) } // 四角暗一點
}
