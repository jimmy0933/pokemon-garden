package com.jimmy.pokemongarden

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin


fun Art.prop_lamp() {
    circ(0.0, -18.0, 30.0, rgba(0xFFD76E, 0.16))
    circ(0.0, -18.0, 21.0, rgba(0xFFD76E, 0.26))
    vol(rgb(0x6A5A86), 4.0, pBox(-3.0, -8.0, 6.0, 32.0, 2.0), VP(d = 2.0))
    vol(rgb(0x6A5A86), 4.0, pBox(-10.0, 20.0, 20.0, 7.0, 3.0), VP(d = 2.0))
    vol(rgb(0xFFE08A), 4.5, pPoly(listOf(a(-8.0, -7.0), a(8.0, -7.0), a(11.0, -25.0), a(-11.0, -25.0))), VP(d = 4.0))
    vol(rgb(0x6A5A86), 4.0, pPoly(listOf(a(-14.0, -25.0), a(14.0, -25.0), a(0.0, -36.0))), VP(d = 3.0))
    ell(0.0, -14.0, 2.5, 5.0, rgb(0xFFFFFF))
}

fun Art.prop_crate() {
    vol(rgb(0xC58A52), 5.0, pBox(-21.0, -13.0, 42.0, 38.0, 4.0), VP(d = 5.0, inn = { a(-1.0, 12.0).each { a -> line(listOf(a(-22.0, a), a(22.0, a)), rgb(0x9A6233), 2.0) } }))
    line(listOf(a(-14.0, -7.0), a(14.0, 19.0)), INK, 9.0)
    line(listOf(a(-14.0, -7.0), a(14.0, 19.0)), rgb(0xDDA36A), 5.0)
    line(listOf(a(-20.0, -12.0), a(20.0, -12.0)), rgb(0xDDA36A), 3.0)
    listOf(a(-16.0, -8.0), a(16.0, -8.0), a(-16.0, 20.0), a(16.0, 20.0)).each { q -> circ(q[0], q[1], 1.6, INK) }
    listOf(a(-9.0, -19.0), a(2.0, -21.0), a(12.0, -18.0)).eachI { q, i -> vol((if (t(i % 2.0)) rgb(0xFF9D3C) else JAM), 3.5, pCirc(q[0], q[1], 7.0), VP(d = 2.5)) }
}

fun Art.prop_bush() {
    val B = listOf(a(-14.0, 9.0, 14.0), a(14.0, 9.0, 14.0), a(0.0, -5.0, 17.0), a(0.0, 12.0, 13.0))
    B.each { q -> circ(q[0], q[1], q[2] + 2.5, INK) }
    B.eachI { q, i -> circ(q[0], q[1], q[2], listOf(rgb(0x48A274), rgb(0x3F9468), rgb(0x5BBD88), rgb(0x4AA878))[i]) }
    arc(0.0, -5.0, 12.0, 3.6, 4.9, rgb(0x8FE0B2), 3.0)
    arc(-14.0, 8.0, 9.0, 3.2, 4.4, rgb(0x7FD0A4), 2.5)
    flower(-9.0, 4.0, 0.8, rgb(0xFFFFFF))
    flower(11.0, 9.0, 0.8, rgb(0xFFC2D6))
    flower(4.0, -8.0, 0.7, rgb(0xFFE9A8))
}

fun Art.prop_fountain() {
    vol(rgb(0xE8E6F2), 5.0, { c ->
        c.ellipse(0.0, 12.0, 28.0, 10.0, 0.0, PI, TAU)
        c.quadraticCurveTo(26.0, 27.0, 0.0, 27.0)
        c.quadraticCurveTo(-26.0, 27.0, -28.0, 12.0)
    }, VP(d = 4.0))
    ell(0.0, 12.0, 23.0, 6.5, SKY, 3.0)
    ell(-6.0, 11.0, 8.0, 2.0, rgba(0xFFFFFF, 0.6))
    vol(rgb(0xE8E6F2), 4.0, pBox(-4.0, -9.0, 8.0, 20.0, 3.0), VP(d = 2.0))
    vol(rgb(0xE8E6F2), 4.0, pEll(0.0, -10.0, 14.0, 4.5), VP(d = 2.0))
    a(-1.0, 1.0).each { a ->
        ctx.beginPath()
        ctx.moveTo(0.0, -24.0)
        ctx.quadraticCurveTo(a * 14.0, -28.0, a * 18.0, 8.0)
        ctx.strokeStyle = rgb(0xCFEAFF)
        ctx.lineWidth = 4.0
        ctx.stroke()
    }
    circ(0.0, -25.0, 4.0, rgb(0xFFFFFF))
}

