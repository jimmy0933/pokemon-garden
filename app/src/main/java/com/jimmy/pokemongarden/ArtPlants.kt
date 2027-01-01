package com.jimmy.pokemongarden

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin


fun Art.lampion(x: Double, y: Double, s: Double, c: Int, t: Double) {
    at(x, y, s) {
        vol(c, 4.5 / max(0.7, s), { k ->
            k.moveTo(0.0, -20.0)
            k.bezierCurveTo(26.0, -18.0, 26.0, 8.0, 0.0, 22.0)
            k.bezierCurveTo(-26.0, 8.0, -26.0, -18.0, 0.0, -20.0)
        }, VP(d = 5.0, inn = {
            ctx.globalAlpha = 0.5 + sin(t * 5.2) * 0.15
            ell(0.0, 2.0, 13.0, 14.0, rgb(0xFFE79A))
            ctx.globalAlpha = 0.55
            a(-10.0, 10.0).each { a ->
                ctx.beginPath()
                ctx.moveTo(0.0, -20.0)
                ctx.quadraticCurveTo(a * 2.0, 0.0, 0.0, 22.0)
                ctx.strokeStyle = rgb(0xC9501F)
                ctx.lineWidth = 2.0
                ctx.stroke()
            }
            ctx.globalAlpha = 1.0
        }))
        poly(listOf(a(-9.0, -18.0), a(-3.0, -17.0), a(0.0, -25.0), a(3.0, -17.0), a(9.0, -18.0), a(0.0, -12.0)), LEAF2, 3.0)
    }
}

// 鈴蘭

fun Art.tw_lily(t: Double, L: Double, m: Boolean, sw: Double, o: TO) {
    curve(a(-4.0, 26.0, -34.0, 14.0, -30.0, -42.0, 0.0, -23.0), STEM, 4.0)
    leaf(0.0, 25.0, 30.0, 10.0, -0.35, LEAF)
    leaf(-2.0, 25.0, 27.0, 10.0, -2.75, LEAF2)
    if (L > 1.0) {
        bell(-25.0, -4.0 + sw, 0.42, rgb(0xFFFFFF), 0.15)
    }
    if (L > 2.0) {
        bell(-19.0, -27.0 + sw, 0.36, rgb(0xFFFFFF), 0.3)
    }
    bell(1.0, -4.0, 1.08, rgb(0xFFFDF6), sw * 0.04)
    circ(0.0, -24.0, 3.6, STEM, 4.0)
    shine(-9.0, -9.0, 2.4, 6.0, 0.35)
    if (L > 2.0) {
        a(-12.0, 0.0, 12.0).each { a -> circ(1.0 + a, 11.0, 2.4, gold, 2.4) }
    }
    if (L > 1.0) flower(15.0, -19.0, 0.95, rgb(0xFFC2D6))
    face(1.0, -2.0, 0.95, m)
}
// 荷葉婆婆

fun Art.tw_lotus(t: Double, L: Double, m: Boolean, sw: Double, o: TO) {
    line(listOf(a(0.0, 24.0), a(0.0, -20.0)), INK, 8.0)
    line(listOf(a(0.0, 24.0), a(0.0, -20.0)), STEM, 4.0)
    leaf(3.0, 25.0, 24.0, 8.0, -0.15, LEAF2)
    leaf(-3.0, 25.0, 24.0, 8.0, PI + 0.15, LEAF2)
    listOf(a(-13.0, 10.0, -0.55), a(13.0, 10.0, 0.55)).each { p ->
        ctx.save()
        ctx.translate(p[0], p[1])
        ctx.rotate(p[2])
        vol(rgb(0xF28AB0), 4.0, { k2 ->
            k2.moveTo(0.0, -20.0)
            k2.bezierCurveTo(13.0, -8.0, 10.0, 12.0, 0.0, 14.0)
            k2.bezierCurveTo(-10.0, 12.0, -13.0, -8.0, 0.0, -20.0)
        }, VP(d = 3.0))
        ctx.restore()
    }
    vol(rgb(0xFFC6DA), 5.0, { k2 ->
        k2.moveTo(0.0, -17.0)
        k2.bezierCurveTo(24.0, -4.0, 22.0, 24.0, 0.0, 25.0)
        k2.bezierCurveTo(-22.0, 24.0, -24.0, -4.0, 0.0, -17.0)
    }, VP(d = 5.0))
    vol((if (L > 2.0) rgb(0x8FD06A) else LEAF), 5.0, { k2 ->
        k2.moveTo(-31.0, -17.0)
        k2.bezierCurveTo(-26.0, -36.0, 26.0, -36.0, 31.0, -17.0)
        k2.quadraticCurveTo(24.0, -10.0, 16.0, -15.0)
        k2.quadraticCurveTo(8.0, -9.0, 0.0, -14.0)
        k2.quadraticCurveTo(-8.0, -9.0, -16.0, -15.0)
        k2.quadraticCurveTo(-24.0, -10.0, -31.0, -17.0)
    }, VP(d = 5.0, inn = {
        a(-22.0, -11.0, 0.0, 11.0, 22.0).each { a -> line(listOf(a(0.0, -32.0), a(a, -10.0)), rgba(0x1E5032, 0.3), 1.8) }
        if (L > 2.0) {
            line(listOf(a(-31.0, -17.0), a(-16.0, -14.0), a(0.0, -13.0), a(16.0, -14.0), a(31.0, -17.0)), gold, 3.0)
        }
    }))
    face(0.0, 6.0, 0.85, m)
    arc(-6.0, 6.0, 6.0, 0.0, TAU, rgb(0x8A5136), 2.0)
    arc(6.0, 6.0, 6.0, 0.0, TAU, rgb(0x8A5136), 2.0)
    if (L > 1.0) flower(-20.0, -26.0, 1.0, rgb(0xFFC2D6))
    for (i in rng(0.0, L)) dew(16.0 - i * 15.0, -38.0 + sin(t * 2.6 + i * 2.0) * 2.0, 0.62)
}
// 薄荷兄弟

