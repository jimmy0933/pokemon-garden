package com.jimmy.pokemongarden

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/** 即時合成的音效與音樂：每個聲音是一個振盪器加上快起慢落的音量曲線。 */
class Synth {
    private class Note(val at: Long, val len: Int, val f1: Double, val f2: Double, val type: Char, val vol: Double) { var ph = 0.0 }
    private val notes = ArrayList<Note>()
    private val lock = Object()
    @Volatile private var run = false
    private var th: Thread? = null
    private var pos = 0L

    /** 目前播到第幾秒。 */
    val time: Double get() = synchronized(lock) { pos.toDouble() / RATE }

    fun tone(f: Double, dur: Double, type: String, vol: Double, f2: Double, at: Double) {
        if (vol <= 0) return
        synchronized(lock) { if (notes.size < 64) notes.add(Note(pos + (max(0.0, at) * RATE).toLong(), ((dur + .02) * RATE).toInt(), f, if (f2 > 0) f2 else f, type[1].let { if (type == "sine") 's' else if (type == "square") 'q' else 't' }, vol)) }
    }

    /** 算出接下來 n 個取樣點（測試時也用這裡）。 */
    fun mix(out: ShortArray, n: Int) {
        val buf = DoubleArray(n)
        synchronized(lock) {
            val it = notes.iterator()
            while (it.hasNext()) {
                val q = it.next(); if (q.at >= pos + n) continue
                for (i in max(0L, q.at - pos).toInt() until n) {
                    val k = pos + i - q.at; if (k >= q.len) break; val s = k.toDouble() / RATE; val dur = q.len.toDouble() / RATE - .02
                    val env = if (s < .01) q.vol * s / .01 else q.vol * (.0004 / q.vol).pow(min(1.0, (s - .01) / max(.001, dur - .01)))
                    q.ph += q.f1 * (q.f2 / q.f1).pow(min(1.0, s / dur)) / RATE; val p = q.ph - Math.floor(q.ph)
                    buf[i] += env * when (q.type) { 's' -> sin(p * 2 * PI); 'q' -> if (p < .5) 1.0 else -1.0; else -> 4 * abs(p - .5) - 1 }
                }
                if (pos + n >= q.at + q.len) it.remove()
            }
            pos += n
        }
        for (i in 0 until n) { val v = buf[i] * 1.25; out[i] = ((v / (1 + abs(v) * .35)) * 32000).toInt().coerceIn(-32767, 32767).toShort() }
    }

    fun start() {
        if (run) return; run = true
        th = Thread({
            android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_AUDIO); var tr: AudioTrack? = null
            try {
                val size = max(AudioTrack.getMinBufferSize(RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT), 2048)
                tr = AudioTrack.Builder().setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                    .setAudioFormat(AudioFormat.Builder().setSampleRate(RATE).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()).setBufferSizeInBytes(size).setTransferMode(AudioTrack.MODE_STREAM).build()
                tr.play(); val b = ShortArray(512); while (run) { mix(b, b.size); if (tr.write(b, 0, b.size) < 0) break }
            } catch (e: RuntimeException) { /* 沒有聲音裝置時安靜地玩 */ } finally { try { tr?.release() } catch (e: RuntimeException) { } }
        }, "synth").also { it.start() }
    }
    fun stop() { run = false; try { th?.join(300) } catch (e: InterruptedException) { }; th = null; synchronized(lock) { notes.clear() } }

    companion object { const val RATE = 44100 }
}