fun Art.prop_stall() {
    vol(rgb(0xC58A52), 5.0, pBox(-23.0, 2.0, 46.0, 24.0, 3.0), VP(d = 4.0))
    listOf(a(-13.0, JAM.toDouble()), a(0.0, BUTTER.toDouble()), a(13.0, MINT.toDouble())).each { q -> vol(q[1], 3.5, pCirc(q[0], 3.0, 6.0), VP(d = 2.0)) }
    line(listOf(a(-21.0, 2.0), a(-21.0, -14.0)), INK, 5.0)
    line(listOf(a(21.0, 2.0), a(21.0, -14.0)), INK, 5.0)
    for (i in rng(0.0, 4.0)) {
        vol((if (t(i % 2.0)) rgb(0xFFFFFF) else JAM), 4.0, { c ->
            val a = -28.0 + i * 14.0
            c.moveTo(a + 2.0, -26.0)
            c.lineTo(a + 12.0, -26.0)
            c.lineTo(a + 14.0, -12.0)
            c.quadraticCurveTo(a + 7.0, -4.0, a, -12.0)
            c.closePath()
        }, VP(d = 3.0))
    }
    box(-10.0, 13.0, 20.0, 8.0, 3.0, CREAM, 3.0)
    circ(24.0, -4.0, 5.0, rgb(0xFFD271), 3.5)
}

fun Art.prop_maple() {
    vol(rgb(0x7A4A30), 4.0, pPoly(listOf(a(-4.0, 2.0), a(4.0, 2.0), a(6.0, 26.0), a(-6.0, 26.0))), VP(d = 2.0))
    val B = listOf(a(-14.0, 0.0, 14.0), a(14.0, 0.0, 14.0), a(0.0, -16.0, 16.0), a(0.0, 2.0, 12.0))
    B.each { q -> circ(q[0], q[1], q[2] + 2.5, INK) }
    B.eachI { q, i -> circ(q[0], q[1], q[2], listOf(rgb(0xEA6A36), rgb(0xD9502E), rgb(0xF58A45), rgb(0xE5622F))[i]) }
    arc(0.0, -16.0, 11.0, 3.6, 5.0, rgb(0xFFC07A), 3.0)
    listOf(a(-10.0, 3.0), a(9.0, -4.0), a(2.0, -14.0), a(15.0, 5.0)).each { q -> star(q[0], q[1], 3.4, rgb(0xFFD08A)) }
    listOf(a(-19.0, 24.0), a(18.0, 26.0)).each { q -> ell(q[0], q[1], 4.0, 2.4, rgb(0xEF7A3C), 2.4, 0.4) }
}

fun Art.prop_pine() {
    vol(rgb(0x7A4A30), 4.0, pBox(-4.0, 16.0, 8.0, 11.0, 2.0), VP(d = 2.0))
    listOf(a(24.0, 19.0, -8.0), a(19.0, 4.0, -20.0), a(14.0, -11.0, -33.0)).eachI { q, i ->
        vol(listOf(rgb(0x3A8272), rgb(0x439080), rgb(0x4B9C8A))[i], 4.5, { c ->
            c.moveTo(0.0, q[2])
            c.lineTo(q[0], q[1])
            c.quadraticCurveTo(q[0] / 2.0, q[1] + 5.0, 0.0, q[1])
            c.quadraticCurveTo(-q[0] / 2.0, q[1] + 5.0, -q[0], q[1])
            c.closePath()
        }, VP(d = 4.0))
        shape(rgb(0xFFFFFF), 0.0) { c ->
            val h = q[1] - q[2]
            val a = q[0] * 0.42
            c.moveTo(0.0, q[2])
            c.lineTo(a, q[2] + h * 0.42)
            c.quadraticCurveTo(a * 0.4, q[2] + h * 0.32, 0.0, q[2] + h * 0.5)
            c.quadraticCurveTo(-a * 0.5, q[2] + h * 0.3, -a, q[2] + h * 0.42)
            c.closePath()
        }
    }
    star(0.0, -35.0, 5.0, BUTTER, 3.0)
}