fun Art.tw_mint(t: Double, L: Double, m: Boolean, sw: Double, o: TO) {
    line(listOf(a(0.0, 12.0), a(-9.0, 2.0)), INK, 8.0)
    line(listOf(a(0.0, 12.0), a(9.0, 2.0)), INK, 8.0)
    line(listOf(a(0.0, 12.0), a(-9.0, 2.0)), STEM, 4.0)
    line(listOf(a(0.0, 12.0), a(9.0, 2.0)), STEM, 4.0)
    fun ml(x: Double, y: Double, r: Double, c: Int) {
        ctx.save()
        ctx.translate(x, y)
        ctx.rotate(r)
        vol(c, 5.0, { q ->
            q.moveTo(0.0, 15.0)
            val P = listOf(a(9.0, 13.0), a(12.0, 8.0), a(16.0, 4.0), a(15.0, -2.0), a(15.0, -8.0), a(11.0, -12.0), a(8.0, -18.0), a(0.0, -24.0))
            P.eachI { p, i -> q.quadraticCurveTo(p[0] + (if (t(i % 2.0)) 2.5 else -0.5), p[1] + 3.0, p[0], p[1]) }
            P.take(7).reversed().eachI { p, i -> q.quadraticCurveTo(-p[0] - (if (t(i % 2.0)) 2.5 else -0.5), p[1] - 1.0, -p[0], p[1]) }
            q.quadraticCurveTo(-7.0, 15.0, 0.0, 15.0)
        }, VP(d = 4.0, inn = {
            line(listOf(a(0.0, 14.0), a(0.0, -20.0)), rgba(0x14645A, 0.28), 1.8)
            a(-10.0, 6.0).each { a ->
                line(listOf(a(0.0, a + 4.0), a(10.0, a - 3.0)), rgba(0x14645A, 0.22), 1.6)
                line(listOf(a(0.0, a + 4.0), a(-10.0, a - 3.0)), rgba(0x14645A, 0.22), 1.6)
            }
        }))
        ctx.restore()
    }
    if (L > 1.0) at(0.0, -20.0, 0.62) { ml(0.0, 0.0, sw * 0.06, rgb(0xC8F5E0)) }
    ml(14.0, -2.0, 0.42 + sw * 0.03, rgb(0x7FD9BD))
    ml(-14.0, -2.0, -0.42 - sw * 0.03, rgb(0xA5EAD0))
    pot((if (L > 2.0) gold else rgb(0x8FC7EE)), 15.0, 13.0)
    if (L > 2.0) {
        listOf(a(-29.0, -22.0), a(29.0, -22.0)).each { p ->
            for (i in rng(0.0, 3.0)) {
                val a = i * PI / 3.0 + 0.5
                line(listOf(a(p[0] + cos(a) * 6.0, p[1] + sin(a) * 6.0), a(p[0] - cos(a) * 6.0, p[1] - sin(a) * 6.0)), INK, 5.0)
            }
            for (i in rng(0.0, 3.0)) {
                val a = i * PI / 3.0 + 0.5
                line(listOf(a(p[0] + cos(a) * 6.0, p[1] + sin(a) * 6.0), a(p[0] - cos(a) * 6.0, p[1] - sin(a) * 6.0)), rgb(0xDFF6FF), 2.4)
            }
        }
    }
    face(-14.0, -2.0, 0.62, m)
    face(14.0, -3.0, 0.62, m)
}
// 狗尾草貓

fun Art.tw_foxtail(t: Double, L: Double, m: Boolean, sw: Double, o: TO) {
    val c = (if (L > 2.0) rgb(0xFFD35C) else rgb(0xDCEA84))
    val c2 = (if (L > 2.0) rgb(0xE8A52A) else rgb(0x93B548))
    line(listOf(a(0.0, 27.0), a(0.0, 8.0)), INK, 8.0)
    line(listOf(a(0.0, 27.0), a(0.0, 8.0)), STEM, 4.0)
    leaf(0.0, 25.0, 27.0, 7.0, -0.7, LEAF)
    leaf(0.0, 25.0, 27.0, 7.0, -2.45, LEAF2)
    if (L > 1.0) {
        curve(a(8.0, 22.0, 30.0, 18.0, 20.0, -2.0, 31.0, -12.0), c2, 7.0)
    }
    ctx.save()
    ctx.translate(0.0, 14.0)
    ctx.rotate(sw * 0.05)
    ctx.translate(0.0, -14.0)
    val N = 26.0
    fun R(i: Double, e: Double): DoubleArray {
        val a = i * TAU / N
        return a(cos(a) * (17.0 + e), -9.0 + sin(a) * (23.0 + e))
    }
    for (i in rng(0.0, N)) line(listOf(R(i, -4.0), R(i + 0.35, (if (t(m)) 11.0 else 8.0))), INK, 5.5)
    for (i in rng(0.0, N)) line(listOf(R(i, -4.0), R(i + 0.35, (if (t(m)) 10.0 else 7.0))), (if (t(i % 2.0)) c else c2), 2.8)
    listOf(a(-1.0, -0.35), a(1.0, 0.35)).each { p ->
        vol(c, 4.0, pPoly(listOf(a(p[0] * 5.0, -28.0), a(p[0] * 16.0, -22.0), a(p[0] * 15.0, -38.0))), VP(d = 2.0))
        poly(listOf(a(p[0] * 9.0, -28.0), a(p[0] * 13.5, -25.0), a(p[0] * 13.0, -33.0)), rgb(0xFFB3BD))
    }
    vol(c, 4.0, pEll(0.0, -9.0, 17.0, 22.0), VP(d = 5.0, inn = {
        for (i in rng(0.0, 14.0)) {
            val x = -14.0 + i * 11.0 % 29.0
            val y = -27.0 + i * 7.0 % 38.0
            line(listOf(a(x, y), a(x + 1.5, y - 4.0)), c2, 1.8)
        }
    }))
    face(0.0, -8.0, 0.95, m)
    a(-1.0, 1.0).each { a -> a(0.0, 1.0).each { i -> line(listOf(a(a * 11.0, -3.0 + i * 4.0), a(a * 20.0, -5.0 + i * 6.0)), INK, 1.4) } }
    ctx.restore()
    if (L > 1.0) {
        line(listOf(a(-10.0, 12.0), a(10.0, 12.0)), INK, 7.0)
        line(listOf(a(-10.0, 12.0), a(10.0, 12.0)), JAM, 3.6)
        circ(0.0, 15.0, 4.0, gold, 3.0)
    }
}
// 蒲公英

