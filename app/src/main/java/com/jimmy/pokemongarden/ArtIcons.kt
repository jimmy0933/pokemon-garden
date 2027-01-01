package com.jimmy.pokemongarden

/** 介面小圖示（立體圖），參數是大小。 */
class Icons(private val A: Art) {
    private fun of(n: String, k: Double): (Double) -> Unit = { s -> A.icon("i_$n", s * k) }
    val dew = of("dew", 1.0); val fruit = of("fruit", 1.1); val gear = of("gear", .84); val pause = of("pause", .9); val back = of("back", .92); val lock = of("lock", 1.0)
}

/** 香味圖示。 */
fun Art.flavorIcon(f: String, x: Double, y: Double, s: Double) = at(x, y, s) { icon("i_fl$f", 1.06) }
