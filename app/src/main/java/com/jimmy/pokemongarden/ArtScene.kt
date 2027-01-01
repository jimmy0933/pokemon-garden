package com.jimmy.pokemongarden

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin



/** 夢境門裡面的漩渦；石門本身是立體圖。 */
fun Art.portalGlow(t: Double, on: Boolean) {
    if (on) ell(0.0, -4.0, 36.0, 47.0, rgba(0xFFE08A, 0.35))
    ctx.save(); ctx.beginPath(); ctx.ellipse(0.0, -2.5, 20.5, 32.0, 0.0, 0.0, TAU); ctx.clip()
    ctx.fillStyle = Grad(0.0, -2.5, 0.0, 0.0, 32.0).addColorStop(0.0, rgb(0xC9A6FF)).addColorStop(0.3, rgb(0x6A3FC0)).addColorStop(1.0, rgb(0x170B38)); ctx.fillRect(-30.0, -40.0, 60.0, 80.0)
    ctx.translate(0.0, -2.5); ctx.scale(1.0, 1.56)
    for (i in 0..3) { ctx.save(); ctx.rotate(-t * 1.3 + i * TAU / 4); for (j in 0..26) { val u = j / 26.0; val r = 2 + u * 20; ctx.globalAlpha = (1 - u) * .34; ctx.beginPath(); ctx.arc(cos(u * 3.4) * r, sin(u * 3.4) * r, 1.2 + u * 3.6, 0.0, TAU); ctx.fillPath(ctx.path, if (i % 2 > 0) rgb(0xFF9AD0) else rgb(0x8FB4FF), 1.6) }; ctx.restore() }
    ctx.globalAlpha = 1.0; ctx.beginPath(); ctx.arc(0.0, 0.0, 4.0, 0.0, TAU); ctx.fillPath(ctx.path, rgb(0xFFF6D0), 3.0); ctx.restore()
}
// 定位圖示：攻擊＝劍、控制＝雪花、防守＝盾、突破＝向上箭頭、輔助＝加號、頭目＝皇冠

fun Art.roleIcon(r: String, x: Double, y: Double, s: Double) {
    at(x, y, s) {
        skin("disc", -12.5, -12.5, 25.0, 25.0, ROLES.getValue(r).c)
        fun L(p: List<DoubleArray>, w: Double = 2.8) {
            line(p, INK, or(w) { 2.8 })
        }
        if ((r == "atk" || r == "zatk")) {
            L(listOf(a(-5.0, 5.0), a(5.0, -5.0)), 3.4)
            L(listOf(a(-6.0, 0.0), a(0.0, 6.0)))
        } else if (r == "ctrl") {
            a(0.0, 1.0, 2.0).each { i ->
                val c = cos(i * PI / 3.0) * 6.5
                val d = sin(i * PI / 3.0) * 6.5
                L(listOf(a(-c, -d), a(c.toDouble(), d)), 2.5)
            }
        } else if ((r == "def" || r == "zdef")) poly(listOf(a(-5.5, -5.5), a(5.5, -5.5), a(5.5, 1.0), a(0.0, 7.0), a(-5.5, 1.0)), INK)
        else if (r == "zjmp") {
            L(listOf(a(-5.0, 0.0), a(0.0, -5.5), a(5.0, 0.0)))
            L(listOf(a(0.0, -5.0), a(0.0, 6.0)))
        } else if (r == "zbig") {
            poly(listOf(a(-6.5, 5.0), a(-6.5, -4.0), a(-3.0, 0.0), a(0.0, -6.0), a(3.0, 0.0), a(6.5, -4.0), a(6.5, 5.0)), INK)
        } else {
            L(listOf(a(-5.5, 0.0), a(5.5, 0.0)), 3.4)
            L(listOf(a(0.0, -5.5), a(0.0, 5.5)), 3.4)
        }
    }
}

/** 場邊道具的立體圖。 */
fun Art.prop(n: String) = icon("p_$n", 1.0)