fun Art.tw_puff(t: Double, L: Double, m: Boolean, sw: Double, o: TO) {
    curve(a(0.0, 27.0, -4.0, 18.0, 3.0, 12.0, 0.0, 2.0), STEM, 4.0)
    listOf(a(-0.25, 27.0), a(-0.75, 20.0), a(PI + 0.25, 27.0), a(PI + 0.75, 20.0)).eachI { q, i -> leaf(0.0, 25.0, q[1], 6.0, q[0], (if (t(i % 2.0)) LEAF2 else LEAF)) }
    at(sw * 1.2, -11.0, 1.0 + (if (t(m)) 0.08 else 0.0) + (L - 1.0) * 0.05) {
        circ(0.0, 0.0, 27.0, rgba(0xFFFFFF, 0.4))
        for (q in rng(0.0, 2.0)) {
            for (i in rng(0.0, 22.0)) {
                val a = i * TAU / 22.0 + q * 0.14
                val r = (if (t(q)) 20.0 else 26.0)
                val x = cos(a) * r
                val y = sin(a) * r
                line(listOf(a(cos(a) * 10.0, sin(a) * 10.0), a(x, y)), (if (t(q)) rgb(0xE6EFE0) else rgb(0xC3D2C0)), 1.6)
                circ(x, y, 3.2, rgb(0x8FA39A))
                circ(x, y, 2.3, (if ((L > 2.0 && t(i % 2.0))) rgb(0xFFE08A) else (if ((L > 1.0 && i % 3.0 == 0.0)) rgb(0xFFD3E2) else rgb(0xFFFFFF))))
            }
        }
        vol(rgb(0xFFFDF0), 4.0, pCirc(0.0, 0.0, 14.5), VP(d = 4.0))
        face(0.0, 0.0, 0.88, m)
    }
    if (L > 1.0) {
        for (i in rng(0.0, L)) {
            var q = (t / T_LOOP + i / L) % 1.0
            val x = 14.0 + q * 24.0
            val y = -26.0 - q * 20.0 + i * 5.0
            ctx.globalAlpha = sin(q * PI)
            line(listOf(a(x, y), a(x - 3.0, y + 7.0)), INK, 1.6)
            star(x, y, 4.0, rgb(0xFFFFFF), 2.0)
            ctx.globalAlpha = 1.0
        }
    }
    if (L > 2.0) {
        a(-14.0, -5.0, 5.0, 14.0).eachI { a, i -> flower(a, -36.0 - (if (t(i % 3.0)) 3.0 else 0.0), 0.72, (if (t(i % 2.0)) rgb(0xFFC2D6) else BUTTER)) }
    }
}
// 繡球花

fun Art.tw_hydra(t: Double, L: Double, m: Boolean, sw: Double, o: TO) {
    leaf(4.0, 20.0, 30.0, 13.0, -0.1, LEAF)
    leaf(-4.0, 20.0, 30.0, 13.0, PI + 0.1, LEAF2)
    if (L > 2.0) pot(gold, 15.0, 15.0)
    else {
        vol(STEM, 4.0, pBox(-5.0, 12.0, 10.0, 15.0, 4.0), VP(d = 2.0))
    }
    val F = (if (L > 2.0) listOf(rgb(0xF7A8C4), rgb(0xC9A6F5), rgb(0xFFD3E2), rgb(0x9FC0FF)) else (if (L > 1.0) listOf(rgb(0xB79BF2), rgb(0xD9B8FB), rgb(0xF7B6D6), rgb(0xA5B8FA)) else listOf(rgb(0x8FB4F7), rgb(0xAAC8FF), rgb(0xA59BF0), rgb(0xC4D6FF))))
    val P = mutableListOf<DoubleArray>()
    for (i in rng(0.0, 15.0)) {
        val a = i * TAU / 15.0
        P.push(a(cos(a) * 21.0, -7.0 + sin(a) * 18.0))
    }
    for (i in rng(0.0, 9.0)) {
        val a = i * TAU / 9.0 + 0.3
        P.push(a(cos(a) * 12.0, -8.0 + sin(a) * 11.0))
    }
    P.each { p -> circ(p[0], p[1], 9.0, INK) }
    P.eachI { p, i ->
        at(p[0], p[1], 1.0) {
            ctx.rotate(i)
            for (j in rng(0.0, 4.0)) {
                val a = j * PI / 2.0
                ell(cos(a) * 3.6, sin(a) * 3.6, 3.7, 3.2, F[(i + shr(j, 1.0)) % 4.0], 0.0, a)
            }
            circ(0.0, 0.0, 1.4, rgb(0xFFF8D0))
        }
    }
    ctx.globalAlpha = 0.16
    ell(3.0, 5.0, 22.0, 9.0, rgb(0x3A1A5A))
    ctx.globalAlpha = 1.0
    circ(0.0, -5.0, 14.5, rgba(0xFFFFFF, 0.62))
    face(0.0, -6.0, 1.02, m)
    if (t(m)) circ(0.0, -27.0, 5.0, rgb(0xFFFFFF), 3.0)
    if (L > 1.0) {
        leaf(-2.0, -26.0, 13.0, 6.0, -2.2, LEAF)
        leaf(2.0, -26.0, 13.0, 6.0, -0.9, LEAF2)
    }
}
// 檸檬小樹

