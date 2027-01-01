package com.jimmy.pokemongarden

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.sin

// 動畫一圈的長度
const val T_LOOP = TAU / 2.6
const val F_LOOP = TAU / 3.5

val IRIS = mapOf(
    "lily" to rgb(0x5A9E4C), "lotus" to rgb(0x8A4A6A), "mint" to rgb(0x1F8F8A), "foxtail" to rgb(0xC98A1A), "puff" to rgb(0x8A7A4A), "hydra" to rgb(0x5A55C8), "lemon" to rgb(0x5F8F2A), "lantern" to rgb(0xC8501F), "morning" to rgb(0x3F62D8),
    "edel" to rgb(0x4A90C8), "pomeg" to rgb(0xB02848), "lavender" to rgb(0x7A48C0), "clover" to rgb(0x3F9A4A), "euca" to rgb(0x2F8F86), "pomelo" to rgb(0x9A7A1A), "bamboo" to rgb(0x5A7A2A), "taro" to rgb(0x8A4AA0), "mimosa" to rgb(0xD0508A)
)
class Arm(val x: Double, val y: Double, val c: Int)
val ARMS = mapOf(
    "lily" to Arm(15.0, 8.0, rgb(0x8CC65A)), "lotus" to Arm(17.0, 8.0, rgb(0xFFC6DA)), "foxtail" to Arm(18.0, 4.0, rgb(0xC9DC6A)), "puff" to Arm(22.0, 2.0, rgb(0x8CC65A)), "hydra" to Arm(25.0, 4.0, rgb(0x8CC65A)), "lemon" to Arm(19.0, 0.0, rgb(0x8CC65A)),
    "lantern" to Arm(20.0, 4.0, rgb(0xFFB05C)), "morning" to Arm(18.0, 2.0, rgb(0x8CC65A)), "edel" to Arm(24.0, 2.0, rgb(0xA8D3C0)), "pomeg" to Arm(22.0, 4.0, rgb(0xFF8A98)), "lavender" to Arm(21.0, 10.0, rgb(0xA9D0AC)), "clover" to Arm(22.0, 4.0, rgb(0x8FDC78)),
    "pomelo" to Arm(22.0, 8.0, rgb(0xF0EE98)), "taro" to Arm(26.0, 4.0, rgb(0xC9A0A8)), "mimosa" to Arm(14.0, 11.0, rgb(0x8CC65A))
)

private fun Art.ground(x: Double, y: Double, a: Double, b: Double) { ctx.beginPath(); ctx.ellipse(x, y, a, b, 0.0, 0.0, TAU); ctx.fillPath(ctx.path, rgba(0x1D0F2B, .34), 3.4); ctx.beginPath(); ctx.ellipse(x, y, a * .68, b * .6, 0.0, 0.0, TAU); ctx.fillPath(ctx.path, rgba(0x1D0F2B, .3), 1.6) }

fun Art.arms(k: String, t: Double, m: Boolean) { // 從身體後面伸出來；攻擊時右手往前揮
    val q = ARMS[k] ?: return; val w = sin(t * 2.6) * .22
    for (d in intArrayOf(-1, 1)) {
        ctx.save(); ctx.translate(d * q.x, q.y); ctx.scale(d.toDouble(), 1.0); ctx.rotate(if (m) (if (d > 0) -.55 else .5) else .5 - w * d); val l = if (m && d > 0) 15.0 else 10.0
        ctx.seg(-6.0, 0.0, l - 4, 0.0, dk(q.c), 7.2); line(listOf(a(-6.0, 0.0), a(l - 4, 0.0)), q.c, 3.9)
        vol(q.c, 3.0, pCirc(l - 1, 0.0, 4.6), VP(d = 2.0)); vol(q.c, 2.4, pEll(l - 2, -4.0, 1.9, 2.9, .2), VP(d = 1.0)); arc(l - .4, .5, 2.2, -.8, .9, rgba(0x2A4A20, .35), .8); ctx.restore()
    }
}

