package com.jimmy.pokemongarden

import android.content.res.AssetManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory

/** 場景用的立體圖：20 個戰場的地面與花台、夜景（assets/e，由 tools/models 的 board.py、night.py 算出來）。 */
object Env {
    private lateinit var am: AssetManager
    fun open(a: AssetManager) { am = a }
    fun raw(path: String): Bitmap = am.open(path).use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inScaled = false }) }!!
    /** 讀進來時就縮到差不多要用的寬度。 */
    fun load(n: String, px: Double): Bitmap {
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }; am.open("e/$n.webp").use { BitmapFactory.decodeStream(it, null, o) }
        var s = 1; while (o.outWidth / (s * 2) >= px) s *= 2; return am.open("e/$n.webp").use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = s; inScaled = false }) }!!
    }
}
