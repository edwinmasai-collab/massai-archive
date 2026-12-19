package tz.massai.archivepro;

import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import androidx.activity.OnBackPressedCallback;
import com.getcapacitor.BridgeActivity;
import java.util.Locale;

// MASSAI ARCHIVE PRO - Edwin Brown Massai (c) 2026
// Kiungo cha moja kwa moja kati ya app na Android (Toka, kitufe cha Back, msomaji wa sauti).
public class MainActivity extends BridgeActivity {
    private WebView wv;
    private TextToSpeech tts;
    private volatile boolean ttsReady = false;

    public class MassaiBridge {
        @JavascriptInterface public void exit() { runOnUiThread(() -> finishAndRemoveTask()); }
        @JavascriptInterface public String platform() { return "android"; }

        @JavascriptInterface public void speak(String text, String lang, float rate, float vol, String id) {
            if (tts == null) { done(id, "notready"); return; }
            Locale loc = Locale.forLanguageTag(lang == null || lang.isEmpty() ? "en-GB" : lang);
            int r = tts.setLanguage(loc);
            if (r < 0) tts.setLanguage(new Locale(loc.getLanguage()));
            tts.setSpeechRate(rate > 0 ? rate : 1f);
            Bundle p = new Bundle();
            p.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, vol);
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, p, id);
        }
        @JavascriptInterface public void stop() { if (tts != null) tts.stop(); }
        @JavascriptInterface public boolean hasLang(String lang) {
            if (tts == null || !ttsReady) return true;
            Locale l = Locale.forLanguageTag(lang);
            return tts.isLanguageAvailable(l) >= TextToSpeech.LANG_AVAILABLE
                || tts.isLanguageAvailable(new Locale(l.getLanguage())) >= TextToSpeech.LANG_AVAILABLE;
        }
    }

    private void done(String id, String err) {
        final String js = "window.__ttsDone&&__ttsDone('" + id + "'," + (err == null ? "null" : "'" + err + "'") + ")";
        runOnUiThread(() -> { if (wv != null) wv.evaluateJavascript(js, null); });
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        wv = getBridge().getWebView();
        wv.addJavascriptInterface(new MassaiBridge(), "MassaiAndroid");
        tts = new TextToSpeech(this, status -> ttsReady = (status == TextToSpeech.SUCCESS));
        tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
            @Override public void onStart(String id) {}
            @Override public void onDone(String id) { done(id, null); }
            @Override public void onError(String id) { done(id, "error"); }
        });
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() {
                wv.evaluateJavascript("(window.massaiBack?massaiBack():'exit')", v -> {
                    if (v == null || v.contains("exit")) finishAndRemoveTask();
                });
            }
        });
    }

    @Override
    public void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}