fun Art.tw_lemon(t: Double, L: Double, m: Boolean, sw: Double, o: TO) {
    vol(rgb(0xA8703F), 4.0, pBox(-4.0, 2.0, 8.0, 16.0, 2.0), VP(d = 2.0))
    pot((if (L > 2.0) gold else rgb(0xE0855A)), 15.0, 14.0)
    val B = listOf(a(-14.0, -5.0, 13.0), a(14.0, -5.0, 13.0), a(-9.0, -20.0, 13.0), a(9.0, -20.0, 13.0), a(0.0, -8.0, 15.0))
    B.each { q -> circ(q[0], q[1], q[2] + 2.5, INK) }
    B.eachI { q, i -> circ(q[0], q[1], q[2], listOf(rgb(0x5FB35A), rgb(0x4FA353), rgb(0x7CC96A), rgb(0x6CBD60), rgb(0x6CBD60))[i]) }
    arc(-9.0, -20.0, 9.0, 3.4, 4.8, rgb(0xB5EA9A), 3.0)
    arc(9.0, -20.0, 9.0, 4.4, 5.6, rgb(0xA5E08C), 2.5)
    lemon(-20.0, 3.0 + sw, 0.72, 0.5)
    lemon(20.0, 3.0 - sw, 0.72, -0.5)
    lemon(-15.0, -27.0, 0.6, -0.6)
    if (L > 1.0) {
        lemon(16.0, -26.0, 0.66, 0.6)
        flower(0.0, -31.0, 0.9, rgb(0xFFFFFF))
        flower(-25.0, -10.0, 0.75, rgb(0xFFFFFF))
    }
    if (L > 2.0) {
        flower(25.0, -11.0, 0.8, rgb(0xFFFFFF))
        lemon(0.0, -38.0, 0.6, 1.4)
    }
    face(0.0, -9.0, 0.98, m)
}
// 燈籠草

fun Art.tw_lantern(t: Double, L: Double, m: Boolean, sw: Double, o: TO) {
    glow(0.0, 0.0, 42.0, rgba(0xFFC45A, .62 + sin(t * 5.2) * .12))
    leaf(0.0, 26.0, 28.0, 9.0, -0.3, LEAF)
    leaf(0.0, 26.0, 28.0, 9.0, PI + 0.3, LEAF2)
    curve(a(14.0, 26.0, 34.0, 2.0, 22.0, -44.0, 0.0, -25.0), STEM, 4.0)
    if (L > 1.0) lampion(-25.0, 2.0 + sw * 1.5, 0.46, rgb(0xFFB04A), t)
    if (L > 2.0) lampion(27.0, -4.0 - sw * 1.5, 0.46, rgb(0xFF7F5A), t)
    lampion(0.0, 0.0, 1.06, (if (L > 2.0) rgb(0xFF8A3C) else rgb(0xFF9D4A)), t)
    if (L > 2.0) star(0.0, -31.0, 6.0, gold, 3.0)
    face(0.0, 0.0, 1.0, m)
}
// 牽牛花號手

fun Art.tw_morning(t: Double, L: Double, m: Boolean, sw: Double, o: TO) {
    curve(a(0.0, 27.0, -20.0, 22.0, 24.0, 14.0, 6.0, 2.0), STEM, 4.0)
    leaf(-2.0, 25.0, 26.0, 11.0, PI + 0.3, LEAF2)
    leaf(2.0, 25.0, 26.0, 11.0, -0.3, LEAF)
    val c = (if (L > 2.0) rgb(0xE0559A) else (if (L > 1.0) rgb(0x7A62E0) else rgb(0x5F8DF0)))
    val c2 = (if (L > 2.0) rgb(0xFFB0D4) else (if (L > 1.0) rgb(0xC3B4FF) else rgb(0xBCD4FF)))
    val s = (if (t(m)) 1.1 else 1.0)
    if (L > 1.0) {
        at(-24.0, 2.0, 0.42) {
            vol(c, 7.0, pCirc(0.0, 0.0, 18.0), VP(d = 4.0))
            star(0.0, 0.0, 13.0, rgb(0xFFFFFF))
        }
    }
    if (L > 2.0) {
        at(25.0, -24.0, 0.42) {
            vol(BUTTER, 7.0, pCirc(0.0, 0.0, 18.0), VP(d = 4.0))
            star(0.0, 0.0, 13.0, rgb(0xFFFFFF))
        }
    }
    vol(rgb(0xE9E4C8), 4.0, { k2 ->
        k2.moveTo(-9.0, 0.0)
        k2.quadraticCurveTo(-3.0, 14.0, 4.0, 20.0)
        k2.quadraticCurveTo(11.0, 14.0, 10.0, 0.0)
    }, VP(d = 3.0))
    at(0.0, -9.0, s) {
        vol(c, 5.0, { k2 ->
            for (i in rng(0.0, 50.0 + 1.0)) {
                val a = i * TAU / 50.0 - 1.57
                val r = 23.0 + cos(a * 5.0 + 1.57 * 5.0) * 1.8
                k2.lineTo(cos(a) * r, sin(a) * r * 0.95)
            }
            k2.closePath()
        }, VP(d = 5.0, inn = {
            for (i in rng(0.0, 5.0)) {
                val a = i * TAU / 5.0 - 1.57
                poly(listOf(a(0.0, 0.0), a(cos(a - 0.16) * 26.0, sin(a - 0.16) * 26.0), a(cos(a + 0.16) * 26.0, sin(a + 0.16) * 26.0)), c2)
            }
            circ(0.0, 0.0, 14.5, rgb(0xFFFBE6))
        }))
        face(0.0, -1.0, 0.9, m)
    }
}
// 薰衣草姊姊

