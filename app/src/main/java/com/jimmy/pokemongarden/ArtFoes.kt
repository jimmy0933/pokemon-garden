package com.jimmy.pokemongarden

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin


fun Art.fo_cap(t: Double) {
    sleeper(t, SO(pj = rgb(0x6AA8F0), pat = "stripe", pc = rgb(0xD6E8FF), cap = rgb(0x4676CC), hair = "mop", hc = rgb(0x6B4FA0)))
}

fun Art.fo_mini(t: Double) {
    at(0.0, 9.0, 0.68) {
        sleeper(t * 1.5, SO(pj = BUTTER, pat = "dot", pc = rgb(0xFFFFFF), cap = rgb(0xEF5B6B), skin = rgb(0xA9D8C4), eyes = "awake", dry = true))
        vol(rgb(0xC58A52), 3.5, pCirc(24.0, 16.0, 6.0), VP(d = 2.0))
        a(20.0, 28.0).each { a -> circ(a, 10.0, 2.6, rgb(0xC58A52), 3.0) }
        circ(24.0, 17.0, 2.2, rgb(0xF0CDA0))
    }
}

fun Art.fo_slipper(t: Double, eat: Boolean) {
    sleeper(t * 1.5, SO(pj = rgb(0xF7A8C4), pat = "dot", pc = rgb(0xFFFFFF), shoe = true, noFeet = true, noHair = true, skin = rgb(0xE0B4DC), iris = rgb(0xFF7FAE)))
    val st = sin(t * 10.5) * 4.0
    a(-9.0 + st, 8.0 - st).each { a ->
        a(-1.0, 4.0).eachI { b, i ->
            ell(a + b, 17.0, 2.4, 6.0, rgb(0xFFFFFF), 3.4, (if (t(i)) 0.25 else -0.15))
            ell(a + b, 17.0, 1.0, 4.0, rgb(0xFFB3CB), 0.0, (if (t(i)) 0.25 else -0.15))
        }
        vol(rgb(0xFFFFFF), 4.0, pEll(a + 2.0, 25.0, 9.5, 5.4), VP(d = 2.5))
        circ(a + 6.0, 24.0, 1.0, INK)
        circ(a + 10.5, 25.5, 1.1, JAM)
    }
    vol(rgb(0xFFD0E0), 4.0, pBox(-19.0, -25.0, 38.0, 8.0, 4.0), VP(d = 2.0))
    listOf(a(-12.0, -28.0), a(0.0, -32.0), a(12.0, -28.0)).each { p ->
        vol(rgb(0xF07BA0), 3.6, pBox(p[0] - 7.0, p[1] - 5.0, 14.0, 10.0, 5.0), VP(d = 2.5))
        line(listOf(a(p[0] - 4.0, p[1] - 2.0), a(p[0] - 4.0, p[1] + 2.0)), rgb(0xFFC2D6), 1.8)
        line(listOf(a(p[0] + 1.0, p[1] - 2.0), a(p[0] + 1.0, p[1] + 2.0)), rgb(0xFFC2D6), 1.8)
    }
    a(0.0, 1.0, 2.0).each { i -> line(listOf(a(-25.0 - i * 4.0, 8.0 + i * 7.0), a(-34.0 - i * 3.0, 8.0 + i * 7.0)), rgba(0xFFFFFF, 0.7), 2.5) }
}

fun Art.fo_blanket(t: Double, eat: Boolean) {
    sleeper(t, SO(pj = rgb(0xFFFFFF), pat = "dot", pc = rgb(0xDFE6F5), noHair = true, skin = rgb(0xA6C8E8), arm1 = true))
    val w = sin(t * 7.0) * 1.5
    vol(rgb(0x4F9C8C), 5.0, { c ->
        c.moveTo(-23.0, 28.0)
        c.bezierCurveTo(-32.0, 0.0, -28.0, -38.0, 2.0, -36.0)
        c.quadraticCurveTo(14.0, -35.0, 16.0, -24.0)
        c.bezierCurveTo(-4.0, -32.0, -14.0, -18.0, -8.0, 0.0)
        c.quadraticCurveTo(8.0, 0.0, 17.0 + w, 27.0)
        c.quadraticCurveTo(8.0, 31.0, 0.0, 27.0)
        c.quadraticCurveTo(-10.0, 32.0, -23.0, 28.0)
    }, VP(d = 6.0, inn = {
        ctx.globalAlpha = 0.55
        listOf(a(-34.0, -40.0), a(-34.0, -22.0), a(-34.0, -4.0), a(-34.0, 14.0)).each { p -> line(listOf(p, a(p[0] + 60.0, p[1] + 34.0)), rgb(0x7CC4B2), 2.0) }
        ctx.globalAlpha = 1.0
        listOf(a(-17.0, -18.0), a(-20.0, 2.0), a(-8.0, 12.0), a(-16.0, 20.0), a(4.0, 17.0), a(-7.0, -29.0), a(8.0, -31.0)).eachI { p, i -> star(p[0], p[1], (if (t(i % 2.0)) 3.4 else 4.6), rgb(0xFFE9A8)) }
    }))
    circ(-1.0, 1.0, 4.0, INK)
    circ(-1.0, 1.0, 2.8, BUTTER)
}

