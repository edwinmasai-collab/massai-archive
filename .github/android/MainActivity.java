package tz.massai.archivepro;

import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import androidx.activity.OnBackPressedCallback;
import com.getcapacitor.BridgeActivity;

// MASSAI ARCHIVE PRO - Edwin Brown Massai (c) 2026
// Kiungo cha moja kwa moja kati ya app na Android: kinafanya kazi hata app ikifunguliwa bila mtandao.
public class MainActivity extends BridgeActivity {
    public class MassaiBridge {
        @JavascriptInterface public void exit() { runOnUiThread(() -> finishAndRemoveTask()); }
        @JavascriptInterface public String platform() { return "android"; }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        final WebView wv = getBridge().getWebView();
        wv.addJavascriptInterface(new MassaiBridge(), "MassaiAndroid");
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() {
                wv.evaluateJavascript("(window.massaiBack?massaiBack():'exit')", v -> {
                    if (v == null || v.contains("exit")) finishAndRemoveTask();
                });
            }
        });
    }
}