fun Art.tw_lavender(t: Double, L: Double, m: Boolean, sw: Double, o: TO) {
    val c = (if (L > 2.0) listOf(rgb(0xC58CF5), rgb(0xA56BE0)) else listOf(rgb(0xA98CF0), rgb(0x8468D6)))
    fun spike(x: Double, y: Double, r: Double, s: Double, n: Double) {
        ctx.save()
        ctx.translate(x, y)
        ctx.rotate(r)
        ctx.scale(s, s)
        line(listOf(a(0.0, 12.0), a(0.0, -20.0)), INK, 7.0)
        line(listOf(a(0.0, 12.0), a(0.0, -20.0)), STEM, 3.4)
        val P = mutableListOf<DoubleArray>()
        for (i in rng(0.0, n)) {
            val w = (if (i == n - 1.0) 0.0 else 7.0 + sin(i / (n - 1.0) * 3.0) * 3.0)
            P.push(a(-w, -i * 7.0), a(w, -i * 7.0), a(0.0, -i * 7.0 - 2.0))
        }
        P.each { p -> circ(p[0], p[1], 7.4, INK) }
        P.eachI { p, i -> circ(p[0], p[1], 5.4, c[i % 2.0]) }
        ctx.restore()
    }
    a(-0.5, -0.95, PI + 0.5, PI + 0.95).eachI { a, i -> leaf(0.0, 25.0, 24.0, 4.5, a, (if (t(i % 2.0)) rgb(0x7FB08A) else rgb(0x93C49A)), 0.0) }
    spike(-17.0, 4.0, -0.38 + sw * 0.03, 0.72, 4.0)
    spike(17.0, 4.0, 0.38 - sw * 0.03, 0.72, 4.0)
    if (L > 1.0) {
        spike(-9.0, -8.0, -0.18, 0.7, 5.0)
        spike(9.0, -8.0, 0.18, 0.7, 5.0)
    }
    val P = mutableListOf<DoubleArray>()
    for (i in rng(0.0, 5.0)) {
        val w = a(15.0, 16.0, 14.0, 10.0, 4.0)[i]
        P.push(a(-w, 10.0 - i * 9.0), a(w, 10.0 - i * 9.0))
        if (i > 2.0) P.push(a(0.0, 8.0 - i * 9.0))
    }
    P.each { p -> circ(p[0], p[1], 10.0, INK) }
    P.eachI { p, i -> circ(p[0], p[1], 7.8, c[i % 2.0]) }
    circ(0.0, 1.0, 15.0, rgb(0xC9B6FA))
    face(0.0, 0.0, 0.95, m)
    line(listOf(a(-12.0, 18.0), a(12.0, 18.0)), INK, 8.0)
    line(listOf(a(-12.0, 18.0), a(12.0, 18.0)), (if (L > 2.0) gold else rgb(0xFFC2D6)), 4.6)
    poly(listOf(a(0.0, 18.0), a(-9.0, 13.0), a(-9.0, 24.0)), (if (L > 2.0) gold else rgb(0xFFC2D6)), 3.0)
    poly(listOf(a(0.0, 18.0), a(9.0, 13.0), a(9.0, 24.0)), (if (L > 2.0) gold else rgb(0xFFC2D6)), 3.0)
}
// 竹子道長

fun Art.tw_bamboo(t: Double, L: Double, m: Boolean, sw: Double, o: TO) {
    leaf(-12.0, 10.0, 24.0, 6.0, PI + 0.5, LEAF)
    leaf(12.0, 10.0, 24.0, 6.0, -0.5, LEAF2)
    if (L > 1.0) {
        line(listOf(a(24.0, 26.0), a(30.0, -24.0)), INK, 7.0)
        line(listOf(a(24.0, 26.0), a(30.0, -24.0)), rgb(0xC58A52), 3.0)
    }
    vol(rgb(0xA5D468), 5.0, pBox(-14.0, -24.0, 28.0, 51.0, 6.0), VP(d = 5.0, inn = {
        ctx.fillStyle = rgba(0xFFFFFF, 0.25)
        ctx.fillRect(-9.0, -24.0, 4.0, 52.0)
    }))
    listOf(a(-9.0), a(13.0)).each { y ->
        line(listOf(a(-14.0, y[0]), a(14.0, y[0])), INK, 7.0)
        line(listOf(a(-14.0, y[0]), a(14.0, y[0])), rgb(0xC9EA8F), 3.4)
    }
    face(0.0, 0.0, 0.85, m)
    if (L > 2.0) {
        shape(rgb(0xFFFFFF), 3.0) { q ->
            q.moveTo(-6.0, 9.0)
            q.quadraticCurveTo(0.0, 6.0, 6.0, 9.0)
            q.quadraticCurveTo(5.0, 20.0, 0.0, 25.0)
            q.quadraticCurveTo(-5.0, 20.0, -6.0, 9.0)
        }
        arc(0.0, 6.4, 2.4, 0.25, 2.9, INK, 1.8)
    }
    a(-7.0, 7.0).each { a ->
        line(listOf(a(a - 4.0, -8.0 + (if (a < 0.0) -1.0 else 1.0)), a(a + 4.0, -8.0 + (if (a < 0.0) 1.0 else -1.0))), INK, 2.4)
    }
    if (L > 1.0) {
        vol((if (L > 2.0) gold else rgb(0xE6C07A)), 4.5, { q ->
            q.moveTo(-27.0, -15.0)
            q.quadraticCurveTo(-8.0, -26.0, 0.0, -38.0)
            q.quadraticCurveTo(8.0, -26.0, 27.0, -15.0)
            q.quadraticCurveTo(0.0, -9.0, -27.0, -15.0)
        }, VP(d = 5.0, inn = {
            a(-14.0, -5.0, 5.0, 14.0).each { a -> line(listOf(a(0.0, -38.0), a(a * 1.6, -10.0)), rgba(0x784614, 0.35), 1.8) }
        }))
    } else {
        leaf(2.0, -24.0, 20.0, 6.0, -1.1, LEAF)
        leaf(-2.0, -24.0, 18.0, 6.0, -2.2, LEAF2)
    }
}
// 雪絨花公主