fun Art.fo_pillow(t: Double, eat: Boolean) {
    sleeper(t, SO(pj = rgb(0xC6E08A), pat = "check", pc = rgb(0xA9CC62), cap = rgb(0x7FB52E), skin = rgb(0xC4D39A), hair = "mop", hc = rgb(0x7A5A3A)))
    ctx.save()
    ctx.translate(23.0, 5.0)
    ctx.rotate(0.12 + sin(t * 7.0) * 0.03)
    vol(rgb(0xFFFFFF), 5.0, { c ->
        c.moveTo(-10.0, -22.0)
        c.quadraticCurveTo(0.0, -17.0, 10.0, -22.0)
        c.quadraticCurveTo(7.0, 0.0, 10.0, 22.0)
        c.quadraticCurveTo(0.0, 17.0, -10.0, 22.0)
        c.quadraticCurveTo(-7.0, 0.0, -10.0, -22.0)
    }, VP(d = 4.0, inn = { a(-12.0, -4.0, 4.0, 12.0).each { a -> line(listOf(a(-12.0, a), a(12.0, a)), rgb(0xCFE0FF), 3.0) } }))
    circ(0.0, 0.0, 6.0, INK)
    circ(0.0, 0.0, 4.6, rgb(0xCFE0FF))
    star(0.0, 0.0, 3.4, rgb(0xFFFFFF))
    ctx.restore()
    vol(rgb(0xBDB8EE), 3.5, pEll(16.0, 7.0, 4.5, 4.0), VP(d = 2.0))
}

fun Art.fo_twins(t: Double, eat: Boolean) {
    fun wood(a: Double, b: Double, w: Double, h: Double, c: Int = rgb(0xC58A52)) {
        vol(rgb(0xC58A52), 4.0, pBox(a, b, w, h, 2.5), VP(d = 2.0))
    }
    wood(-27.0, -44.0, 6.0, 72.0)
    wood(21.0, -44.0, 6.0, 72.0)
    at(0.0, -26.0, 0.66) {
        sleeper(t + 1.0, SO(pj = BUTTER, pat = "dot", pc = rgb(0xFFFFFF), cap = JAM, noFeet = true, skin = rgb(0xF0C0B0)))
    }
    vol(rgb(0xFFFFFF), 4.0, pBox(-23.0, -14.0, 46.0, 7.0, 3.0), VP(d = 2.0))
    wood(-27.0, -9.0, 54.0, 6.0)
    at(0.0, 11.0, 0.66) {
        sleeper(t, SO(pj = MINT, pat = "stripe", pc = rgb(0xC9F5E6), skin = rgb(0xA9D8C4), hair = "curl", hc = rgb(0xC8663A)))
    }
    a(-27.0, 21.0).each { a -> circ(a + 3.0, -46.0, 4.0, rgb(0xE0A868), 3.4) }
    a(0.0, 8.0, 16.0).each { a -> line(listOf(a(-30.0, a), a(-20.0, a)), rgb(0x8F5A2C), 2.5) }
}

