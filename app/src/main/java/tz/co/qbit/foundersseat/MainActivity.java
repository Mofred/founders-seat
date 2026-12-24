package tz.co.qbit.foundersseat;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;

/** Shows the bundled game. It needs no internet and asks for no permissions. */
public class MainActivity extends Activity {
    private static final int PICK = 1;
    private WebView web;
    private ValueCallback<Uri[]> waiting;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.setBackgroundColor(0xFF0C3A96);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true); // saved games
        s.setMediaPlaybackRequiresUserGesture(false); // music may start with the game
        web.setWebChromeClient(new WebChromeClient() {
            // The player picks a photo for the founder or the product. It stays on the phone.
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (waiting != null) waiting.onReceiveValue(null);
                waiting = cb;
                Intent i = new Intent(Intent.ACTION_GET_CONTENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*");
                try {
                    startActivityForResult(i, PICK);
                } catch (ActivityNotFoundException e) {
                    waiting = null;
                    return false;
                }
                return true;
            }
        });
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }

    @Override protected void onActivityResult(int code, int result, Intent data) {
        super.onActivityResult(code, result, data);
        if (code != PICK || waiting == null) return;
        waiting.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result, data));
        waiting = null;
    }

    @Override protected void onPause() { web.onPause(); super.onPause(); }
    @Override protected void onResume() { super.onResume(); web.onResume(); }
    @Override protected void onDestroy() { web.destroy(); super.onDestroy(); }
    // Back closes the open page of the game. In the town it leaves the app open in the background, so nothing is lost.
    @Override public void onBackPressed() {
        web.evaluateJavascript("window.back6?back6():0", r -> { if (!"1".equals(r)) moveTaskToBack(true); });
    }
}