fun Art.tw_edel(t: Double, L: Double, m: Boolean, sw: Double, o: TO) {
    line(listOf(a(0.0, 26.0), a(0.0, 6.0)), INK, 8.0)
    line(listOf(a(0.0, 26.0), a(0.0, 6.0)), rgb(0x8FBFAE), 4.0)
    leaf(0.0, 25.0, 27.0, 8.0, -0.4, rgb(0xA8D3C0))
    leaf(0.0, 25.0, 27.0, 8.0, PI + 0.4, rgb(0x8FC2AE))
    ctx.save()
    ctx.translate(0.0, -8.0)
    ctx.rotate(sw * 0.05)
    fun pet(n: Double, r: Double, w: Double, c: Int, o2: Double) {
        for (i in rng(0.0, n)) {
            val a = i * TAU / n + o2
            ctx.save()
            ctx.rotate(a)
            vol(c, 4.0, { q ->
                q.moveTo(4.0, 0.0)
                q.quadraticCurveTo(r * 0.5, -w, r, 0.0)
                q.quadraticCurveTo(r * 0.5, w, 4.0, 0.0)
            }, VP(d = 2.0))
            line(listOf(a(10.0, 0.0), a(r - 6.0, 0.0)), rgba(0x6E96BE, 0.35), 1.6)
            ctx.restore()
        }
    }
    pet(8.0, (if (t(m)) 34.0 else 31.0), 10.0, (if (L > 2.0) rgb(0xD9ECFF) else rgb(0xE8F0F7)), 0.39)
    pet(8.0, 25.0, 9.0, rgb(0xFFFFFF), 0.0)
    ctx.restore()
    circ(0.0, -8.0, 14.0, INK)
    circ(0.0, -8.0, 12.0, rgb(0xFFF3B8))
    if (L > 1.0) {
        for (i in rng(0.0, 8.0)) {
            val a = i * TAU / 8.0 + 0.2
            circ(cos(a) * 12.5, -8.0 + sin(a) * 12.5, 3.0, gold, 2.0)
        }
    }
    face(0.0, -9.0, 0.78, m)
    if (L > 2.0) {
        vol(gold, 3.5, pPoly(listOf(a(-10.0, -26.0), a(-12.0, -37.0), a(-5.0, -32.0), a(0.0, -41.0), a(5.0, -32.0), a(12.0, -37.0), a(10.0, -26.0))), VP(d = 2.0))
    }
}
// 尤加利寶寶

fun Art.tw_euca(t: Double, L: Double, m: Boolean, sw: Double, o: TO) {
    curve(a(0.0, 27.0, -6.0, 16.0, 6.0, 8.0, 0.0, -4.0), rgb(0x9A7A5A), 4.0)
    listOf(a(-22.0, 16.0, 8.0), a(22.0, 15.0, 8.0)).eachI { p, i ->
        line(listOf(a(0.0, 20.0), a(p[0], p[1])), INK, 5.0)
        line(listOf(a(0.0, 20.0), a(p[0], p[1])), rgb(0x9A7A5A), 2.0)
        vol((if (t(i)) rgb(0x8FC7B8) else rgb(0xA5D6C6)), 4.0, pCirc(p[0], p[1], p[2]), VP(d = 3.0))
    }
    if (L > 1.0) {
        listOf(a(-13.0, -34.0, 6.0), a(13.0, -34.0, 6.0)).each { p -> vol(rgb(0xC9EBE0), 4.0, pCirc(p[0], p[1], p[2]), VP(d = 2.0)) }
    }
    listOf(a(-18.0, -21.0), a(18.0, -21.0)).each { p ->
        vol(rgb(0x8FC7B8), 5.0, pCirc(p[0], p[1], 11.0), VP(d = 3.0))
        circ(p[0], p[1], 5.5, rgb(0xD3F0E6))
    }
    vol((if (L > 2.0) rgb(0xBFE8F5) else rgb(0xAEDCCD)), 5.0, pEll(0.0, -5.0, 23.0, 21.0), VP(d = 5.0, inn = {
        line(listOf(a(0.0, -26.0), a(0.0, -16.0)), rgba(0x286E64, 0.3), 2.0)
        a(-1.0, 1.0).each { a -> line(listOf(a(0.0, -17.0), a(a * 9.0, -24.0)), rgba(0x286E64, 0.25), 1.8) }
    }))
    face(0.0, -6.0, 1.05, m)
    ell(0.0, -3.5, 3.6, 4.4, rgb(0x4A5A6A), 2.4)
    shine(-1.0, -5.4, 1.1, 1.3)
    if (L > 2.0) {
        listOf(a(-9.0, -30.0), a(0.0, -33.0), a(9.0, -30.0)).eachI { p, i -> flower(p[0], p[1], 0.8, (if (t(i % 2.0)) rgb(0xFFC2D6) else rgb(0xFFFFFF))) }
    }
}
// 柚子爺爺