fun Art.prop_tulip() {
    listOf(a(-13.0, 4.0, rgb(0xFF9D3C).toDouble(), 0.8), a(13.0, 2.0, rgb(0xA884EC).toDouble(), 0.8), a(0.0, -10.0, JAM.toDouble(), 1.1)).each { q ->
        line(listOf(a(q[0], 26.0), a(q[0], q[1])), INK, 7.0)
        line(listOf(a(q[0], 26.0), a(q[0], q[1])), STEM, 3.4)
        leaf(q[0], 25.0, 18.0, 5.0, (if (q[0] < 0.0) -2.3 else -0.8), LEAF)
        at(q[0], q[1], q[3]) {
            vol(q[2], 4.5, { k ->
                k.moveTo(-11.0, -14.0)
                k.lineTo(-5.0, -7.0)
                k.lineTo(0.0, -16.0)
                k.lineTo(5.0, -7.0)
                k.lineTo(11.0, -14.0)
                k.quadraticCurveTo(14.0, 8.0, 0.0, 9.0)
                k.quadraticCurveTo(-14.0, 8.0, -11.0, -14.0)
            }, VP(d = 4.0))
        }
    }
}

fun Art.prop_stalk() {
    listOf(a(-13.0, -16.0, rgb(0x8CC65A).toDouble()), a(12.0, -24.0, rgb(0x7AB54E).toDouble()), a(0.0, -36.0, rgb(0xA5D468).toDouble())).each { q ->
        vol(q[2], 4.0, pBox(q[0] - 5.0, q[1], 10.0, 27.0 - q[1], 3.0), VP(d = 3.0))
        var y = q[1] + 14.0
        while (y < 20.0) {
            line(listOf(a(q[0] - 5.0, y), a(q[0] + 5.0, y)), INK, 2.6)
            y += 15.0
        }
        leaf(q[0] + 3.0, q[1] + 6.0, 16.0, 5.0, -0.5, LEAF, 0.0)
        leaf(q[0] - 3.0, q[1] + 12.0, 14.0, 5.0, PI + 0.5, LEAF2, 0.0)
    }
}

fun Art.prop_shell() {
    vol(rgb(0xFFC2B0), 5.0, { k ->
        k.moveTo(-7.0, 25.0)
        k.lineTo(7.0, 25.0)
        k.lineTo(9.0, 18.0)
        k.quadraticCurveTo(28.0, 8.0, 23.0, -8.0)
        k.quadraticCurveTo(16.0, -22.0, 0.0, -22.0)
        k.quadraticCurveTo(-16.0, -22.0, -23.0, -8.0)
        k.quadraticCurveTo(-28.0, 8.0, -9.0, 18.0)
        k.closePath()
    }, VP(d = 5.0, inn = { a(-18.0, -9.0, 0.0, 9.0, 18.0).each { a -> line(listOf(a(0.0, 22.0), a(a * 1.2, -20.0)), rgb(0xE8907C), 2.4) } }))
    star(22.0, 21.0, 8.0, rgb(0xFF9D6A), 3.4)
    circ(-23.0, 22.0, 4.0, rgb(0xFFFFFF), 3.0)
}

