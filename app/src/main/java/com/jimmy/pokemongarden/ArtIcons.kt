package com.jimmy.pokemongarden

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** 介面小圖示，參數是大小。 */
class Icons(private val A: Art) {
    val dew: (Double) -> Unit = { s -> A.at(0.0, 0.0, s) { A.still("dew", a(-13.0, -17.0, 26.0, 34.0)) { dew(0.0, 0.0, 1.0) } } }
    val fruit: (Double) -> Unit = { s -> A.at(0.0, 1.0, s * 1.25) { A.still("fruit", a(-15.0, -18.0, 30.0, 32.0)) { fruit(0.0, 0.0, 1.0) } } }
    val gear: (Double) -> Unit = { s -> A.at(0.0, 0.0, s) { with(A) { for (i in 0..7) { ctx.save(); ctx.rotate(i * PI / 4); box(-2.8, -13.0, 5.6, 7.0, 2.0, INK); ctx.restore() }; circ(0.0, 0.0, 9.0, INK); circ(0.0, 0.0, 3.8, CREAM) } } }
    val pause: (Double) -> Unit = { A.box(-7.0, -9.0, 5.0, 18.0, 2.0, INK); A.box(2.0, -9.0, 5.0, 18.0, 2.0, INK) }
    val back: (Double) -> Unit = { A.line(listOf(a(5.0, -9.0), a(-5.0, 0.0), a(5.0, 9.0)), INK, 5.0) }
    val lock: (Double) -> Unit = { A.arc(0.0, -4.0, 7.0, PI, TAU, INK, 4.0); A.box(-10.0, -4.0, 20.0, 15.0, 4.0, INK); A.circ(0.0, 3.0, 2.4, BUTTER) }
}

/** 香味圖示。 */
fun Art.flavorIcon(f: String, x: Double, y: Double, s: Double) = at(x, y, s) {
    still("fl$f", a(-18.0, -18.0, 36.0, 36.0)) {
        when (f) {
            "sweet" -> {
                for (i in 0..4) { val q = i * TAU / 5 - 1.57; circ(cos(q) * 7, sin(q) * 7, 6.4, dk(rgb(0xFF9FC0))) }
                for (i in 0..4) { val q = i * TAU / 5 - 1.57; circ(cos(q) * 7, sin(q) * 7, 4.9, rgb(0xFF9FC0)); ctx.seg(cos(q) * 4, sin(q) * 4, cos(q) * 9, sin(q) * 9, rgba(0xC0306A, .35), .9) }
                circ(0.0, 0.0, 4.0, rgb(0xC9821F)); circ(0.0, 0.0, 3.3, BUTTER)
            }
            "cold" -> { leaf(-1.0, 9.0, 20.0, 9.0, -1.95, rgb(0x8FE3CB)); leaf(1.0, 9.0, 18.0, 8.0, -1.05, rgb(0x6FCFE8)) }
            "salty" -> listOf(a(-6.0, -2.1), a(0.0, -1.57), a(6.0, -1.04)).eachI { q, i -> leaf(q[0] * .5, 11.0, if (i == 1.0) 23.0 else 18.0, 5.0, q[1], rgb(if (i == 1.0) 0xB9D84F else 0x94BF45), 0.0) }
            "sour" -> lemon(0.0, 0.0, 1.0, -.5)
        }
    }
}
