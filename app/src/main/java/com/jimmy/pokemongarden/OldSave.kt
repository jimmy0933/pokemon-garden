package com.jimmy.pokemongarden

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONArray
import org.json.JSONException
import java.io.File

/**
 * 7.0 以前遊戲是網頁做的，進度存在網頁儲存空間。升級後第一次開啟時，
 * 用看不見的空白頁把它讀出來；只做這一次，之後遊戲完全不使用網頁元件。
 */
object OldSave {
    /** done(讀取是否完成, 舊存檔內容)。全新安裝時立刻回報沒有舊進度。 */
    @SuppressLint("SetJavaScriptEnabled")
    fun read(c: Context, done: (Boolean, String?) -> Unit) {
        if (!File(c.applicationInfo.dataDir, "app_webview").exists()) return done(true, null)
        val h = Handler(Looper.getMainLooper()); var end = false; var web: WebView? = null
        fun finish(ok: Boolean, s: String?) { if (end) return; end = true; h.removeCallbacksAndMessages(null); h.post { web?.destroy() }; done(ok, s) }
        try {
            web = WebView(c).apply {
                settings.javaScriptEnabled = true; settings.domStorageEnabled = true
                webViewClient = object : WebViewClient() { override fun onPageFinished(v: WebView, url: String?) { v.evaluateJavascript("localStorage.getItem('nightsnack_v1')") { finish(true, unquote(it)) } } }
                loadUrl("file:///android_asset/index.html")
            }
            h.postDelayed({ finish(false, null) }, 5000)
        } catch (e: RuntimeException) { finish(false, null) }
    }
    /** evaluateJavascript 回傳的是 JSON 字串，還原成原本的文字。 */
    fun unquote(s: String?): String? = try { JSONArray("[$s]").let { if (it.length() == 0 || it.isNull(0)) null else it.getString(0) } } catch (e: JSONException) { null }
}
