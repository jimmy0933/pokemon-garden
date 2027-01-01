package com.jimmy.pokemongarden

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import java.util.concurrent.Executors
import kotlin.math.max
import kotlin.math.min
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
private fun Art.img(b: Bitmap, x: Double, y: Double, w: Double, h: Double, src: Rect? = null, p: Paint = ctx.bp) { p.alpha = 255; ctx.canvas.drawBitmap(b, src, RectF(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + h).toFloat()), p) }

/** 花園夜景。原圖 1380×600，窄一點的螢幕從左邊裁掉，月亮和小屋都留著。 */
fun Art.nightScene(W: Double, H: Double, px: Double) { val b = Env.load("night", px * 1380 / W); img(b, W - 1380, 0.0, 1380.0, H); ctx.fillStyle = Grad(0.0, 0.0, 0.0, 80.0).addColorStop(0.0, rgba(0x0C0626, .4)).addColorStop(1.0, 0x0C0626); ctx.fillRect(0.0, 0.0, W, 80.0) }

/** 畫戰場需要的資料，先複製一份給背景執行緒。 */
class BoardInfo(val L: Level, val rows: List<Double>, val vs: Boolean, val W: Double, val H: Double, val BX: Double, val BY: Double, val BS: Double, val px: Double)

/** 站在地上的道具，腳下有影子。 */
private fun Art.stand(n: String, x: Double, y: Double, s: Double, w: Double = 30.0) = at(x, y, s) { blob(3.0, 27.0, w, w * .3, rgba(0x120822, .5), 5.0); prop(n) }

/** 戰場：地面、一排一排墊高的花台、障礙石和場邊道具，再加上兩側的果園暖光和夢境紫霧。 */
fun Art.boardScene(b: BoardInfo) {
    val R = Random(b.L.n.hashCode()); val W = b.W; val H = b.H; val LW = COLS * CELL; val name = b.L.th; val prop = TH.getValue(name).prop
    img(Env.load("bg_$name", b.px * 1380 / W), (W - 1380) / 2, 0.0, 1380.0, H)
    ctx.fillStyle = Grad(0.0, 0.0, max(1.0, b.BX), 0.0).addColorStop(0.0, rgba(0xFFC860, .34)).addColorStop(1.0, 0xFFC860); ctx.fillRect(0.0, 0.0, b.BX, H)
    val ex = b.BX + LW * b.BS; ctx.fillStyle = Grad(ex - 70, 0.0, min(W, ex + 120), 0.0).addColorStop(0.0, 0x46287E).addColorStop(1.0, rgba(0x2A1460, .78)); ctx.fillRect(ex - 70, 0.0, W - ex + 70, H)
    for (i in 0 until 16) blob(ex + R.at(44.0, max(60.0, W - ex + 30)), R.at(40.0, H), R.at(30.0, 70.0), R.at(14.0, 30.0), rgba(listOf(0xB79BF2, 0x7A5AC8, 0xE0A8E8)[i % 3], .15), 15.0)
    for (i in 0 until ((W - ex) / 5).toInt()) { val x = ex + 62 + R.at(0.0, max(20.0, W - ex - 70)); val y = R.at(64.0, H - 20); val r = R.at(.6, 1.8); blob(x, y, r * 2.4, r * 2.4, rgba(0xFFF0C0, .3), r * 1.4); circ(x, y, r * .6, rgba(0xFFF8DC, .9)) }
    ctx.save(); ctx.translate(b.BX, b.BY); ctx.scale(b.BS, b.BS)
    for (r in b.rows) { ctx.beginPath(); ctx.roundRect(-44.0, r * CELL + 12, LW + 86, CELL - 4, 16.0); ctx.fillPath(ctx.path, rgba(0x0C0618, .6), 7.0) }
    for (r in b.rows) img(Env.load("st${((r + b.L.n.length) % 3).toInt()}_$name", b.px * 864 * b.BS / W), -60.0, r * CELL - 8, 864.0, 100.0)
    for (q in b.L.block.sortedBy { it[1] }) if (q[1] in b.rows) stand("rock", cellX(q[0]), cellY(q[1]) - 5, 1.35, 33.0)
    for (r in rng(0.0, ROWS)) if (r !in b.rows) for (c in 0 until 7) stand(prop, 54.0 + c * 108, cellY(r), .86)
    ctx.restore()
    val m = b.BX - 66 * b.BS; if (m > 84 && !b.vs) for (i in 0 until 5) stand(prop, m / 2 + (if (i % 2 > 0) 15 else -15), 124.0 + i * 92, 1.0)
    for (q in listOf(a(0.0, 0.0), a(W, 0.0), a(0.0, H), a(W, H))) { val r = W * .34; ctx.beginPath(); ctx.arc(q[0], q[1], r, 0.0, TAU); ctx.fillPath(ctx.path, Grad(q[0], q[1], 0.0, 0.0, r).addColorStop(0.0, rgba(0x120830, .42)).addColorStop(1.0, 0x120830)) } // 四角暗一點
}

/** 角色舞台：取夜景（或早晨版）靠近地面的一塊，腳底對在草地上。 */
fun Art.stageScene(foe: Boolean, w: Double, h: Double, px: Double) {
    val z = if (h < 200) .62 else 1.0; val b = Env.load(if (foe) "night" else "day", 1380 * px * z); ctx.save(); ctx.beginPath(); ctx.rect(0.0, 0.0, w, h); ctx.clip()
    img(b, (w / 2 - (if (foe) 575 else 1010) * z).coerceIn(w - 1380 * z, 0.0), h - 596 * z, 1380 * z, 600 * z); ctx.fillStyle = Grad(0.0, h * .6, 0.0, h).addColorStop(0.0, 0x10081C).addColorStop(1.0, rgba(0x10081C, .3)); ctx.fillRect(0.0, h * .6, w, h * .4); ctx.restore()
}

/** 關卡選單的小地圖：真的場景縮小。 */
fun Art.mapScene(L: Level, w: Double, h: Double, px: Double) {
    img(Env.load("bg_${L.th}", px * 2), -w * .1, -(w * 1.2 * 600 / 1380 - h) / 2, w * 1.2, w * 1.2 * 600 / 1380); val s = h / (ROWS * CELL + 16); ctx.save(); ctx.translate((w - LWALL * s) / 2 + 60 * s, 8 * s); ctx.scale(s, s)
    for (r in L.rows) { ctx.beginPath(); ctx.roundRect(-44.0, r * CELL + 12, COLS * CELL + 86, CELL - 2, 16.0); ctx.fillPath(ctx.path, rgba(0x0C0618, .6)); img(Env.load("st0_${L.th}", px), -60.0, r * CELL - 8, 864.0, 100.0) }; ctx.restore()
}
private const val LWALL = 864.0