fun Art.prop_shroom() {
    listOf(a(-13.0, 6.0, 0.62, rgb(0x7FD9E8).toDouble()), a(14.0, 4.0, 0.7, rgb(0xB79BF2).toDouble()), a(0.0, -6.0, 1.0, rgb(0xFF8FA8).toDouble())).each { q ->
        at(q[0], q[1], q[2]) {
            circ(0.0, -6.0, 27.0, rgba(0xB4E6FF, 0.14))
            vol(rgb(0xFFF3DC), 5.0, { k ->
                k.moveTo(-7.0, -4.0)
                k.lineTo(7.0, -4.0)
                k.quadraticCurveTo(7.0, 14.0, 11.0, 26.0 - q[1] * 0.6)
                k.lineTo(-11.0, 26.0 - q[1] * 0.6)
                k.quadraticCurveTo(-7.0, 14.0, -7.0, -4.0)
            }, VP(d = 3.0))
            vol(q[3], 5.0, { k ->
                k.moveTo(-23.0, -2.0)
                k.bezierCurveTo(-22.0, -32.0, 22.0, -32.0, 23.0, -2.0)
                k.quadraticCurveTo(0.0, 5.0, -23.0, -2.0)
            }, VP(d = 5.0))
            listOf(a(-10.0, -12.0, 4.0), a(4.0, -17.0, 4.5), a(13.0, -7.0, 3.0)).each { c -> circ(c[0], c[1], c[2], rgb(0xFFFFFF)) }
        }
    }
}

fun Art.prop_lavrow() {
    a(-15.0, -5.0, 5.0, 15.0).eachI { x, i ->
        val h = (if (t(i % 3.0)) -22.0 else -12.0)
        line(listOf(a(x, 26.0), a(x, h)), INK, 6.0)
        line(listOf(a(x, 26.0), a(x, h)), STEM, 3.0)
        for (j in rng(0.0, 5.0)) circ(x + (if (t(j % 2.0)) 2.5 else -2.5), h + j * 6.0, 6.0, INK)
        for (j in rng(0.0, 5.0)) {
            circ(x + (if (t(j % 2.0)) 2.5 else -2.5), h + j * 6.0, 4.4, (if (t(j % 2.0)) rgb(0xB39AF5) else rgb(0x9176E0)))
        }
    }
}

fun Art.prop_pad() {
    vol(rgb(0x7FCF7A), 5.0, { k ->
        k.moveTo(0.0, 12.0)
        k.lineTo(24.0, 3.0)
        k.bezierCurveTo(34.0, 18.0, 16.0, 27.0, 0.0, 27.0)
        k.bezierCurveTo(-38.0, 27.0, -36.0, -2.0, 0.0, 0.0)
        k.quadraticCurveTo(12.0, -1.0, 18.0, 0.0)
        k.closePath()
    }, VP(d = 4.0))
    listOf(a(-9.0, 3.0, -0.7), a(9.0, 3.0, 0.7), a(-5.0, 0.0, -0.3), a(5.0, 0.0, 0.3), a(0.0, -1.0, 0.0)).each { q ->
        ctx.save()
        ctx.translate(q[0] - 3.0, q[1] + 6.0)
        ctx.rotate(q[2])
        vol(rgb(0xFFB3D0), 3.6, { k ->
            k.moveTo(0.0, -20.0)
            k.quadraticCurveTo(9.0, -6.0, 0.0, 5.0)
            k.quadraticCurveTo(-9.0, -6.0, 0.0, -20.0)
        }, VP(d = 2.0))
        ctx.restore()
    }
}

fun Art.prop_sakura() {
    vol(rgb(0x8A5A4A), 4.0, pPoly(listOf(a(-4.0, 2.0), a(4.0, 2.0), a(6.0, 26.0), a(-6.0, 26.0))), VP(d = 2.0))
    val B = listOf(a(-14.0, 0.0, 14.0), a(14.0, 0.0, 14.0), a(0.0, -16.0, 16.0), a(0.0, 2.0, 12.0))
    B.each { q -> circ(q[0], q[1], q[2] + 2.5, INK) }
    B.eachI { q, i -> circ(q[0], q[1], q[2], listOf(rgb(0xFFB8D2), rgb(0xF79FC0), rgb(0xFFCFE0), rgb(0xFFC2D8))[i]) }
    arc(0.0, -16.0, 11.0, 3.6, 5.0, rgb(0xFFFFFF), 3.0)
    flower(-10.0, 1.0, 0.6, rgb(0xFFFFFF))
    flower(9.0, -5.0, 0.6, rgb(0xFFFFFF))
    flower(-1.0, -15.0, 0.6, rgb(0xFFFFFF))
    listOf(a(-19.0, 24.0), a(18.0, 26.0), a(8.0, 29.0)).each { q -> ell(q[0], q[1], 3.0, 2.0, rgb(0xFFB8D2), 2.0, 0.4) }
}