fun Art.fo_bubble(t: Double, eat: Boolean) {
    sleeper(t, SO(pj = GRAPE, pat = "star", pc = rgb(0xFFE9A8), cap = rgb(0x7450C0), skin = rgb(0xA8C4F0)))
    val r = 39.0 + sin(t * 3.5)
    val g = ctx.createRadialGradient(-10.0, -18.0, 6.0, 0.0, -8.0, r)
    g.addColorStop(0.0, rgba(0xFFFFFF, 0.05))
    g.addColorStop(0.75, rgba(0xB4E1FF, 0.22))
    g.addColorStop(1.0, rgba(0xFFBEF0, 0.5))
    ctx.fillStyle = g
    ctx.beginPath()
    ctx.arc(0.0, -8.0, r, 0.0, TAU)
    ctx.fill()
    arc(0.0, -8.0, r, 0.0, TAU, INK, 3.4)
    arc(0.0, -8.0, r - 1.5, 0.0, TAU, rgb(0xDFF2FF), 2.4)
    arc(0.0, -8.0, r - 8.0, 3.5, 4.4, rgb(0xFFFFFF), 5.5)
    circ(-29.0, -1.0, 2.6, rgb(0xFFFFFF))
    arc(0.0, -8.0, r - 7.0, 0.5, 1.1, rgba(0xFFFFFF, 0.7), 3.5)
    listOf(a(34.0, -46.0, 5.0), a(42.0, -36.0, 3.0)).each { p -> circ(p[0], p[1] + sin(t * 3.5) * 2.0, p[2], rgba(0xC8EBFF, 0.6), 2.6) }
}

fun Art.fo_clock(t: Double, eat: Boolean) {
    sleeper(t, SO(pj = rgb(0xFF9D3C), pat = "stripe", pc = rgb(0xFFD3A0), noHair = true, skin = rgb(0xC4D39A), eyes = "awake", iris = rgb(0xEF5B6B), dry = true))
    val r = sin(t * 24.5) * 2.2
    ctx.save()
    ctx.translate(1.0 + r, -33.0)
    ctx.rotate(r * 0.03)
    a(-6.0, 6.0).each { a -> line(listOf(a(a, 8.0), a(a * 1.5, 14.0)), INK, 4.0) }
    a(-1.0, 1.0).each { a ->
        vol(BUTTER, 3.6, { c ->
            c.arc(a * 9.0, -10.0, 6.5, PI + a * 0.6, TAU + a * 0.6)
            c.closePath()
        }, VP(d = 2.0))
    }
    line(listOf(a(0.0, -12.0), a(0.0, -19.0)), INK, 4.0)
    circ(0.0, -19.0, 3.0, JAM, 3.0)
    vol(JAM, 4.5, pCirc(0.0, 0.0, 13.5), VP(d = 4.0))
    circ(0.0, 0.0, 9.6, rgb(0xFFFFFF))
    a(0.0, 1.0, 2.0, 3.0).each { i -> circ(cos(i * 1.571) * 7.5, sin(i * 1.571) * 7.5, 1.0, INK) }
    line(listOf(a(0.0, -5.5), a(0.0, 0.0), a(4.0, 2.0)), INK, 2.3)
    ctx.restore()
    a(-1.0, 1.0).each { a ->
        a(0.0, 1.0).each { i ->
            arc(1.0, -36.0, 21.0 + i * 5.0, (if (a > 0.0) -0.45 else PI - 0.15), (if (a > 0.0) 0.15 else PI + 0.45), BUTTER, 2.6)
        }
    }
}
// 彈簧

fun Art.fo_tramp(t: Double, eat: Boolean) {
    val st = sin(t * 7.0) * 4.0
    a(-8.0 + st, 8.0 - st).each { x ->
        vol(rgb(0xC9D2DC), 3.4, pBox(x - 8.0, 25.0, 17.0, 4.5, 2.0), VP(d = 1.5))
        val p = mutableListOf<DoubleArray>()
        for (i in rng(0.0, 6.0)) p.push(a(x + (if (t(i % 2.0)) 5.0 else -5.0), 24.0 - i * 2.4))
        line(p, INK, 4.6)
        line(p, BUTTER, 2.4)
    }
    ctx.save()
    ctx.translate(0.0, -9.0 - abs(sin(t * 7.0)) * 3.0)
    sleeper(t, SO(pj = rgb(0x5FCFAE), pat = "stripe", pc = rgb(0xD3FFF0), skin = rgb(0xF0C0B0), hair = "curl", hc = rgb(0xE0793A), iris = rgb(0x4FB9D8), dry = true, top = {
        vol(JAM, 3.4, pBox(-20.0, -25.0, 40.0, 6.5, 3.0), VP(d = 2.0))
        star(3.0, -21.8, 3.4, rgb(0xFFFFFF))
    }))
    ctx.restore()
}