fun Art.rawTower(k: String, o: TO) {
    val t = o.t; val L = if (o.look > 0) o.look else if (o.lv > 0) o.lv else 1.0; val m = o.rec > 0; val sw = sin(t * 2.6); val fr = t / T_LOOP % 1
    iris = IRIS.getValue(k); blink = fr > .68 && fr < .77; sadFace = o.sad && !m; ctx.save(); ground(0.0, 27.0, 26.0, 5.6)
    if (L > 2) { ctx.beginPath(); ctx.arc(0.0, 0.0, 41.0, 0.0, TAU); ctx.fillPath(ctx.path, Grad(0.0, 0.0, 0.0, 0.0, 41.0).addColorStop(0.0, rgba(0xFFE07A, .55)).addColorStop(.6, rgba(0xFFE89A, .3 + sw * .06)).addColorStop(1.0, rgba(0xFFE89A, 0.0))) }
    arms(k, t, m)
    when (k) {
        "lily" -> tw_lily(t, L, m, sw, o); "lotus" -> tw_lotus(t, L, m, sw, o); "mint" -> tw_mint(t, L, m, sw, o); "foxtail" -> tw_foxtail(t, L, m, sw, o); "puff" -> tw_puff(t, L, m, sw, o); "hydra" -> tw_hydra(t, L, m, sw, o)
        "lemon" -> tw_lemon(t, L, m, sw, o); "lantern" -> tw_lantern(t, L, m, sw, o); "morning" -> tw_morning(t, L, m, sw, o); "lavender" -> tw_lavender(t, L, m, sw, o); "bamboo" -> tw_bamboo(t, L, m, sw, o); "edel" -> tw_edel(t, L, m, sw, o)
        "euca" -> tw_euca(t, L, m, sw, o); "pomelo" -> tw_pomelo(t, L, m, sw, o); "pomeg" -> tw_pomeg(t, L, m, sw, o); "taro" -> tw_taro(t, L, m, sw, o); "mimosa" -> tw_mimosa(t, L, m, sw, o); "clover" -> tw_clover(t, L, m, sw, o)
    }
    if (L > 2) for (i in 0..2) { val q = (t / T_LOOP + i / 3.0) % 1; ctx.globalAlpha = sin(q * PI); star(-24.0 + i * 24, 8 - q * 44, 3.0, rgb(0xFFFBE0)) }
    ctx.globalAlpha = 1.0; ctx.restore()
}

// ---------- 夢遊殭屍 ----------
fun Art.pat(k: String, c: Int) { when (k) {
    "stripe" -> for (x in doubleArrayOf(-19.0, -12.0, -5.0, 2.0, 9.0, 16.0)) { ctx.fillStyle = c; ctx.fillRect(x, -5.0, 3.3, 36.0); ctx.fillStyle = rgba(0x3C0F5A, .14); ctx.fillRect(x + 3.3, -5.0, .6, 36.0) }
    "dot" -> for (p in listOf(a(-9.0, 5.0), a(1.0, 5.0), a(10.0, 5.0), a(-4.0, 12.0), a(6.0, 12.0), a(-9.0, 19.0), a(1.0, 19.0), a(11.0, 19.0), a(-14.0, 12.0), a(14.0, 12.0))) { circ(p[0] + .3, p[1] + .5, 2.0, rgba(0x3C0F5A, .2)); circ(p[0], p[1], 1.9, c) }
    "star" -> for (p in listOf(a(-8.0, 7.0), a(7.0, 6.0), a(0.0, 15.0), a(-10.0, 19.0), a(10.0, 18.0), a(-16.0, 12.0), a(17.0, 11.0), a(1.0, 24.0))) { star(p[0] + .4, p[1] + .6, 3.3, rgba(0x2A0A4A, .28)); star(p[0], p[1], 3.2, c) }
    "cow" -> for (q in listOf(a(-9.0, 4.0, 5.0, 4.0), a(8.0, 7.0, 5.0, 6.0), a(-4.0, 17.0, 6.0, 4.0), a(12.0, 19.0, 4.0, 3.0))) ell(q[0], q[1], q[2], q[3], c, 0.0, .4)
    "check" -> { for (i in 0..5) for (j in 0..5) if ((i + j) % 2 > 0) { ctx.fillStyle = c; ctx.fillRect(-19 + i * 6.5, -4.0 + j * 6, 6.5, 6.0) }; for (i in 0..6) { ctx.seg(-19 + i * 6.5, -5.0, -19 + i * 6.5, 30.0, rgba(0xFFFFFF, .4), .6); ctx.seg(-20.0, -4.0 + i * 6, 22.0, -4.0 + i * 6, rgba(0xFFFFFF, .4), .6) } }
} }