fun Art.prop_cactus() {
    vol(rgb(0x6FB86A), 4.5, pBox(-24.0, -4.0, 12.0, 18.0, 6.0), VP(d = 3.0))
    vol(rgb(0x6FB86A), 4.5, pBox(12.0, -12.0, 12.0, 20.0, 6.0), VP(d = 3.0))
    line(listOf(a(-18.0, 11.0), a(18.0, 11.0)), INK, 11.0)
    line(listOf(a(-18.0, 10.0), a(18.0, 6.0)), rgb(0x6FB86A), 7.0)
    vol(rgb(0x7CC974), 5.0, pBox(-11.0, -28.0, 22.0, 54.0, 11.0), VP(d = 5.0))
    listOf(a(-4.0, -14.0), a(4.0, -6.0), a(-4.0, 4.0), a(4.0, 14.0), a(-3.0, 18.0)).each { q -> line(listOf(a(q[0] - 2.0, q[1]), a(q[0] + 2.0, q[1])), rgb(0xFFFFFF), 1.8) }
    flower(0.0, -30.0, 1.0, rgb(0xFF8FB5))
}

fun Art.prop_cloud() {
    val B = listOf(a(-15.0, 10.0, 12.0), a(15.0, 10.0, 12.0), a(-5.0, 0.0, 14.0), a(9.0, 1.0, 12.0), a(0.0, 13.0, 12.0))
    B.each { q -> circ(q[0], q[1], q[2] + 2.5, INK) }
    B.eachI { q, i -> circ(q[0], q[1], q[2], (if (i < 2.0) rgb(0xDFEAFF) else rgb(0xFFFFFF))) }
    face(0.0, 7.0, 0.8, "zz")
    star(18.0, -17.0, 7.0, BUTTER, 3.0)
}

fun Art.prop_moon() {
    circ(0.0, -4.0, 31.0, rgba(0xFFE996, 0.2))
    vol(rgb(0xFFE07A), 5.0, { k ->
        k.arc(0.0, -4.0, 22.0, 0.75, 5.2)
        k.bezierCurveTo(-8.0, -18.0, -8.0, 8.0, 16.0, 11.0)
        k.closePath()
    }, VP(d = 5.0))
    face(-10.0, -2.0, 0.5, "zz")
    star(14.0, -10.0, 8.0, rgb(0xFFFFFF), 3.0)
    star(5.0, 22.0, 5.0, BUTTER, 3.0)
}

fun Art.drawPortal(x: Double, y: Double, t: Double, on: Boolean) {
    at(x, y, (if (t(on)) 1.12 else 1.0)) {
        ell(0.0, 34.0, 26.0, 6.0, rgba(0x2D1B3D, 0.25))
        if (t(on)) ell(0.0, -2.0, 34.0, 45.0, rgba(0xFFE08A, 0.35))
        vol(rgb(0x8A6FD0), 5.0, pEll(0.0, -2.0, 25.0, 37.0), VP(d = 5.0))
        listOf(a(-19.0, -26.0), a(19.0, -26.0), a(-24.0, 6.0), a(24.0, 6.0), a(0.0, -39.0)).eachI { p, i -> star(p[0], p[1], (if (i == 4.0) 7.0 else 4.6), BUTTER, 3.0) }
        ell(0.0, -2.0, 18.0, 30.0, rgb(0x2A1B52), 4.0)
        ctx.save()
        ctx.beginPath()
        ctx.ellipse(0.0, -2.0, 18.0, 30.0, 0.0, 0.0, TAU)
        ctx.clip()
        for (i in rng(0.0, 4.0)) {
            ctx.save()
            ctx.translate(0.0, -2.0)
            ctx.scale(1.0, 1.6)
            ctx.rotate(-t * 1.3 + i * TAU / 4.0)
            for (j in rng(0.0, 7.0)) {
                ctx.globalAlpha = 0.75 - j * 0.09
                circ(3.0 + j * 2.7, j * 2.2, 3.4 - j * 0.2, (if (t(i % 2.0)) rgb(0xFF9AD0) else rgb(0x8FB4FF)))
            }
            ctx.restore()
        }
        ctx.globalAlpha = 1.0
        circ(0.0, -2.0, 5.0, rgb(0xFFF6D0))
        ctx.restore()
    }
}