fun Art.tw_pomelo(t: Double, L: Double, m: Boolean, sw: Double, o: TO) {
    if (L > 2.0) vol(rgb(0xD9566A), 4.0, pEll(0.0, 24.0, 27.0, 6.0), VP(d = 3.0))
    vol((if (L > 2.0) rgb(0xFFD95E) else rgb(0xE3E06A)), 5.0, { q ->
        q.moveTo(0.0, -27.0)
        q.bezierCurveTo(12.0, -27.0, 13.0, -15.0, 20.0, -5.0)
        q.bezierCurveTo(31.0, 14.0, 18.0, 26.0, 0.0, 26.0)
        q.bezierCurveTo(-18.0, 26.0, -31.0, 14.0, -20.0, -5.0)
        q.bezierCurveTo(-13.0, -15.0, -12.0, -27.0, 0.0, -27.0)
    }, VP(d = 7.0, inn = {
        listOf(a(-13.0, 14.0), a(10.0, 17.0), a(15.0, 4.0), a(-16.0, 2.0), a(2.0, -17.0), a(-4.0, 20.0)).each { p -> circ(p[0], p[1], 1.4, rgba(0x788214, 0.4)) }
    }))
    shine(-12.0, -4.0, 3.0, 6.0, 0.5)
    line(listOf(a(0.0, -26.0), a(1.0, -34.0)), INK, 5.0)
    leaf(1.0, -31.0, 20.0, 8.0, -0.25, LEAF)
    leaf(-1.0, -31.0, 16.0, 7.0, PI + 0.2, LEAF2)
    face(0.0, 0.0, 1.0, m)
    a(-1.0, 1.0).each { a ->
        line(listOf(a(a * 3.5, -8.0), a(a * 12.0, -9.0)), INK, 6.5)
        line(listOf(a(a * 3.5, -8.0), a(a * 12.0, -9.0)), rgb(0xFFFFFF), 3.4)
    }
    shape(rgb(0xFFFFFF), 3.0) { q ->
        q.moveTo(0.0, 5.0)
        q.quadraticCurveTo(7.0, 3.0, 15.0, 10.0)
        q.quadraticCurveTo(6.0, 13.0, 0.0, 8.5)
        q.quadraticCurveTo(-6.0, 13.0, -15.0, 10.0)
        q.quadraticCurveTo(-7.0, 3.0, 0.0, 5.0)
    }
    if (L > 1.0) {
        arc(-7.0, 0.0, 6.0, 0.0, TAU, rgb(0x8A5136), 2.0)
        arc(7.0, 0.0, 6.0, 0.0, TAU, rgb(0x8A5136), 2.0)
        line(listOf(a(-1.0, 0.0), a(1.0, 0.0)), rgb(0x8A5136), 2.0)
    }
}
// 石榴三姊妹

fun Art.tw_pomeg(t: Double, L: Double, m: Boolean, sw: Double, o: TO) {
    leaf(-6.0, 24.0, 24.0, 8.0, PI + 0.1, LEAF2)
    leaf(6.0, 24.0, 24.0, 8.0, -0.1, LEAF)
    vol((if (L > 2.0) rgb(0xFF5F7D) else rgb(0xE8505F)), 5.0, { q ->
        q.moveTo(-6.0, -21.0)
        q.bezierCurveTo(-34.0, -18.0, -30.0, 25.0, 0.0, 25.0)
        q.bezierCurveTo(30.0, 25.0, 34.0, -18.0, 6.0, -21.0)
        q.closePath()
    }, VP(d = 7.0))
    vol((if (L > 2.0) gold else rgb(0xE8505F)), 4.0, pPoly(listOf(a(-7.0, -18.0), a(-12.0, -33.0), a(-4.0, -27.0), a(0.0, -35.0), a(4.0, -27.0), a(12.0, -33.0), a(7.0, -18.0))), VP(d = 3.0))
    shine(-15.0, -6.0, 3.0, 6.0, 0.4)
    shape(rgb(0xFFE6D0), 3.4) { q ->
        q.moveTo(-14.0, 13.0)
        q.quadraticCurveTo(0.0, 6.0, 14.0, 13.0)
        q.quadraticCurveTo(8.0, 23.0, 0.0, 23.0)
        q.quadraticCurveTo(-8.0, 23.0, -14.0, 13.0)
    }
    listOf(a(-8.0, 14.0), a(-2.5, 13.0), a(3.0, 13.0), a(8.5, 14.5), a(-4.5, 18.0), a(1.0, 18.5), a(5.5, 18.0)).each { p -> circ(p[0], p[1], 2.7, rgb(0xD92F4C)) }
    face(0.0, -4.0, 1.0, m)
    for (i in rng(0.0, L)) {
        val a = -1.57 + (i - (L - 1.0) / 2.0) * 0.95
        at(cos(a) * 34.0, -6.0 + sin(a) * 33.0 + sin(t * 2.6 + i * 2.0) * 2.0, 0.5) {
            vol(rgb(0xFF5F7D), 6.0, { q ->
                q.moveTo(0.0, -12.0)
                q.bezierCurveTo(9.0, -4.0, 11.0, 10.0, 0.0, 11.0)
                q.bezierCurveTo(-11.0, 10.0, -9.0, -4.0, 0.0, -12.0)
            }, VP(d = 3.0))
            face(0.0, 3.0, 0.6)
        }
    }
}
// 芋頭大叔

fun Art.tw_taro(t: Double, L: Double, m: Boolean, sw: Double, o: TO) {
    val c = (if (L > 2.0) rgb(0xA878C8) else rgb(0xA5806A))
    val c2 = (if (L > 2.0) rgb(0x7D4FA0) else rgb(0x7A5444))
    curve(a(-6.0, -26.0, -10.0, -40.0, -20.0, -40.0, -22.0, -50.0), STEM, 4.0)
    leaf(-20.0, -46.0, 22.0, 11.0, -2.7 + sw * 0.06, LEAF2)
    curve(a(4.0, -26.0, 6.0, -40.0, 14.0, -42.0, 16.0, -50.0), STEM, 4.0)
    leaf(14.0, -47.0, 24.0, 12.0, -0.35 - sw * 0.06, LEAF)
    vol(c, 5.5, { q ->
        q.moveTo(0.0, -31.0)
        q.bezierCurveTo(22.0, -31.0, 30.0, -8.0, 28.0, 8.0)
        q.bezierCurveTo(27.0, 22.0, 14.0, 28.0, 0.0, 28.0)
        q.bezierCurveTo(-14.0, 28.0, -27.0, 22.0, -28.0, 8.0)
        q.bezierCurveTo(-30.0, -8.0, -22.0, -31.0, 0.0, -31.0)
    }, VP(d = 7.0, inn = {
        a(-23.0, -15.0, 13.0, 21.0).eachI { y, i ->
            ctx.beginPath()
            ctx.moveTo(-30.0, y)
            ctx.quadraticCurveTo(0.0, y + 9.0, 30.0, y)
            ctx.strokeStyle = c2
            ctx.lineWidth = 2.6
            ctx.stroke()
        }
        for (i in rng(0.0, 18.0)) {
            val x = -25.0 + i * 17.0 % 51.0
            val y = -26.0 + i * 23.0 % 52.0
            line(listOf(a(x, y), a(x + 1.0, y + 4.0)), c2, 1.5)
        }
    }))
    ell(0.0, -1.0, 18.0, 11.5, (if (L > 2.0) rgb(0xE2C4F2) else rgb(0xE6CDB8)))
    face(0.0, -3.0, 1.05, m)
    a(-1.0, 1.0).each { q -> line(listOf(a(q * 3.5, -12.5), a(q * 11.0, -14.0)), c2, 4.4) }
    if (L > 1.0) {
        vol((if (L > 2.0) gold else rgb(0xC9D2DC)), 4.0, { q ->
            q.arc(0.0, -23.0, 19.0, PI + 0.12, TAU - 0.12)
            q.quadraticCurveTo(0.0, -20.0, -19.0, -25.0)
        }, VP(d = 3.0))
        star(0.0, -32.0, 5.0, (if (L > 2.0) rgb(0xFFFFFF) else gold), 2.4)
    }
}
// 含羞草妹妹