fun Art.fo_umbrella(t: Double, k: String, eat: Boolean) {
    sleeper(t, SO(pj = rgb(0xFFD95E), pat = "check", pc = rgb(0xFFE99A), skin = rgb(0xA6C8E8), noHair = true, top = {
        vol(rgb(0xFFD95E), 4.4, { q ->
            q.moveTo(-22.0, -4.0)
            q.bezierCurveTo(-28.0, -46.0, 26.0, -46.0, 23.0, -20.0)
            q.quadraticCurveTo(0.0, -29.0, -11.0, -14.0)
            q.quadraticCurveTo(-12.0, -6.0, -22.0, -4.0)
        }, VP(d = 4.0))
        circ(-15.0, -26.0, 2.0, rgb(0xFFFFFF), 2.0)
    }))
    if (k == "umbrella") {
        ctx.save()
        ctx.translate(24.0, 2.0)
        ctx.rotate(1.12 + sin(t * 3.5) * 0.05)
        line(listOf(a(0.0, 26.0), a(0.0, -10.0)), INK, 6.0)
        line(listOf(a(0.0, 26.0), a(0.0, -10.0)), rgb(0xC58A52), 2.8)
        val C = listOf(rgb(0xEF5B6B), rgb(0xFFFFFF), rgb(0xEF5B6B), rgb(0xFFFFFF), rgb(0xEF5B6B))
        vol(rgb(0xEF5B6B), 5.0, { q ->
            q.moveTo(-31.0, -4.0)
            q.bezierCurveTo(-28.0, -40.0, 28.0, -40.0, 31.0, -4.0)
            for (i in rng(0.0, 5.0)) q.quadraticCurveTo(31.0 - i * 12.4 - 6.2, -12.0, 31.0 - (i + 1.0) * 12.4, -4.0)
            q.closePath()
        }, VP(d = 5.0, inn = {
            listOf(a(-18.6, -6.2), a(6.2, 18.6)).each { a ->
                ctx.beginPath()
                ctx.moveTo(0.0, -34.0)
                ctx.quadraticCurveTo(a[0], -24.0, a[0], 0.0)
                ctx.lineTo(a[1], 0.0)
                ctx.quadraticCurveTo(a[1], -24.0, 0.0, -34.0)
                ctx.fillStyle = rgb(0xFFFFFF)
                ctx.fill()
            }
        }))
        circ(0.0, -34.0, 3.0, BUTTER, 3.0)
        ctx.restore()
    }
}

fun Art.fo_cloud(t: Double, eat: Boolean) {
    ctx.save()
    ctx.translate(0.0, -13.0 + sin(t * 3.5) * 2.0)
    sleeper(t, SO(pj = rgb(0x8FC7EE), pat = "star", pc = rgb(0xFFFFFF), skin = rgb(0xE0D0F8), cap = rgb(0x5A8FD0), noFeet = true, eyes = "shut"))
    ctx.restore()
    ctx.save()
    ctx.translate(0.0, sin(t * 3.5) * 2.0)
    val Q = listOf(a(-24.0, 14.0, 9.0), a(24.0, 14.0, 9.0), a(-12.0, 8.0, 10.0), a(12.0, 9.0, 11.0), a(0.0, 14.0, 13.0))
    Q.each { q -> circ(q[0], q[1], q[2] + 2.4, rgb(0x5A78B0)) }
    Q.eachI { q, i -> circ(q[0], q[1], q[2], (if (i < 2.0) rgb(0xDBE8FF) else rgb(0xFFFFFF))) }
    listOf(a(-14.0, 5.0, 6.0), a(10.0, 6.0, 7.0)).each { q -> arc(q[0], q[1], q[2], 3.5, 4.9, rgb(0xCFE0FF), 2.4) }
    circ(-9.0, 14.0, 1.4, INK)
    circ(1.0, 14.0, 1.4, INK)
    arc(-4.0, 15.5, 2.2, 0.2, 2.9, INK, 1.5)
    ell(-13.0, 17.0, 2.4, 1.5, rgba(0xFF7896, 0.5))
    ell(5.0, 17.0, 2.4, 1.5, rgba(0xFF7896, 0.5))
    ctx.restore()
}

