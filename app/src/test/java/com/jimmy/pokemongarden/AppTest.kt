package com.jimmy.pokemongarden

import android.app.Activity
import android.os.Looper
import android.view.ViewGroup
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.util.concurrent.TimeUnit

/** App 本體：啟動、切到背景、返回鍵、舊進度搬移。 */
@RunWith(RobolectricTestRunner::class) @Config(sdk = [34])
class AppTest {
    @org.junit.Before fun clock() { org.robolectric.shadows.ShadowChoreographer.setPaused(true); org.robolectric.shadows.ShadowChoreographer.setFrameDelay(java.time.Duration.ofMillis(16)) }
    private fun view(a: Activity) = a.findViewById<ViewGroup>(android.R.id.content).getChildAt(0)
    private val prefs get() = RuntimeEnvironment.getApplication().getSharedPreferences("garden", 0)
    @Test fun fresh() {
        val c = Robolectric.buildActivity(MainActivity::class.java).setup(); val a = c.get(); assertTrue(view(a) is GameView); assertTrue(prefs.getBoolean("moved", false))
        shadowOf(Looper.getMainLooper()).idleFor(300, TimeUnit.MILLISECONDS); c.pause().resume().pause().stop().destroy()
    }
    /** 有舊網頁資料時先等它讀完；讀不到也要能照常進遊戲，下次再試。 */
    @Test fun oldDataTimeout() {
        File(RuntimeEnvironment.getApplication().applicationInfo.dataDir, "app_webview").mkdirs(); val c = Robolectric.buildActivity(MainActivity::class.java).setup(); val a = c.get(); assertNull(view(a))
        shadowOf(Looper.getMainLooper()).idleFor(6, TimeUnit.SECONDS); assertTrue(view(a) is GameView); assertFalse(prefs.getBoolean("moved", false)); c.pause().destroy()
    }
    @Test fun oldDataMoves() {
        File(RuntimeEnvironment.getApplication().applicationInfo.dataDir, "app_webview").mkdirs(); var got: Pair<Boolean, String?>? = null; OldSave.read(RuntimeEnvironment.getApplication()) { ok, s -> got = ok to s }; shadowOf(Looper.getMainLooper()).idleFor(6, TimeUnit.SECONDS); assertEquals(false to null, got)
    }
}
