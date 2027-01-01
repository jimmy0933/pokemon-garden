@file:OptIn(ExperimentalContracts::class)

package com.jimmy.pokemongarden

import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

// 共用小工具。遊戲裡的座標與數值一律用 Double，格子索引也可以直接拿 Double 來取值。

const val TAU = Math.PI * 2
const val PI = Math.PI

fun rgb(c: Int): Int = c or (0xFF shl 24)
fun rgba(c: Int, a: Double): Int = (c and 0xFFFFFF) or ((a * 255 + .5).toInt() shl 24)
fun alphaOf(c: Int) = c ushr 24
fun mix(a: Int, b: Int, q: Double): Int {
    fun ch(s: Int) = ((a shr s and 255) + ((b shr s and 255) - (a shr s and 255)) * q + .5).toInt().coerceIn(0, 255) shl s
    return ch(0) or ch(8) or ch(16) or ch(24)
}

val INK = rgb(0x2D1B3D)
val CREAM = rgb(0xFFF4DC)
val BUTTER = rgb(0xFFC94A)
val JAM = rgb(0xEF5B6B)
val MINT = rgb(0x5FCFAE)
val SKY = rgb(0x6AA8F0)
val GRAPE = rgb(0xA884EC)
val LEAF = rgb(0x6CB85A)
val LEAF2 = rgb(0x4C9A55)
val STEM = rgb(0x5AA653)
val gold = rgb(0xFFC94A)

// 「有沒有值」的判斷
fun t(v: Boolean) = v
fun t(v: Double) = v != 0.0 && !v.isNaN()
fun t(v: String?): Boolean { contract { returns(true) implies (v != null) }; return !v.isNullOrEmpty() }
fun t(v: Any?): Boolean { contract { returns(true) implies (v != null) }; return v != null }
inline fun or(v: Double, b: () -> Double) = if (t(v)) v else b()
inline fun <T : Any> or(v: T?, b: () -> T): T = v ?: b()

fun s(v: Double): String = if (v == floor(v) && v < 1e15 && v > -1e15) v.toLong().toString() else v.toString()
fun s(v: Any?): String = v.toString()
fun num(v: String): Double = v.toDoubleOrNull() ?: 0.0
fun fix(v: Double, n: Int): String = if (n == 0) s(jround(v)) else String.format(java.util.Locale.US, "%.${n}f", v)

fun clamp(v: Double, a: Double, b: Double) = max(a, min(b, v))
fun jround(v: Double) = floor(v + .5)
fun min(a: Double, b: Double, vararg c: Double): Double = c.fold(min(a, b)) { x, y -> min(x, y) }
fun max(a: Double, b: Double, vararg c: Double): Double = c.fold(max(a, b)) { x, y -> max(x, y) }
fun shr(a: Double, b: Double) = (a.toInt() shr b.toInt()).toDouble()
fun pow(a: Double, b: Double) = Math.pow(a, b)
fun rnd() = Random.nextDouble()
fun back(t: Double) = 1 + 2.7 * pow(t - 1, 3.0) + 1.7 * pow(t - 1, 2.0)

fun a(vararg v: Double) = v
class Rng(private var i: Double, private val end: Double) : Iterator<Double> {
    override fun hasNext() = i < end
    override fun next(): Double { val v = i; i += 1.0; return v }
}
fun rng(a: Double, b: Double) = Rng(a, b)

operator fun DoubleArray.get(i: Double) = this[i.toInt()]
operator fun <T> List<T>.get(i: Double) = this[i.toInt()]
operator fun <T> Array<T>.get(i: Double) = this[i.toInt()]
operator fun <T> MutableList<T>.set(i: Double, v: T) { this[i.toInt()] = v }
val DoubleArray.len get() = size.toDouble()
val List<*>.len get() = size.toDouble()
val String.len get() = length.toDouble()
inline fun DoubleArray.each(f: (Double) -> Unit) = forEach(f)
inline fun DoubleArray.eachI(f: (Double, Double) -> Unit) = forEachIndexed { i, v -> f(v, i.toDouble()) }
inline fun <T> List<T>.each(f: (T) -> Unit) { for (v in this) f(v) }
inline fun <T> List<T>.eachI(f: (T, Double) -> Unit) { var i = 0; while (i < size) { f(this[i], i.toDouble()); i++ } }
inline fun <T, R> List<T>.mp(f: (T) -> R) = map(f)
inline fun <T> List<T>.flt(f: (T) -> Boolean) = filter(f)
fun <T> MutableList<T>.push(vararg v: T) { addAll(v) }
fun <K> Map<K, *>.ks() = keys.toList()