/** 一根一根的髮絲，讓頭髮不是一整塊顏色。 */
private fun Art.strands(c: Int) { for (i in 0 until 15) { val x = -18 + i * 2.7; ctx.beginPath(); ctx.moveTo(x * .55, -43.0); ctx.quadraticCurveTo(x * 1.15, -32.0, x * 1.02, -14.0); ctx.strokePath(ctx.path, if (i % 3 == 0) mix(c, -1, .42) else mix(c, INK, .34), if (i % 3 == 0) .8 else .65) } }
fun Art.hair(k: String, c: Int) {
    val o = VP(d = 4.0, inn = { strands(c) })
    when (k) {
        "tuft" -> for (p in listOf(a(-8.0, -29.0, -.7), a(10.0, -29.0, .7), a(-2.0, -32.0, -.2), a(4.0, -32.0, .2))) vol(c, 3.0, pEll(p[0], p[1], 3.0, 7.8, p[2]), VP(d = 1.6, inn = { strands(c) }))
        "mop" -> vol(c, 3.8, { k -> k.moveTo(-19.0, -14.0); k.bezierCurveTo(-24.0, -40.0, 22.0, -42.0, 20.0, -17.0); k.lineTo(14.0, -23.0); k.lineTo(10.0, -17.0); k.lineTo(5.0, -24.0); k.lineTo(0.0, -18.0); k.lineTo(-5.0, -24.0); k.lineTo(-9.0, -17.0); k.lineTo(-13.0, -21.0); k.closePath() }, o)
        "bun" -> { vol(c, 3.8, pCirc(-3.0, -37.0, 7.5), VP(d = 3.0, inn = { for (i in 0..3) arc(-3.0, -37.0, 1.6 + i * 1.7, .4 + i, 4.2 + i, mix(c, if (i % 2 > 0) -1 else INK, .35), .8) })); vol(c, 3.8, { k -> k.moveTo(-19.0, -14.0); k.bezierCurveTo(-21.0, -37.0, 19.0, -38.0, 19.0, -19.0); k.quadraticCurveTo(2.0, -20.0, -8.0, -25.0); k.quadraticCurveTo(-11.0, -17.0, -19.0, -14.0) }, o) }
        "curl" -> { val P = listOf(a(-15.0, -23.0, 6.5), a(12.0, -28.0, 7.0), a(-7.0, -30.0, 7.5), a(3.0, -32.0, 8.0)); for (p in P) circ(p[0], p[1], p[2] + 1.8, dk(c)); for (p in P) { vol(c, 0.0, pCirc(p[0], p[1], p[2]), VP(d = 2.4)); for (i in 0..2) arc(p[0], p[1], p[2] - 1.8 - i * 1.9, 1.2 + i * 1.7, 4.6 + i * 1.7, if (i == 1) mix(c, -1, .5) else mix(c, INK, .32), .9) } }
        "slick" -> vol(c, 3.8, { k -> k.moveTo(-19.0, -10.0); k.bezierCurveTo(-25.0, -40.0, 14.0, -42.0, 20.0, -20.0); k.quadraticCurveTo(10.0, -26.0, 2.0, -19.0); k.quadraticCurveTo(-6.0, -27.0, -13.0, -20.0); k.quadraticCurveTo(-14.0, -14.0, -19.0, -10.0) }, VP(d = 4.0, inn = { strands(c); ctx.beginPath(); ctx.moveTo(-15.0, -24.0); ctx.quadraticCurveTo(0.0, -38.0, 15.0, -26.0); ctx.strokePath(ctx.path, rgba(0xFFFFFF, .4), 2.0) }))
    }
}

