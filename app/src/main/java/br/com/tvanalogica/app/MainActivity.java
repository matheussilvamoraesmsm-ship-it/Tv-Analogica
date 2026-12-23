package br.com.tvanalogica.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;

public class MainActivity extends Activity {
    private static class Channel {
        final String name, url;
        Channel(String n, String u) { name=n; url=u; }
    }

    // Canais com páginas oficiais de transmissão gratuita para a primeira rodada de testes.
    // A disponibilidade do vídeo pode variar por região, direitos de exibição e suporte do WebView.
    private final Channel[] channels = {
        new Channel("SBT", "https://www.sbt.com.br/ao-vivo"),
        new Channel("TV CULTURA", "https://cultura.uol.com.br/aovivo/"),
        new Channel("TV BRASIL", "https://tvbrasil.ebc.com.br/webtv/"),
        new Channel("BAND RIO", "https://www.band.com.br/ao-vivo/band-rio-de-janeiro")
    };

    private int current = 0;
    private WebView player;
    private TextView number, channelName, status;
    private Button previous, next;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                             WindowManager.LayoutParams.FLAG_FULLSCREEN);
        buildScreen();
        if (state != null) {
            int saved = state.getInt("channel", 0);
            if (saved >= 0 && saved < channels.length) current = saved;
        }
        tune(current);
    }

    private GradientDrawable shape(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        d.setStroke(2, stroke);
        return d;
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private Button makeButton(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(Color.WHITE);
        b.setTextSize(13);
        b.setAllCaps(false);
        b.setFocusable(true);
        b.setBackground(shape(0xFF393939, 0xFFFFB65B, 12));
        return b;
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(12, 8, 12, 8);
        root.setBackgroundColor(0xFF101010);

        TextView title = label("TV ANALÓGICO", 23, 0xFFFFD27A, true);
        root.addView(title, new LinearLayout.LayoutParams(-1, 38));

        LinearLayout cabinet = new LinearLayout(this);
        cabinet.setOrientation(LinearLayout.VERTICAL);
        cabinet.setPadding(8, 8, 8, 8);
        cabinet.setBackground(shape(0xFF292929, 0xFF777777, 20));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, 0, 1);
        cp.setMargins(0, 5, 0, 7);
        root.addView(cabinet, cp);

        LinearLayout display = new LinearLayout(this);
        display.setOrientation(LinearLayout.VERTICAL);
        display.setBackground(shape(0xFF05090A, 0xFF777777, 12));
        cabinet.addView(display, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout info = new LinearLayout(this);
        info.setGravity(Gravity.CENTER_VERTICAL);
        info.setPadding(8, 2, 8, 2);
        channelName = label("GLOBO", 16, 0xFFFFD27A, true);
        info.addView(channelName, new LinearLayout.LayoutParams(0, 34, 1));
        status = label("CONECTANDO...", 10, 0xFFB5C7C1, false);
        info.addView(status, new LinearLayout.LayoutParams(0, 34, 1));
        display.addView(info);

        player = new WebView(this);
        player.setBackgroundColor(Color.BLACK);
        player.setFocusable(true);
        player.setFocusableInTouchMode(true);
        WebSettings settings = player.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setLoadsImagesAutomatically(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setSupportMultipleWindows(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true);
        cookies.setAcceptThirdPartyCookies(player, true);
        player.setWebChromeClient(new WebChromeClient());
        player.setWebViewClient(new WebViewClient() {
            @Override public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                status.setText("CARREGANDO SINAL...");
            }
            @Override public void onPageFinished(WebView view, String url) {
                status.setText("PÁGINA CARREGADA • VERIFIQUE O VÍDEO");
                CookieManager.getInstance().flush();
            }
            @Override public void onReceivedError(WebView view, android.webkit.WebResourceRequest request,
                                                   android.webkit.WebResourceError error) {
                if (request.isForMainFrame()) status.setText("FALHA AO CARREGAR • TENTE NOVAMENTE");
            }
        });
        display.addView(player, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        controls.setPadding(2, 5, 2, 2);
        number = label("01", 28, 0xFFFFA34A, true);
        controls.addView(number, new LinearLayout.LayoutParams(64, 54));

        previous = makeButton("CH −");
        next = makeButton("CH +");
        Button list = makeButton("CANAIS");
        previous.setOnClickListener(v -> tune(current - 1));
        next.setOnClickListener(v -> tune(current + 1));
        list.setOnClickListener(v -> showChannels());
        controls.addView(previous, new LinearLayout.LayoutParams(0, 52, 1));
        controls.addView(next, new LinearLayout.LayoutParams(0, 52, 1));
        controls.addView(list, new LinearLayout.LayoutParams(0, 52, 1));
        cabinet.addView(controls);

        TextView hint = label("USE CH + / CH − NO CONTROLE REMOTO", 10, 0xFFBDB39E, false);
        root.addView(hint, new LinearLayout.LayoutParams(-1, 23));
        setContentView(root);
        previous.requestFocus();
    }

    private void tune(int index) {
        if (index < 0) index = channels.length - 1;
        if (index >= channels.length) index = 0;
        current = index;
        number.setText(String.format("%02d", current + 1));
        channelName.setText(channels[current].name);
        status.setText("CARREGANDO SINAL...");
        player.loadUrl(channels[current].url);
    }

    private void showChannels() {
        String[] names = new String[channels.length];
        for (int i = 0; i < channels.length; i++)
            names[i] = String.format("%02d   %s", i + 1, channels[i].name);
        new AlertDialog.Builder(this)
            .setTitle("SINTONIZAR CANAL")
            .setItems(names, (dialog, which) -> tune(which))
            .show();
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_CHANNEL_UP || keyCode == KeyEvent.KEYCODE_DPAD_UP) {
            tune(current + 1); return true;
        }
        if (keyCode == KeyEvent.KEYCODE_CHANNEL_DOWN || keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
            tune(current - 1); return true;
        }
        if (keyCode >= KeyEvent.KEYCODE_1 && keyCode <= KeyEvent.KEYCODE_5) {
            tune(keyCode - KeyEvent.KEYCODE_1); return true;
        }
        if (keyCode == KeyEvent.KEYCODE_MENU || keyCode == KeyEvent.KEYCODE_GUIDE) {
            showChannels(); return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        out.putInt("channel", current);
        super.onSaveInstanceState(out);
    }

    @Override protected void onDestroy() {
        if (player != null) {
            player.stopLoading();
            player.destroy();
            player = null;
        }
        super.onDestroy();
    }
}