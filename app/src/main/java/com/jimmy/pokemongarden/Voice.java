package com.jimmy.pokemongarden;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;

import java.util.Locale;

/** 用手機內建的文字轉語音唸角色介紹；第一次說話時才啟動引擎。 */
class Voice {
    interface Out { void on(String type, String id); }

    private final Context ctx;
    private final Out out;
    private TextToSpeech tts;
    private boolean ready, closed;
    private String error;          // 引擎不能用的原因；下次說話時會重新啟動再試
    private Runnable pending;

    Voice(Context c, Out o) { ctx = c; out = o; }

    synchronized void speak(String id, String text, float pitch, float rate) {
        if (closed) return;
        Runnable job = () -> {
            if (error != null) { out.on(error, id); return; }
            tts.setPitch(pitch);
            tts.setSpeechRate(rate);
            if (tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, id) != TextToSpeech.SUCCESS) out.on("err", id);
        };
        if (ready && error == null) { job.run(); return; }
        pending = job;
        if (tts != null && !ready) return;   // 還在啟動中
        if (tts != null) tts.shutdown();
        ready = false;
        error = null;
        tts = new TextToSpeech(ctx, this::init);
    }

    private synchronized void init(int status) {
        if (closed) return;
        ready = true;
        if (status != TextToSpeech.SUCCESS || tts == null) error = "err";
        else {
            int r = tts.setLanguage(Locale.TAIWAN);
            if (r < TextToSpeech.LANG_AVAILABLE) r = tts.setLanguage(Locale.CHINA);
            if (r < TextToSpeech.LANG_AVAILABLE) error = "nolang";
            tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override public void onStart(String id) { out.on("start", id); }
                @Override public void onDone(String id) { out.on("done", id); }
                @Override public void onError(String id) { out.on("err", id); }
            });
        }
        Runnable job = pending;
        pending = null;
        if (job != null) job.run();
    }

    synchronized void stop() {
        pending = null;
        if (tts != null && ready && error == null) tts.stop();
    }

    synchronized void close() {
        closed = true;
        pending = null;
        if (tts != null) tts.shutdown();
        tts = null;
    }
}