fun Art.drawTree(x: Double, y: Double, f: Double, t: Double) {
    ctx.save()
    ctx.translate(x, y)
    ell(0.0, 31.0, 34.0, 8.0, rgba(0x2D1B3D, 0.25))
    val bad = f < 0.5
    val w = sin((or(t) { 0.0 }) * 1.6) * 1.2
    vol(rgb(0xA8703F), 5.0, { k ->
        k.moveTo(-13.0, -12.0)
        k.lineTo(13.0, -12.0)
        k.quadraticCurveTo(12.0, 14.0, 26.0, 29.0)
        k.quadraticCurveTo(14.0, 26.0, 8.0, 31.0)
        k.quadraticCurveTo(0.0, 26.0, -8.0, 31.0)
        k.quadraticCurveTo(-14.0, 26.0, -26.0, 29.0)
        k.quadraticCurveTo(-12.0, 14.0, -13.0, -12.0)
    }, VP(d = 5.0))
    ctx.translate(w, 0.0)
    val B = listOf(a(-22.0, -20.0, 16.0), a(22.0, -20.0, 16.0), a(-14.0, -38.0, 17.0), a(14.0, -38.0, 17.0), a(0.0, -24.0, 18.0))
    B.each { q -> circ(q[0], q[1], q[2] + 2.7, INK) }
    B.eachI { q, i -> circ(q[0], q[1], q[2], listOf(rgb(0x4FA353), rgb(0x459650), rgb(0x7CC96A), rgb(0x69BA5E), rgb(0x5FB35A))[i]) }
    arc(-14.0, -38.0, 12.0, 3.4, 4.8, rgb(0xB5EA9A), 3.4)
    arc(14.0, -38.0, 12.0, 4.4, 5.5, rgb(0xA5E08C), 3.0)
    val n = (if (f > 0.0) max(1.0, jround(f * 10.0)) else 0.0)
    FRUITS.take(n.toInt()).each { p -> fruit(p[0], p[1], 0.82) }
    ctx.translate(-w, 0.0)
    face(0.0, 8.0, 0.85, bad)
    if (t(bad)) {
        dew(18.0, 2.0, 0.4)
    }
    ctx.restore()
}
// 定位圖示：攻擊＝劍、控制＝雪花、防守＝盾、突破＝向上箭頭、輔助＝加號、頭目＝皇冠

fun Art.roleIcon(r: String, x: Double, y: Double, s: Double) {
    at(x, y, s) {
        circ(0.0, 0.0, 11.0, ROLES.getValue(r).c, 3.4)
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

fun Art.drawProp(p: String, x: Double, y: Double) { ctx.save(); ctx.translate(x, y); when (p) { "lamp" -> prop_lamp(); "crate" -> prop_crate(); "bush" -> prop_bush(); "fountain" -> prop_fountain(); "stall" -> prop_stall(); "maple" -> prop_maple(); "pine" -> prop_pine(); "tulip" -> prop_tulip(); "stalk" -> prop_stalk(); "shell" -> prop_shell(); "shroom" -> prop_shroom(); "lavrow" -> prop_lavrow(); "pad" -> prop_pad(); "sakura" -> prop_sakura(); "cactus" -> prop_cactus(); "cloud" -> prop_cloud(); "moon" -> prop_moon() }; ctx.restore() }
