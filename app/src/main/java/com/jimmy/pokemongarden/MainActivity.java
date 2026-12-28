package com.jimmy.pokemongarden;

import android.app.Activity;
import android.content.Context;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;

import org.json.JSONObject;

public class MainActivity extends Activity {
    private WebView web;
    private NetLink link;
    private Voice voice;
    private WifiManager.MulticastLock castLock;
    private WifiManager.WifiLock wifiLock;

    /** 給遊戲頁面用的連線介面；頁面只載入 App 內附的檔案。 */
    private class NetJs {
        @JavascriptInterface public void host() { locks(true); link.host(); }
        @JavascriptInterface public void find() { locks(true); link.find(); }
        @JavascriptInterface public void join(String ip) { locks(true); link.join(ip); }
        @JavascriptInterface public void send(String s) { link.send(s); }
        @JavascriptInterface public void close() { link.close(); locks(false); }
        @JavascriptInterface public String ip() { return NetLink.myIp(); }
    }

    private void toPage(String type, String data) {
        runOnUiThread(() -> { if (!isDestroyed()) web.evaluateJavascript("onNet(" + JSONObject.quote(type) + "," + JSONObject.quote(data) + ")", null); });
    }

    private void voiceToPage(String type, String id) {
        runOnUiThread(() -> { if (!isDestroyed()) web.evaluateJavascript("onVoice(" + JSONObject.quote(type) + "," + JSONObject.quote(id) + ")", null); });
    }

    /** 給角色介紹頁用的語音介面。 */
    private class TtsJs {
        @JavascriptInterface public void speak(String id, String text, float pitch, float rate) { voice.speak(id, text, pitch, rate); }
        @JavascriptInterface public void stop() { voice.stop(); }
    }

    // 對戰時不讓 Wi-Fi 進省電模式（會延遲），並允許收廣播封包
    private synchronized void locks(boolean on) {
        try {
            if (on != castLock.isHeld()) { if (on) castLock.acquire(); else castLock.release(); }
            if (on != wifiLock.isHeld()) { if (on) wifiLock.acquire(); else wifiLock.release(); }
        } catch (RuntimeException ignored) { }
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.setLongClickable(false);
        web.setOnLongClickListener(v -> true);
        link = new NetLink(this::toPage);
        WifiManager wm = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        castLock = wm.createMulticastLock("nightsnack"); castLock.setReferenceCounted(false);
        wifiLock = wm.createWifiLock(Build.VERSION.SDK_INT >= 29 ? WifiManager.WIFI_MODE_FULL_LOW_LATENCY : WifiManager.WIFI_MODE_FULL_HIGH_PERF, "nightsnack"); wifiLock.setReferenceCounted(false);
        web.addJavascriptInterface(new NetJs(), "NativeNet");
        voice = new Voice(getApplicationContext(), this::voiceToPage);
        web.addJavascriptInterface(new TtsJs(), "NativeTts");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
        hideBars();
    }

    private void hideBars() {
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f) hideBars(); }
    @Override protected void onPause() { super.onPause(); voice.stop(); web.onPause(); }
    @Override protected void onResume() { super.onResume(); web.onResume(); }
    @Override protected void onDestroy() { link.close(); locks(false); voice.close(); web.destroy(); super.onDestroy(); }
}
