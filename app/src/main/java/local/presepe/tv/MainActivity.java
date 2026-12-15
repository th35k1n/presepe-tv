package local.presepe.tv;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.TextView;

/** Mostra il presepe a tutto schermo. La scena sta in assets/index.html e non usa la rete. */
public class MainActivity extends Activity {
    private static final String PAGINA = "file:///android_asset/index.html#tv";
    private static final int NOTTE = Color.rgb(10, 17, 54);

    private FrameLayout radice;
    private WebView web;
    /** Vero se la TV ha esaurito la memoria: si riparte con una risoluzione più bassa. */
    private boolean leggero;

    @Override
    protected void onCreate(Bundle stato) {
        super.onCreate(stato);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        radice = new FrameLayout(this);
        radice.setBackgroundColor(NOTTE);
        setContentView(radice);
        apri();
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void apri() {
        try {
            web = new WebView(this);
        } catch (RuntimeException e) {
            TextView avviso = new TextView(this);
            avviso.setText(R.string.manca_webview);
            avviso.setTextColor(Color.WHITE);
            avviso.setTextSize(24);
            avviso.setGravity(Gravity.CENTER);
            avviso.setPadding(120, 120, 120, 120);
            radice.addView(avviso);
            return;
        }
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false); // la musica parte da sola
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setTextZoom(100);
        s.setUserAgentString(s.getUserAgentString() + (leggero ? " PresepeTV-low" : " PresepeTV"));
        web.setBackgroundColor(NOTTE);
        web.setVerticalScrollBarEnabled(false);
        web.setHorizontalScrollBarEnabled(false);
        web.setFocusable(false); // i tasti li gestisce dispatchKeyEvent
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                return true;
            }

            @Override
            @TargetApi(26)
            public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail d) {
                radice.removeView(v);
                v.destroy();
                web = null;
                if (leggero) {
                    finish();
                } else {
                    leggero = true;
                    apri();
                }
                return true;
            }
        });
        radice.addView(web, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        web.loadUrl(PAGINA);
    }

    private static String tasto(int codice) {
        switch (codice) {
            case KeyEvent.KEYCODE_DPAD_LEFT: return "ArrowLeft";
            case KeyEvent.KEYCODE_DPAD_RIGHT: return "ArrowRight";
            case KeyEvent.KEYCODE_DPAD_UP: return "ArrowUp";
            case KeyEvent.KEYCODE_DPAD_DOWN: return "ArrowDown";
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER:
            case KeyEvent.KEYCODE_BUTTON_A: return "Enter";
            case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE: return "MediaPlayPause";
            default: return null;
        }
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        String t = tasto(e.getKeyCode());
        if (t == null || web == null) return super.dispatchKeyEvent(e);
        boolean orizzontale = t.equals("ArrowLeft") || t.equals("ArrowRight");
        if (e.getAction() == KeyEvent.ACTION_DOWN && (e.getRepeatCount() == 0 || orizzontale)) {
            js("document.body.dispatchEvent(new KeyboardEvent('keydown',{key:'" + t + "',bubbles:true,cancelable:true}))");
        }
        return true;
    }

    private void js(String codice) {
        if (web != null) web.evaluateJavascript(codice, null);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (web != null) web.onResume();
        js("window.presepe&&presepe.sleep(false)");
    }

    @Override
    protected void onStop() {
        js("window.presepe&&presepe.sleep(true)");
        if (web != null) web.onPause();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            radice.removeView(web);
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onWindowFocusChanged(boolean attiva) {
        super.onWindowFocusChanged(attiva);
        if (attiva) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }
}