fun Art.fo_snore(t: Double, eat: Boolean) {
    sleeper(t, SO(pj = rgb(0x7A86E0), pat = "star", pc = rgb(0xFFE9A8), skin = rgb(0xC9B8F0), hair = "mop", hc = rgb(0x3F5A9A), eyes = "shut", dry = true, top = {
        vol(rgb(0x4A3A8A), 4.0, pBox(-20.0, -20.0, 42.0, 11.5, 5.5), VP(d = 3.0))
        a(-1.0, 12.0).each { x -> arc(x, -15.5, 3.6, 0.2, 2.9, rgb(0xFFE9A8), 2.0) }
        line(listOf(a(-19.0, -15.0), a(-23.0, -18.0)), INK, 3.0)
    }))
    val r = 7.0 + sin(t * 3.5) * 5.0
    circ(17.0 + r * 0.8, -4.0 - r * 0.4, r, rgba(0xBEEBFF, 0.55), 2.6)
    arc(17.0 + r * 0.8, -4.0 - r * 0.4, r * 0.6, 3.5, 4.6, rgb(0xFFFFFF), 2.4)
}

fun Art.fo_milk(t: Double, eat: Boolean) {
    sleeper(t, SO(pj = rgb(0xFFFFFF), pat = "cow", pc = rgb(0x5B4A66), skin = rgb(0xF3C9B6), noHair = true, arm2 = true, top = {
        vol(rgb(0xFFFFFF), 4.4, { q ->
            q.moveTo(-21.0, -6.0)
            q.bezierCurveTo(-28.0, -44.0, 26.0, -44.0, 22.0, -18.0)
            q.quadraticCurveTo(0.0, -27.0, -11.0, -15.0)
            q.closePath()
        }, VP(d = 4.0, inn = {
            ell(-10.0, -31.0, 7.0, 5.0, rgb(0x5B4A66))
            ell(13.0, -28.0, 5.0, 4.0, rgb(0x5B4A66))
        }))
        a(-1.0, 1.0).each { a ->
            vol(rgb(0xFFD3A0), 3.4, pPoly(listOf(a(a * 8.0, -35.0), a(a * 14.0, -35.0), a(a * 13.0, -44.0))), VP(d = 1.5))
            vol(rgb(0xFFFFFF), 3.6, pEll(a * 22.0, -29.0, 6.5, 4.0, a * 0.5), VP(d = 2.0))
        }
    }))
    vol(rgb(0xE8F6FF), 4.0, pPoly(listOf(a(14.0, -6.0), a(34.0, -6.0), a(31.0, 17.0), a(17.0, 17.0))), VP(d = 3.0, inn = {
        ctx.fillStyle = rgb(0xFFFFFF)
        ctx.fillRect(12.0, 0.0 + sin(t * 7.0), 24.0, 20.0)
        ctx.fillStyle = rgb(0xFFD9E4)
        ctx.fillRect(12.0, 7.0, 24.0, 5.0)
    }))
    line(listOf(a(27.0, 2.0), a(32.0, -17.0)), INK, 5.0)
    line(listOf(a(27.0, 2.0), a(32.0, -17.0)), JAM, 2.6)
    hand(15.0, 7.0, 0.1, rgb(0xF3C9B6))
    a(0.0, 1.0).each { i ->
        val q = (t / F_LOOP + i / 2.0) % 1.0
        ctx.globalAlpha = sin(q * PI) * 0.8
        arc(19.0 + i * 8.0, -14.0 - q * 14.0, 3.4, (if (t(i)) 1.5 else -1.5), (if (t(i)) 4.6 else 1.6), rgb(0xFFFFFF), 2.6)
        ctx.globalAlpha = 1.0
    }
}

