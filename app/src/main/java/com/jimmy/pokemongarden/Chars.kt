package com.jimmy.pokemongarden

import android.content.res.AssetManager
import android.graphics.BitmapFactory
import kotlin.math.min

/**
 * 角色的立體圖（tools/models 裡的 3D 模型算出來的）。
 * index.txt 每行是：檔名 x y 寬 高，位置用遊戲座標。
 */
object Chars {
    private class Box(val dir: String, val x: Float, val y: Float, val w: Float, val h: Float)
    private lateinit var am: AssetManager
    private var idx: Map<String, Box> = emptyMap()
    private val stills = object : LinkedHashMap<String, Sprite>(32, .75f, true) { override fun removeEldestEntry(e: MutableMap.MutableEntry<String, Sprite>) = size > 24 }

    fun open(a: AssetManager) {
        am = a; if (idx.isNotEmpty()) return
        idx = listOf("c", "e").flatMap { d -> am.open("$d/index.txt").bufferedReader().readLines().filter { it.isNotBlank() }.map { s -> val p = s.split(' '); p[0] to Box(d, p[1].toFloat(), p[2].toFloat(), p[3].toFloat(), p[4].toFloat()) } }.toMap(); Env.open(a); Skins.open()
    }
    fun has(n: String) = idx.containsKey(n)

    /** q = 每個遊戲單位要幾個像素；用不到原圖的解析度時，讀進來就先縮小，省記憶體。 */
    fun load(n: String, q: Double): Sprite {
        val b = idx.getValue(n); val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }; am.open("${b.dir}/$n.webp").use { BitmapFactory.decodeStream(it, null, o) }
        val k = min(1.0, q * b.w / o.outWidth); o.inJustDecodeBounds = false; if (k < .9) { o.inScaled = true; o.inDensity = 10000; o.inTargetDensity = (10000 * k).toInt() } else o.inScaled = false
        val m = am.open("${b.dir}/$n.webp").use { BitmapFactory.decodeStream(it, null, o) }!!; m.setHasMipMap(true); m.prepareToDraw(); return Sprite(m, b.x, b.y, b.w, b.h)
    }
    /** 畫進另一張圖裡時用，直接讀。 */
    fun still(n: String): Sprite = synchronized(stills) { stills.getOrPut(n) { load(n, 9.0) } }
}
