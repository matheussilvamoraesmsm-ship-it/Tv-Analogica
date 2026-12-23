package br.com.tvanalogica.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;

public class MainActivity extends Activity {
    private static class Channel {
        final String name, url, description;
        Channel(String n, String u, String d) { name=n; url=u; description=d; }
    }
    private final Channel[] channels = {
        new Channel("GLOBO", "https://globoplay.globo.com/agora-na-tv/", "TV Globo"),
        new Channel("SBT", "https://www.sbt.com.br/ao-vivo", "SBT"),
        new Channel("RECORD", "https://recordplus.com/", "Record"),
        new Channel("BAND", "https://www.band.com.br/ao-vivo", "Band"),
        new Channel("REDETV!", "https://www.redetv.uol.com.br/", "RedeTV!")
    };
    private int current = -1;
    private TextView screenName, screenInfo, number, status;
    private LinearLayout root, presetRow;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        hideSystemUi();
        buildScreen();
        if (state != null) {
            int saved = state.getInt("channel", -1);
            if (saved >= 0 && saved < channels.length) showChannel(saved, false);
        }
    }

    private GradientDrawable shape(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(radius);
        d.setStroke(2, stroke); return d;
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size);
        t.setTextColor(color); t.setGravity(Gravity.CENTER);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private Button makeButton(String value) {
        Button b = new Button(this); b.setText(value); b.setTextColor(Color.WHITE);
        b.setTextSize(12); b.setAllCaps(false);
        b.setBackground(shape(0xFF393939, 0xFF88816F, 14));
        return b;
    }

    private void buildScreen() {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL); root.setPadding(18, 14, 18, 14);
        root.setBackgroundColor(0xFF101010);

        TextView title = label("TV ANALÓGICO", 25, 0xFFFFD27A, true);
        root.addView(title, new LinearLayout.LayoutParams(-1, 48));
        TextView subtitle = label("SEU RECEPTOR DE TV • ESTILO CLÁSSICO", 10, 0xFFBDB39E, false);
        root.addView(subtitle);

        LinearLayout cabinet = new LinearLayout(this);
        cabinet.setOrientation(LinearLayout.VERTICAL); cabinet.setPadding(12, 12, 12, 12);
        cabinet.setBackground(shape(0xFF292929, 0xFF777777, 26));
        LinearLayout.LayoutParams cabinetParams = new LinearLayout.LayoutParams(-1, 0, 1);
        cabinetParams.setMargins(0, 14, 0, 12); root.addView(cabinet, cabinetParams);

        LinearLayout display = new LinearLayout(this);
        display.setOrientation(LinearLayout.VERTICAL); display.setGravity(Gravity.CENTER);
        display.setBackground(shape(0xFF081114, 0xFF777777, 20));
        LinearLayout.LayoutParams displayParams = new LinearLayout.LayoutParams(-1, 0, 1);
        cabinet.addView(display, displayParams);
        screenName = label("TV ANALÓGICO", 34, 0xFFE9F4E9, true);
        display.addView(screenName);
        screenInfo = label("ESCOLHA UMA EMISSORA", 12, 0xFFB5C7C1, false);
        display.addView(screenInfo);
        status = label("AGUARDANDO SINTONIA", 10, 0xFFFFB65B, true);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(-1, 35);
        cabinet.addView(status, statusParams);

        LinearLayout control = new LinearLayout(this);
        control.setGravity(Gravity.CENTER_VERTICAL); control.setPadding(4, 12, 4, 4);
        number = label("--", 30, 0xFFFFA34A, true);
        control.addView(number, new LinearLayout.LayoutParams(75, 58));
        LinearLayout buttons = new LinearLayout(this); buttons.setGravity(Gravity.CENTER);
        Button prev = makeButton("CH −"); prev.setOnClickListener(v -> tune(current - 1));
        Button next = makeButton("CH +"); next.setOnClickListener(v -> tune(current + 1));
        Button list = makeButton("CANAIS"); list.setOnClickListener(v -> showChannels());
        buttons.addView(prev); buttons.addView(next); buttons.addView(list);
        control.addView(buttons, new LinearLayout.LayoutParams(0, -2, 1));
        cabinet.addView(control);

        TextView hint = label("TOQUE NO CANAL OU USE CH + / CH −", 10, 0xFFBDB39E, false);
        root.addView(hint);
        presetRow = new LinearLayout(this); presetRow.setGravity(Gravity.CENTER);
        presetRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i=0; i<channels.length; i++) {
            final int index=i;
            Button p=makeButton(String.format("%02d", i+1)+"\n"+channels[i].name);
            p.setTextSize(10);
            LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(0, 62, 1);
            pp.setMargins(3, 10, 3, 0); presetRow.addView(p, pp);
            p.setOnClickListener(v -> tune(index));
        }
        root.addView(presetRow);
        TextView legal = label("A emissora abre em sua página oficial. Algumas podem exigir cadastro ou app.", 9, 0xFF999999, false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, 40);
        lp.setMargins(0, 8, 0, 0); root.addView(legal, lp);
        setContentView(root);
    }

    private void tune(int index) {
        if (index < 0) index = channels.length - 1;
        if (index >= channels.length) index = 0;
        showChannel(index, true);
    }

    private void showChannel(int index, boolean open) {
        current = index; Channel c = channels[index];
        number.setText(String.format("%02d", index + 1));
        screenName.setText(c.name);
        screenInfo.setText(c.description + " • TRANSMISSÃO OFICIAL");
        status.setText("CANAL SELECIONADO");
        if (open) {
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(c.url))); }
            catch (Exception e) { status.setText("NÃO FOI POSSÍVEL ABRIR A EMISSORA"); }
        }
    }

    private void showChannels() {
        String[] names = new String[channels.length];
        for (int i=0; i<channels.length; i++) names[i] = String.format("%02d  %s", i+1, channels[i].name);
        new AlertDialog.Builder(this).setTitle("Sintonizar canal").setItems(names, (d, which) -> tune(which)).show();
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_CHANNEL_UP || keyCode == KeyEvent.KEYCODE_DPAD_UP) { tune(current+1); return true; }
        if (keyCode == KeyEvent.KEYCODE_CHANNEL_DOWN || keyCode == KeyEvent.KEYCODE_DPAD_DOWN) { tune(current-1); return true; }
        if (keyCode >= KeyEvent.KEYCODE_1 && keyCode <= KeyEvent.KEYCODE_5) { tune(keyCode-KeyEvent.KEYCODE_1); return true; }
        if (keyCode == KeyEvent.KEYCODE_MENU || keyCode == KeyEvent.KEYCODE_GUIDE) { showChannels(); return true; }
        return super.onKeyDown(keyCode, event);
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        out.putInt("channel", current); super.onSaveInstanceState(out);
    }

    private void hideSystemUi() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN |
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }
}