fun Art.fo_ghost(t: Double, eat: Boolean) {
    val w = sin(t * 7.0) * 2.0
    a(-7.0, 8.0).eachI { x, i -> vol(rgb(0xA9D8C4), 3.6, pEll(x + (if (t(i)) -w else w) * 1.6, 27.0, 6.5, 3.6), VP(d = 2.0)) }
    hand(25.0, 3.0 + w * 0.5, 0.0, rgb(0xA9D8C4))
    vol(rgb(0xF7F5FF), 5.0, { q ->
        q.moveTo(-21.0, 23.0)
        q.bezierCurveTo(-26.0, 0.0, -24.0, -38.0, 2.0, -38.0)
        q.bezierCurveTo(22.0, -38.0, 21.0, -16.0, 21.0, -6.0)
        q.quadraticCurveTo(31.0, -2.0, 29.0, 6.0)
        q.quadraticCurveTo(22.0, 10.0, 22.0, 22.0 + w)
        q.quadraticCurveTo(17.0, 27.0, 13.0, 21.0 + w)
        q.quadraticCurveTo(7.0, 28.0, 1.0, 22.0 - w)
        q.quadraticCurveTo(-5.0, 28.0, -10.0, 22.0 - w)
        q.quadraticCurveTo(-15.0, 28.0, -21.0, 23.0)
    }, VP(d = 7.0, inn = {
        listOf(a(-14.0, -24.0), a(10.0, -31.0), a(-15.0, 4.0), a(3.0, 10.0), a(14.0, 14.0), a(-4.0, -33.0), a(-9.0, 17.0)).eachI { p, i -> star(p[0], p[1], 3.4, (if (t(i % 2.0)) rgb(0xFFD9E4) else rgb(0xCFE0FF))) }
        a(-10.0, 4.0).each { a ->
            ctx.beginPath()
            ctx.moveTo(a, 24.0)
            ctx.quadraticCurveTo(a - 3.0, 12.0, a + 2.0, 2.0)
            ctx.strokeStyle = rgba(0x6E5AAA, 0.25)
            ctx.lineWidth = 2.6
            ctx.stroke()
        }
    }))
    listOf(a(-1.0, 6.2), a(12.0, 5.4)).each { q ->
        ell(q[0], -14.0, q[1] - 1.0, q[1], rgb(0x4A3A6A), 2.4)
        circ(q[0] + 1.0, -13.0, 2.7, rgb(0xFFE08A))
        circ(q[0] + 1.6, -12.8, 1.2, INK)
    }
    ell(-9.0, -5.0, 4.0, 2.4, rgba(0xFF7896, 0.5))
    ell(18.0, -6.0, 2.6, 2.0, rgba(0xFF7896, 0.5))
    ell(6.0, -3.0, 3.4, (if (t(eat)) 2.0 + abs(sin(t * 7.0)) * 3.4 else 2.4), rgb(0x4A3A6A))
    at(-7.0, -36.0, 0.5) {
        poly(listOf(a(0.0, 0.0), a(-13.0, -9.0), a(-13.0, 8.0)), JAM, 6.0)
        poly(listOf(a(0.0, 0.0), a(13.0, -9.0), a(13.0, 8.0)), JAM, 6.0)
        circ(0.0, 0.0, 4.0, BUTTER, 5.0)
    }
}

fun Art.fo_music(t: Double, eat: Boolean) {
    sleeper(t, SO(pj = rgb(0xC9A0E8), pat = "dot", pc = rgb(0xFFFFFF), skin = rgb(0xA8C4F0), hair = "bun", hc = rgb(0xD0608A), iris = rgb(0xA884EC), dry = true, arm2 = true))
    vol(rgb(0xC9704A), 4.4, pBox(9.0, 3.0, 26.0, 18.0, 3.0), VP(d = 4.0, inn = {
        ctx.fillStyle = BUTTER
        ctx.fillRect(9.0, 9.0, 26.0, 2.6)
    }))
    star(22.0, 16.0, 3.6, BUTTER, 2.0)
    ctx.save()
    ctx.translate(36.0, 13.0)
    ctx.rotate(t * 3.5)
    line(listOf(a(0.0, 0.0), a(0.0, -7.0)), INK, 5.0)
    line(listOf(a(0.0, 0.0), a(0.0, -7.0)), rgb(0xC9D2DC), 2.4)
    circ(0.0, -7.0, 2.6, JAM, 2.4)
    ctx.restore()
    at(22.0, -5.0, 0.5) {
        ctx.scale((if (cos(t * 3.5) >= 0.0) 1.0 else -1.0), 1.0)
        line(listOf(a(0.0, 16.0), a(0.0, 6.0)), INK, 4.0)
        vol(rgb(0xFFC2D6), 4.0, pPoly(listOf(a(0.0, -6.0), a(13.0, 8.0), a(-13.0, 8.0))), VP(d = 3.0))
        circ(0.0, -10.0, 6.0, rgb(0xFFE6D0), 4.0)
        line(listOf(a(-3.0, -6.0), a(-12.0, -13.0)), INK, 4.0)
    }
    hand(11.0, 12.0, 0.1, rgb(0xA8C4F0))
    a(0.0, 1.0, 2.0).each { i ->
        val q = (t / F_LOOP + i / 3.0) % 1.0
        val x = 24.0 + sin(q * 6.0 + i) * 9.0
        val y = -14.0 - q * 34.0
        ctx.globalAlpha = sin(q * PI)
        ell(x, y, 3.4, 2.6, INK, 0.0, -0.3)
        line(listOf(a(x + 3.0, y), a(x + 3.0, y - 9.0), a(x + 7.0, y - 7.0)), INK, 2.2)
        ctx.globalAlpha = 1.0
    }
}

