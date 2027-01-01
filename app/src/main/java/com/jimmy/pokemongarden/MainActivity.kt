package com.jimmy.pokemongarden

import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.graphics.Canvas
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import android.view.Choreographer
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager

/** 遊戲畫面：每次螢幕更新就算一步、畫一格，由 GPU 加速。 */
@SuppressLint("ViewConstructor")
class GameView(ctx: Context, private val game: Game) : View(ctx), Choreographer.FrameCallback {
    private var last = 0L; private var run = false
    fun start() { if (run) return; run = true; last = 0L; game.synth.start(); Choreographer.getInstance().postFrameCallback(this) }
    fun stop() { run = false; Choreographer.getInstance().removeFrameCallback(this); game.synth.stop() }
    override fun doFrame(now: Long) { if (!run) return; if (last != 0L) game.update(minOf(.05, (now - last) / 1e9)); last = now; invalidate(); Choreographer.getInstance().postFrameCallback(this) }
    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) = game.resize(w, h)
    override fun onDraw(c: Canvas) = game.draw(c)
    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(e: MotionEvent): Boolean {
        val i = e.actionIndex
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> game.down(e.getPointerId(i), e.getX(i).toDouble(), e.getY(i).toDouble())
            MotionEvent.ACTION_MOVE -> for (j in 0 until e.pointerCount) game.move(e.getPointerId(j), e.getX(j).toDouble(), e.getY(j).toDouble())
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> game.up(e.getPointerId(i), e.getX(i).toDouble(), e.getY(i).toDouble())
            MotionEvent.ACTION_CANCEL -> for (j in 0 until e.pointerCount) game.cancel(e.getPointerId(j))
        }
        return true
    }
}

class MainActivity : Activity(), Host {
    private var view: GameView? = null
    private var game: Game? = null
    private var shown = false
    private lateinit var link: NetLink
    private lateinit var voice: Voice
    private lateinit var castLock: WifiManager.MulticastLock
    private lateinit var wifiLock: WifiManager.WifiLock
    private val prefs by lazy { getSharedPreferences("garden", MODE_PRIVATE) }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(INK)); fastest()
        link = NetLink { type, data -> ui { it.onNet(type, data ?: "") } }
        voice = Voice(applicationContext) { type, id -> ui { it.onVoice(type, id) } }
        val wm = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        castLock = wm.createMulticastLock("garden").apply { setReferenceCounted(false) }
        @Suppress("DEPRECATION") val mode = if (Build.VERSION.SDK_INT >= 29) WifiManager.WIFI_MODE_FULL_LOW_LATENCY else WifiManager.WIFI_MODE_FULL_HIGH_PERF
        wifiLock = wm.createWifiLock(mode, "garden").apply { setReferenceCounted(false) }
        // 7.0 以前的進度存在網頁版裡，第一次開啟時搬過來
        if (prefs.getBoolean(MOVED, false)) begin(prefs.getString(KEY, null))
        else OldSave.read(this) { ok, old ->
            if (isDestroyed) return@read; val now = prefs.getString(KEY, null); val pick = if (old != null && (now == null || Save.read(old).cleared >= Save.read(now).cleared)) old else now
            prefs.edit().apply { if (pick != null) putString(KEY, pick); if (ok) putBoolean(MOVED, true) }.apply(); begin(pick)
        }
        hideBars()
    }
    private fun begin(saved: String?) {
        Chars.open(assets); val mb = (getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).memoryClass / 2; val g = Game(this, saved, mb.coerceIn(56, 150).toLong() shl 20); game = g
        view = GameView(this, g).also { setContentView(it); if (shown) it.start() }
    }
    /** 網路和語音的回報都在別的執行緒，統一回到畫面執行緒處理。 */
    private fun ui(fn: (Game) -> Unit) = runOnUiThread { if (!isDestroyed) game?.let(fn) }

    /** 螢幕支援 90／120 Hz 時用最高的更新率。 */
    private fun fastest() {
        @Suppress("DEPRECATION") val d = windowManager.defaultDisplay; val cur = d.mode
        d.supportedModes.filter { it.physicalWidth == cur.physicalWidth && it.physicalHeight == cur.physicalHeight }.maxByOrNull { it.refreshRate }?.let { m -> window.attributes = window.attributes.apply { preferredDisplayModeId = m.modeId } }
    }
    @Suppress("DEPRECATION")
    private fun hideBars() { window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION }

    // 對戰時不讓 Wi-Fi 進省電模式（會延遲），並允許收廣播封包
    private fun locks(on: Boolean) {
        try { if (on != castLock.isHeld) { if (on) castLock.acquire() else castLock.release() }; if (on != wifiLock.isHeld) { if (on) wifiLock.acquire() else wifiLock.release() } } catch (e: RuntimeException) { /* 沒有 Wi-Fi 硬體也能單人玩 */ }
    }
    override fun netHost() { locks(true); link.host() }
    override fun netFind() { locks(true); link.find() }
    override fun netJoin(ip: String) { locks(true); link.join(ip) }
    override fun netSend(s: String) = link.send(s)
    override fun netClose() { link.close(); locks(false) }
    override fun netIp(): String = NetLink.myIp() ?: ""
    override fun say(id: String, text: String, pitch: Double, rate: Double) = voice.speak(id, text, pitch.toFloat(), rate.toFloat())
    override fun hushVoice() = voice.stop()
    override fun store(json: String) { prefs.edit().putString(KEY, json).apply() }

    override fun onWindowFocusChanged(f: Boolean) { super.onWindowFocusChanged(f); if (f) hideBars() }
    override fun onPause() { super.onPause(); shown = false; game?.hide(); voice.stop(); view?.stop() }
    override fun onResume() { super.onResume(); shown = true; view?.start() }
    override fun onDestroy() { link.close(); locks(false); voice.close(); super.onDestroy() }
    override fun onTrimMemory(level: Int) { super.onTrimMemory(level); if (level >= 40) game?.let { it.sprites.clear(); it.scenes.clear() } }
    @Deprecated("返回鍵") override fun onBackPressed() { if (game?.back() != true) @Suppress("DEPRECATION") super.onBackPressed() }

    companion object { private const val KEY = "save"; private const val MOVED = "moved" }
}
