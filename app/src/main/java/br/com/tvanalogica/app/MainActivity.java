package br.com.tvanalogica.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private static class Channel {
        String name;
        String url;
        Channel(String name, String url) { this.name = name; this.url = url; }
    }

    private final ArrayList<Channel> channels = new ArrayList<>();
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private ExoPlayer player;
    private PlayerView playerView;
    private TextView channelNumber;
    private TextView channelName;
    private TextView status;
    private int current = -1;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        hideSystemUi();
        buildScreen();
        player = new ExoPlayer.Builder(this).build();
        playerView.setPlayer(player);
        player.addListener(new Player.Listener() {
            @Override public void onPlaybackStateChanged(int playbackState) {
                if (playbackState == Player.STATE_READY) status.setText("SINAL RECEBIDO");
                else if (playbackState == Player.STATE_BUFFERING) status.setText("SINTONIZANDO...");
                else if (playbackState == Player.STATE_ENDED) status.setText("TRANSMISSÃO ENCERRADA");
            }
            @Override public void onPlayerError(androidx.media3.common.PlaybackException error) {
                status.setText("SEM SINAL  •  VERIFIQUE A LISTA");
            }
        });
        String saved = getPreferences(0).getString("playlist", "");
        if (!saved.isEmpty()) loadPlaylist(saved);
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF090909);
        root.setPadding(22, 14, 22, 14);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand = text("TV ANALÓGICO", 22, 0xFFFFD27A);
        header.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        status = text("AGUARDANDO SINTONIA", 13, 0xFFB7B7B7);
        header.addView(status);
        root.addView(header);

        playerView = new PlayerView(this);
        playerView.setUseController(true);
        playerView.setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS);
        LinearLayout.LayoutParams videoParams = new LinearLayout.LayoutParams(-1, 0, 1);
        videoParams.setMargins(0, 12, 0, 10);
        root.addView(playerView, videoParams);

        LinearLayout footer = new LinearLayout(this);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        channelNumber = text("--", 30, 0xFFFFD27A);
        footer.addView(channelNumber);
        channelName = text("Nenhum canal sintonizado", 17, 0xFFFFFFFF);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(0, -2, 1);
        nameParams.setMargins(18, 0, 0, 0);
        footer.addView(channelName, nameParams);
        Button prev = button("CH −");
        prev.setOnClickListener(v -> tune(current - 1));
        footer.addView(prev);
        Button next = button("CH +");
        next.setOnClickListener(v -> tune(current + 1));
        footer.addView(next);
        Button list = button("CANAIS");
        list.setOnClickListener(v -> showChannels());
        footer.addView(list);
        Button playlist = button("LISTA M3U");
        playlist.setOnClickListener(v -> askPlaylist());
        footer.addView(playlist);
        root.addView(footer);
        setContentView(root);
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        return t;
    }

    private Button button(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(0xFFFFE6B5);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF34302A));
        return b;
    }

    private void askPlaylist() {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("https://exemplo.com/lista.m3u");
        input.setText(getPreferences(0).getString("playlist", ""));
        new AlertDialog.Builder(this).setTitle("Adicionar lista M3U")
            .setMessage("Informe o endereço de uma playlist autorizada.")
            .setView(input)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Carregar", (d, w) -> {
                String address = input.getText().toString().trim();
                if (!address.isEmpty()) {
                    getPreferences(0).edit().putString("playlist", address).apply();
                    loadPlaylist(address);
                }
            }).show();
    }

    private void loadPlaylist(String address) {
        status.setText("CARREGANDO LISTA...");
        io.execute(() -> {
            ArrayList<Channel> found = new ArrayList<>();
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(address).openConnection();
                connection.setConnectTimeout(12000);
                connection.setReadTimeout(15000);
                connection.setRequestProperty("User-Agent", "TVAnalogico/1.0");
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                    String line, name = "Canal";
                    while ((line = reader.readLine()) != null) {
                        line = line.trim();
                        if (line.startsWith("#EXTINF")) {
                            int comma = line.lastIndexOf(',');
                            name = comma >= 0 ? line.substring(comma + 1).trim() : "Canal";
                        } else if (!line.isEmpty() && !line.startsWith("#")) {
                            found.add(new Channel(name, line));
                            name = "Canal";
                        }
                    }
                }
            } catch (Exception e) {
                runOnUiThread(() -> status.setText("ERRO AO CARREGAR LISTA"));
            } finally {
                if (connection != null) connection.disconnect();
            }
            runOnUiThread(() -> {
                if (!found.isEmpty()) {
                    channels.clear(); channels.addAll(found); current = -1;
                    status.setText(channels.size() + " CANAIS CARREGADOS");
                    tune(0);
                    Toast.makeText(this, channels.size() + " canais carregados", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "Não foi possível carregar canais. Confira a URL M3U.", Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private void tune(int index) {
        if (channels.isEmpty()) {
            status.setText("ADICIONE UMA LISTA M3U");
            return;
        }
        if (index < 0) index = channels.size() - 1;
        if (index >= channels.size()) index = 0;
        current = index;
        Channel c = channels.get(current);
        channelNumber.setText(String.format("%02d", current + 1));
        channelName.setText(c.name);
        status.setText("SINTONIZANDO...");
        player.setMediaItem(MediaItem.fromUri(c.url));
        player.prepare();
        player.play();
    }

    private void showChannels() {
        if (channels.isEmpty()) {
            new AlertDialog.Builder(this).setMessage("Nenhum canal carregado. Adicione uma lista M3U autorizada.")
                .setPositiveButton("OK", null).show();
            return;
        }
        String[] names = new String[channels.size()];
        for (int i = 0; i < channels.size(); i++) names[i] = String.format("%02d  %s", i + 1, channels.get(i).name);
        new AlertDialog.Builder(this).setTitle("Selecionar canal").setItems(names, (d, which) -> tune(which)).show();
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_CHANNEL_UP || keyCode == KeyEvent.KEYCODE_DPAD_UP) { tune(current + 1); return true; }
        if (keyCode == KeyEvent.KEYCODE_CHANNEL_DOWN || keyCode == KeyEvent.KEYCODE_DPAD_DOWN) { tune(current - 1); return true; }
        if (keyCode >= KeyEvent.KEYCODE_0 && keyCode <= KeyEvent.KEYCODE_9 && !channels.isEmpty()) {
            int n = keyCode - KeyEvent.KEYCODE_0;
            if (n > 0 && n <= channels.size()) tune(n - 1);
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_MENU || keyCode == KeyEvent.KEYCODE_GUIDE) { showChannels(); return true; }
        return super.onKeyDown(keyCode, event);
    }

    private void hideSystemUi() {
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    @Override protected void onDestroy() {
        if (player != null) player.release();
        io.shutdownNow();
        super.onDestroy();
    }
}