fun Art.fo_bed(t: Double, eat: Boolean) {
    fun wood(a: Double, b: Double, w: Double, h: Double, c: Int = rgb(0xC58A52)) {
        vol(or(c) { rgb(0xC58A52) }, 4.4, pBox(a, b, w, h, 3.0), VP(d = 3.0))
    }
    wood(-40.0, -20.0, 8.0, 42.0)
    circ(-36.0, -22.0, 4.6, rgb(0xE0A868), 3.4)
    vol(rgb(0xFFFFFF), 4.0, pEll(-22.0, -2.0, 13.0, 8.0, -0.25), VP(d = 3.0))
    ctx.save()
    ctx.translate(-9.0, -13.0)
    ctx.scale(0.92, 0.92)
    sleeper(t, SO(pj = rgb(0xEF8A5B), pat = "check", pc = rgb(0xFFB48A), skin = rgb(0xC4D39A), noFeet = true, cap = rgb(0x3F8F7A), hair = "mop", hc = rgb(0x8A4A2A)))
    ctx.restore()
    vol(rgb(0x8FB8F0), 5.0, { q ->
        q.moveTo(-28.0, 5.0)
        q.quadraticCurveTo(-8.0, -3.0, 10.0, 3.0)
        q.quadraticCurveTo(26.0, 0.0, 40.0, 6.0)
        q.lineTo(40.0, 20.0)
        q.lineTo(-30.0, 20.0)
        q.closePath()
    }, VP(d = 5.0, inn = {
        for (i in rng(0.0, 4.0)) {
            for (j in rng(0.0, 2.0)) {
                if (t((i + j) % 2.0)) {
                    ctx.fillStyle = rgba(0xFFFFFF, 0.55)
                    ctx.fillRect(-30.0 + i * 18.0, 1.0 + j * 10.0, 18.0, 10.0)
                }
            }
        }
    }))
    wood(-41.0, 17.0, 84.0, 7.0)
    wood(37.0, -4.0, 8.0, 28.0)
    circ(41.0, -6.0, 4.4, rgb(0xE0A868), 3.4)
    a(-29.0, 31.0).each { x ->
        vol(rgb(0x5B4A66), 4.0, pCirc(x, 28.0, 7.0), VP(d = 3.0))
        ctx.save()
        ctx.translate(x, 28.0)
        ctx.rotate(t * 3.5)
        a(0.0, 1.571).each { a -> line(listOf(a(cos(a) * 4.0, sin(a) * 4.0), a(-cos(a) * 4.0, -sin(a) * 4.0)), rgb(0xC9D2DC), 1.8) }
        ctx.restore()
        circ(x, 28.0, 1.8, BUTTER)
    }
    a(0.0, 1.0).each { i -> line(listOf(a(-46.0 - i * 2.0, 6.0 + i * 9.0), a(-54.0 - i, 6.0 + i * 9.0)), rgba(0xFFFFFF, 0.7), 2.6) }
}