/** 夢遊殭屍的身體：拖鞋步、垂垂的睡衣、往前伸的手、一隻閉著一隻半開的眼睛。eating＝正在啃植物。 */
fun Art.sleeper(t: Double, o: SO) {
    val sk = o.skin; val st = sin(t * 7); val dark = mix(sk, rgb(0x3C1E64), .55); val e = eating; val ch = if (e) abs(sin(t * 7)) else 0.0; val reach = if (e) ch * 3 else st * 1.5; val pj = o.pj; val seam = mix(pj, rgb(0x2A0A4A), .42)
    fun stitch(x: Double, y: Double, x2: Double, y2: Double, n: Int) { for (i in 0 until n) { val a = (i + .15) / n; val b = (i + .7) / n; ctx.seg(x + (x2 - x) * a, y + (y2 - y) * a, x + (x2 - x) * b, y + (y2 - y) * b, rgba(0xFFFFFF, .62), .7) } }
    // 腳：一前一後踏步
    if (!o.noFeet) for ((x, u) in listOf(-7 + st * 5 to max(0.0, -cos(t * 7)) * 3, 8 - st * 5 to max(0.0, cos(t * 7)) * 3)) {
        vol(pj, 3.6, pBox(x - 4.5, 16 - u, 9.0, 9.0, 3.0), VP(d = 2.0, mat = 1, inn = { ctx.seg(x - 5, 22.4 - u, x + 5, 22.4 - u, seam, .8) }))
        vol(sk, 3.6, { k -> k.moveTo(x - 6, 28 - u); k.quadraticCurveTo(x - 6, 21 - u, x, 21.5 - u); k.quadraticCurveTo(x + 9, 21 - u, x + 10, 27 - u); k.quadraticCurveTo(x + 4, 30 - u, x - 6, 28 - u) }, VP(d = 2.4))
        if (!o.shoe) { for (a in doubleArrayOf(3.4, 5.6, 7.6)) ctx.seg(x + a, 25 - u, x + a, 27.4 - u, dark, .9); ell(x + 8.9, 25.4 - u, 1.1, .8, mix(sk, -1, .75)) }
    }
    // 後手
    if (!o.arm1) { ctx.save(); ctx.translate(7.0, 4.0); ctx.rotate(-.12 + st * .05); vol(mix(pj, rgb(0x2A0A4A), .12), 3.6, pPoly(listOf(a(-3.0, -5.0), a(12 + reach, -5.5), a(14 + reach, 5.0), a(-3.0, 5.0))), VP(d = 2.0, mat = 1)); hand(18 + reach, 0.0, -.1, sk); ctx.restore() }
    // 睡衣
    val folds: () -> Unit = { pat(o.pat, o.pc); for ((i, x) in doubleArrayOf(-9.0, -2.0, 6.0, 12.0).withIndex()) { ctx.beginPath(); ctx.moveTo(x + st * .5, 26.0); ctx.quadraticCurveTo(x + 2, 15.0, x - 1, 6.0 + i % 2 * 3); ctx.strokePath(ctx.path, rgba(0x46145A, .2), 1.8); ctx.beginPath(); ctx.moveTo(x + 1.5 + st * .5, 26.0); ctx.quadraticCurveTo(x + 3.5, 15.0, x + .5, 7.0 + i % 2 * 3); ctx.strokePath(ctx.path, rgba(0xFFFFFF, .3), .9) } }
    if (o.belly) vol(pj, 4.4, { k -> k.moveTo(-12.0, -4.0); k.bezierCurveTo(-30.0, 6.0, -26.0, 29.0, 0.0, 28.0); k.bezierCurveTo(27.0, 29.0, 30.0, 6.0, 13.0, -4.0); k.closePath() }, VP(d = 6.0, mat = 1, inn = folds))
    else vol(pj, 4.4, { k -> k.moveTo(-10.0, -4.0); k.lineTo(11.0, -4.0); k.bezierCurveTo(15.0, 6.0, 16.0, 14.0, 17 + st, 21.0); k.lineTo(12 + st, 19.5); k.lineTo(8 + st, 23.5); k.lineTo(3.0, 20.0); k.lineTo(-2.0, 24.0); k.lineTo(-7 + st, 20.5); k.lineTo(-11 + st, 24.0); k.lineTo(-17 + st, 21.0); k.bezierCurveTo(-16.0, 12.0, -14.0, 4.0, -10.0, -4.0) }, VP(d = 5.0, mat = 1, inn = folds))
    if (!o.bare) {
        ctx.save(); ctx.translate(-8.0, 13.0); ctx.rotate(-.2); vol(mix(o.pc, rgb(0xFFD9A0), .25), 1.5, pBox(-4.0, -4.0, 8.0, 8.0, 1.5), VP(d = 1.4, mat = 1)) // 補丁
        for (q in listOf(a(-5.0, -2.0), a(-5.0, 2.0), a(5.0, -2.0), a(5.0, 2.0), a(-2.0, -5.0), a(2.0, -5.0), a(-2.0, 5.0), a(2.0, 5.0))) ctx.seg(q[0] * .78, q[1] * .78, q[0] * 1.15, q[1] * 1.15, INK, .9); ctx.restore()
        ctx.seg(2.6, 1.0, 2.8, 19.0, seam, .9); stitch(3.9, 2.0, 4.0, 19.0, 7)
        for (a in doubleArrayOf(8.0, 15.0)) { circ(6.6, a, 2.1, -1, 1.5); for (q in listOf(a(-.6, -.6), a(.6, -.6), a(-.6, .6), a(.6, .6))) circ(6.6 + q[0], a + q[1], .33, INK) }
        for (q in intArrayOf(-1, 1)) vol(-1, 2.4, pPoly(listOf(a(4.0, -4.0), a(4.0 + q * 9, -3.0), a(4.0 + q * 6, 4.0))), VP(d = 1.5, inn = { stitch(4.0 + q * 8, -2.0, 4.0 + q * 5, 3.0, 4) }))
    }
    // 前手：往前伸
    if (!o.arm2) {
        ctx.save(); ctx.translate(-2.0, 6.0); ctx.rotate(.1 - st * .05 - (if (e) .12 else 0.0))
        vol(pj, 3.6, { k -> k.moveTo(-5.0, -5.0); k.quadraticCurveTo(6.0, -7.0, 16 + reach, -6.0); k.lineTo(18 + reach, 6.0); k.quadraticCurveTo(8.0, 6.5, -4.0, 5.0); k.closePath() }, VP(d = 3.0, mat = 1, inn = {
            ctx.fillStyle = o.pc; ctx.fillRect(13 + reach, -8.0, 3.2, 16.0); ctx.seg(12.6 + reach, -7.0, 12.9 + reach, 7.0, seam, .8); for (x in doubleArrayOf(1.0, 5.0, 9.0)) { ctx.beginPath(); ctx.moveTo(x, -6.0); ctx.quadraticCurveTo(x + 2.4, 0.0, x - .6, 5.0); ctx.strokePath(ctx.path, rgba(0x46145A, .22), 1.1) }
        })); hand(22 + reach, 0.0, .08, sk); ctx.restore()
    }
    // 頭
    ctx.save(); ctx.translate(0.0, if (e) ch * 1.6 else 0.0); ctx.rotate(if (e) ch * .07 else 0.0)
    vol(sk, 3.6, pEll(-17.0, -9.0, 5.0, 6.6, -.15), VP(d = 2.0)); ell(-16.6, -8.6, 2.4, 3.8, mix(sk, rgb(0xC04A8A), .4)); arc(-16.2, -8.4, 2.6, 2.2, 4.6, dark, .8)
    vol(sk, 4.4, { k -> k.moveTo(-18.0, -13.0); k.bezierCurveTo(-19.0, -37.0, 20.0, -37.0, 20.0, -13.0); k.bezierCurveTo(20.5, -7.0, 21.0, -3.0, 16.0, 2.0); k.bezierCurveTo(9.0, 8.0, -9.0, 8.0, -14.0, 1.0); k.bezierCurveTo(-17.0, -3.0, -18.0, -8.0, -18.0, -13.0) }, VP(d = 5.0, inn = {
        for (p in listOf(a(-11.0, -6.0, .9), a(-13.5, -9.0, .6), a(-9.0, 2.5, .7), a(17.0, -18.0, .8), a(3.0, -24.0, .7), a(14.0, 1.0, .6))) circ(p[0], p[1], p[2], mix(sk, rgb(0x5A3A8A), .34)) // 雀斑
        ctx.beginPath(); ctx.moveTo(-15.0, 1.0); ctx.quadraticCurveTo(2.0, 9.0, 17.0, 0.0); ctx.strokePath(ctx.path, rgba(0x3C1464, .2), 3.0)
    }))
    kiss(-8.0, -1.0, 3.0); kiss(17.0, -1.5, 1.9)
    fun shut(x: Double, y: Double, w: Double) {
        ctx.beginPath(); ctx.arc(x, y + .6, w, 0.0, TAU); ctx.fillPath(ctx.path, rgba(0x5A328C, .24), 1.4); arc(x, y - 1.6, w, .25, PI - .25, INK, 2.2)
        for (i in -2..2) { val q = PI / 2 + i * .48; ctx.seg(x + cos(q) * w, y - 1.6 + sin(q) * w, x + cos(q) * (w + 2.1), y - 1.6 + sin(q) * (w + 1.8), INK, .95) }; arc(x, y + 2.0, w * .8, .7, PI - .7, dark, .8)
    }
    fun open(x: Double, y: Double, w: Double, lid: Double = 0.0) {
        ctx.beginPath(); ctx.ellipse(x, y + 1.6, w + 1.6, w + 1.4, 0.0, 0.0, TAU); ctx.fillPath(ctx.path, rgba(0x5A328C, .4), 1.3); circ(x, y, w, rgb(0xFFFBE8), 2.4)
        for (i in 0..3) { val q = 2.3 + i * .55; ctx.seg(x + cos(q) * w * .95, y + sin(q) * w * .95, x + cos(q) * w * .66, y + sin(q + .2) * w * .66, rgba(0xE0506A, .5), .5) } // 血絲
        val ix = x + 1.4; val iy = y + .7; val r = w * .6; ctx.beginPath(); ctx.arc(ix, iy, r, 0.0, TAU); ctx.fillPath(ctx.path, Grad(ix, iy + r * .3, 0.0, 0.0, r * 1.1).addColorStop(0.0, mix(o.iris, rgb(0xFFFFD0), .6)).addColorStop(.6, o.iris).addColorStop(1.0, mix(o.iris, INK, .5)))
        for (i in 0 until 12) { val q = i * TAU / 12; ctx.seg(ix + cos(q) * r * .5, iy + sin(q) * r * .5, ix + cos(q) * r * .88, iy + sin(q) * r * .88, if (i % 2 > 0) rgba(0xFFFFFF, .35) else rgba(0x2D1B3D, .26), .5) }
        circ(ix + .2, iy, w * .3, rgb(0x1A0E26)); circ(x + .2, y - 1.0, w * .2, -1); circ(ix + 1.3, iy + 1.5, w * .1, rgba(0xFFFFFF, .9))
        if (lid > 0) { ctx.save(); ctx.beginPath(); ctx.arc(x, y, w, 0.0, TAU); ctx.clip(); ctx.fillStyle = Grad(0.0, y - w, 0.0, y - w + w * 2 * lid).addColorStop(0.0, mix(sk, -1, .16)).addColorStop(1.0, mix(sk, rgb(0x5A328C), .3)); ctx.fillRect(x - w, y - w, w * 2, w * 2 * lid); ctx.restore(); val ly = y - w + w * 2 * lid; ctx.seg(x - w, ly, x + w, ly, INK, 2.1); for (i in 0..2) ctx.seg(x + w * (.35 + i * .3), ly, x + w * (.6 + i * .34), ly - 1.9 + i * .5, INK, .9) }
    }
    when (o.eyes) { "shut" -> { shut(-1.0, -13.0, 5.2); shut(12.0, -13.0, 4.4) }; "awake" -> { open(-1.5, -12.0, 6.8); open(12.5, -12.0, 5.8) }; else -> { shut(-1.0, -13.0, 5.2); open(12.0, -12.0, 5.2, if (e) .3 else .46) } }
    arc(7.5, -7.0, 1.8, .3, 2.6, dark, 1.7); circ(8.4, -7.4, .8, rgba(0xFFFFFF, .55)) // 鼻子
    val mo = if (e) 2 + ch * 4.6 else 2.6 + st * .5; ell(8.0, .6, 5.6, mo, INK); ell(8.0, 1.0, 4.5, max(.6, mo - 1.2), rgb(0x8F2F55)); if (mo > 3) ell(8.0, mo - .6, 2.9, 1.4, rgb(0xFF8FA8))
    ctx.fillStyle = rgb(0xFFFDF0); ctx.fillRect(4.8, .8 - mo, 2.8, 2.5); ctx.fillRect(9.6, -1.2 + mo, 2.4, 2.0); ctx.fillStyle = rgba(0x8A7FC8, .5); ctx.fillRect(4.8, 2.6 - mo, 2.8, .7)
    if (!e && !o.dry) dewdrop(3.6, 6 + st) // 口水
    line(listOf(a(-14.0, -18.0), a(-9.0, -22.0)), dark, 1.5); for (i in 0..2) ctx.seg(-14.4 + i * 1.9, -20.4 - i * 1.3, -12.4 + i * 1.9, -17.4 - i * 1.3, dark, 1.1)
    if (o.cap == 0 && !o.noHair) hair(o.hair ?: "tuft", o.hc)
    o.top?.invoke(st)
    if (o.cap != 0) { if (o.hair != null) { ctx.save(); ctx.beginPath(); ctx.rect(-40.0, -22.0, 80.0, 40.0); ctx.clip(); hair(o.hair, o.hc); ctx.restore() }; nightcap(o.cap, st) }
    ctx.restore()
    if (e) for (i in 0..2) { val q = (t / F_LOOP * 2 + i / 3.0) % 1; ctx.globalAlpha = 1 - q; leaf(22 + q * 12, 2 - sin(q * 3) * 12 + i * 3, 7.0, 3.0, i + q * 3, LEAF, 0.0); ctx.globalAlpha = 1.0 }
}

fun Art.rawFoe(k: String, t: Double, eat: Boolean) {
    eating = eat; ctx.save(); ground(0.0, 29.0, 19.0, 4.4); ctx.rotate(sin(t * 3.5) * .06); ctx.translate(0.0, -abs(sin(t * 7)) * 2)
    when (k) {
        "cap" -> fo_cap(t); "mini" -> fo_mini(t); "slipper" -> fo_slipper(t, eat); "blanket" -> fo_blanket(t, eat); "pillow" -> fo_pillow(t, eat); "twins" -> fo_twins(t, eat); "bubble" -> fo_bubble(t, eat); "clock" -> fo_clock(t, eat); "tramp" -> fo_tramp(t, eat)
        "umbrella", "umbrella0" -> fo_umbrella(t, k, eat); "cloud" -> fo_cloud(t, eat); "snore" -> fo_snore(t, eat); "milk" -> fo_milk(t, eat); "ghost" -> fo_ghost(t, eat); "music" -> fo_music(t, eat); "bed" -> fo_bed(t, eat); "duke" -> fo_duke(t, eat); "boss" -> fo_boss(t, eat)
    }
    ctx.restore()
}