fun Art.tw_mimosa(t: Double, L: Double, m: Boolean, sw: Double, o: TO) {
    curve(a(0.0, 27.0, -5.0, 18.0, 5.0, 12.0, 0.0, 4.0), STEM, 4.0)
    val fold = (if (t(o.low)) 0.55 else (if (t(m)) -0.35 else 0.1 + sw * 0.06))
    a(-1.0, 1.0).each { q ->
        ctx.save()
        ctx.translate(q * 4.0, 19.0)
        ctx.scale(q, 1.0)
        ctx.rotate(-0.5 + fold)
        line(listOf(a(0.0, 0.0), a(31.0, 0.0)), dk(LEAF), 6.0)
        line(listOf(a(0.0, 0.0), a(31.0, 0.0)), LEAF, 2.6)
        for (i in rng(0.0, 6.0)) {
            a(-1.0, 1.0).each { v ->
                leaf(6.0 + i * 4.8, 0.0, 11.0 - i * 0.8, 3.6, v * (if (t(o.low)) 0.3 else 1.15), (if (t(i % 2.0)) LEAF2 else LEAF), 0.0)
            }
        }
        ctx.restore()
    }
    val c = (if (L > 2.0) rgb(0xC88AF0) else (if (L > 1.0) rgb(0xFF7FB0) else rgb(0xFF9CC4)))
    for (q in rng(0.0, 2.0)) {
        for (i in rng(0.0, 26.0)) {
            val a = i * TAU / 26.0 + q * 0.12
            val r = (if (t(q)) 22.0 else 27.0) + (if (t(m)) 4.0 else 0.0) - (if (t(o.low)) 5.0 else 0.0)
            val x = cos(a) * r
            val y = -9.0 + sin(a) * r
            line(listOf(a(0.0, -9.0), a(x, y)), (if (t(q)) rgb(0xFFD6E6) else c), 2.0)
            circ(x, y, 2.7, dk(c))
            circ(x, y, 1.9, (if (t(q)) rgb(0xFFFFFF) else gold))
        }
    }
    vol(c, 4.5, pCirc(0.0, -9.0, 16.0), VP(d = 5.0))
    face(0.0, -9.0, 0.95, (if (t(o.low)) "zz" else m))
    if (L > 1.0) {
        a(-1.0, 1.0).each { q ->
            poly(listOf(a(0.0, -25.0), a(q * 10.0, -31.0), a(q * 10.0, -20.0)), (if (L > 2.0) gold else rgb(0xFFFFFF)), 3.0)
        }
        circ(0.0, -25.5, 3.0, JAM, 2.5)
    }
}
// 幸運草

fun Art.tw_clover(t: Double, L: Double, m: Boolean, sw: Double, o: TO) {
    curve(a(0.0, 27.0, -10.0, 18.0, 8.0, 10.0, 0.0, 0.0), STEM, 4.0)
    leaf(0.0, 25.0, 20.0, 6.0, -0.4, LEAF)
    leaf(0.0, 25.0, 20.0, 6.0, PI + 0.4, LEAF2)
    ctx.save()
    ctx.translate(0.0, -9.0)
    ctx.rotate(0.785 + sw * 0.05)
    val c = (if (L > 2.0) rgb(0xFFD35C) else rgb(0x72C95F))
    val c2 = (if (L > 2.0) rgb(0xFFF0B0) else rgb(0xB5EC9A))
    for (i in rng(0.0, 4.0)) {
        ctx.save()
        ctx.rotate(i * PI / 2.0)
        vol(c, 5.0, { q ->
            q.moveTo(0.0, -2.0)
            q.bezierCurveTo(-25.0, -13.0, -15.0, -33.0, 0.0, -24.0)
            q.bezierCurveTo(15.0, -33.0, 25.0, -13.0, 0.0, -2.0)
        }, VP(d = 3.0))
        ctx.beginPath()
        ctx.moveTo(-10.0, -20.0)
        ctx.quadraticCurveTo(0.0, -11.0, 10.0, -20.0)
        ctx.strokeStyle = c2
        ctx.lineWidth = 2.6
        ctx.stroke()
        ctx.restore()
    }
    ctx.restore()
    circ(0.0, -9.0, 14.0, INK)
    circ(0.0, -9.0, 12.0, (if (L > 2.0) rgb(0xFFF6CF) else rgb(0xD3F5BF)))
    face(0.0, -10.0, 0.8, m)
    if (L > 1.0) {
        vol(gold, 3.4, pCirc(20.0, 13.0, 7.0), VP(d = 2.0))
        star(20.0, 13.0, 4.0, rgb(0xFFF6CF))
    }
    if (L > 2.0) {
        vol(gold, 3.4, pCirc(-20.0, 13.0, 7.0), VP(d = 2.0))
        star(-20.0, 13.0, 4.0, rgb(0xFFF6CF))
    }
}