fun Art.fo_duke(t: Double, eat: Boolean) {
    val w = sin(t * 3.5) * 2.0
    vol(rgb(0x4A2A6A), 5.0, { q ->
        q.moveTo(-10.0, -6.0)
        q.bezierCurveTo(-34.0, 2.0, -36.0, 18.0, -33.0 + w, 28.0)
        q.lineTo(-22.0, 24.0)
        q.lineTo(-14.0 + w, 29.0)
        q.lineTo(0.0, 24.0)
        q.lineTo(12.0, 28.0)
        q.lineTo(14.0, -4.0)
        q.closePath()
    }, VP(d = 5.0))
    sleeper(t, SO(pj = rgb(0x3B4A9A), pat = "star", pc = rgb(0xFFE08A), skin = rgb(0xD5D0EE), belly = true, bare = true, eyes = "awake", iris = rgb(0xEF5B8B), dry = true, arm1 = true, hair = "slick", hc = rgb(0x3A2A5A), top = {
        ell(-1.5, -4.6, 5.4, 1.8, rgba(0x5A328C, 0.45))
        ell(12.5, -4.8, 4.6, 1.7, rgba(0x5A328C, 0.45))
        vol(rgb(0x3B2A6A), 4.0, pPoly(listOf(a(-13.0, -33.0), a(-10.0, -56.0), a(13.0, -58.0), a(14.0, -34.0))), VP(d = 4.0, inn = {
            ctx.fillStyle = BUTTER
            ctx.fillRect(-20.0, -41.0, 40.0, 4.5)
        }))
        vol(rgb(0x3B2A6A), 4.0, pEll(1.0, -33.0, 22.0, 4.4, -0.03), VP(d = 2.0))
        star(3.0, -48.0, 4.0, rgb(0xFFE08A))
    }))
    vol(rgb(0xFFFFFF), 3.4, pPoly(listOf(a(1.0, 9.0), a(-10.0, 6.0), a(-9.0, 15.0), a(1.0, 11.0), a(11.0, 15.0), a(12.0, 6.0))), VP(d = 2.0))
    vol(JAM, 3.0, pCirc(1.0, 10.5, 3.6), VP(d = 2.0))
    line(listOf(a(30.0, 27.0), a(30.0, -22.0)), INK, 6.6)
    line(listOf(a(30.0, 27.0), a(30.0, -22.0)), BUTTER, 3.0)
    ctx.save()
    ctx.translate(31.0, -30.0)
    vol(rgb(0xFFE07A), 4.0, { q ->
        q.arc(0.0, 0.0, 10.0, 0.9, 5.4)
        q.quadraticCurveTo(-3.0, -1.0, 6.3, 7.8)
    }, VP(d = 3.0))
    star(4.0, 0.0, 4.0, rgb(0xFFFFFF), 2.4)
    ctx.restore()
    hand(27.0, 8.0, 0.2, rgb(0xD5D0EE))
}

fun Art.fo_boss(t: Double, eat: Boolean) {
    sleeper(t, SO(pj = rgb(0x8D6BD0), pat = "star", pc = rgb(0xC3A8F5), skin = rgb(0xA9D0B8), cap = rgb(0xC9405E), belly = true, bare = true, arm1 = true))
    vol(rgb(0xFFFFFF), 4.0, { c ->
        c.moveTo(-10.0, 1.0)
        c.quadraticCurveTo(3.0, 6.0, 15.0, 1.0)
        c.quadraticCurveTo(18.0, 21.0, 3.0, 22.0)
        c.quadraticCurveTo(-12.0, 21.0, -10.0, 1.0)
    }, VP(d = 3.0))
    at(3.0, 12.0, 0.46) { ICON.fruit(0.8) }
    vol(rgb(0xA9D0B8), 4.0, pEll(24.0, 9.0, 6.0, 5.0), VP(d = 2.0))
    line(listOf(a(28.0, 17.0), a(28.0, -14.0)), INK, 7.0)
    line(listOf(a(28.0, 17.0), a(28.0, -12.0)), rgb(0xDFE6EE), 3.4)
    shape(rgb(0xDFE6EE), 4.0) { c ->
        c.moveTo(22.0, -27.0)
        c.lineTo(22.0, -16.0)
        c.quadraticCurveTo(28.0, -9.0, 34.0, -16.0)
        c.lineTo(34.0, -27.0)
        c.lineTo(31.0, -27.0)
        c.lineTo(31.0, -18.0)
        c.lineTo(29.5, -18.0)
        c.lineTo(29.5, -27.0)
        c.lineTo(26.5, -27.0)
        c.lineTo(26.5, -18.0)
        c.lineTo(25.0, -18.0)
        c.lineTo(25.0, -27.0)
        c.closePath()
    }
    circ(-13.0, 24.0, 2.0, rgb(0xFFE3A8))
    circ(8.0, 27.0, 1.8, rgb(0xFFE3A8))
    vol(BUTTER, 3.5, pPoly(listOf(a(-9.0, -25.0), a(-11.0, -33.0), a(-4.0, -29.0), a(0.0, -36.0), a(4.0, -29.0), a(11.0, -33.0), a(9.0, -25.0))), VP(d = 2.0))
}
