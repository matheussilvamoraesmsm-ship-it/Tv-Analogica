package br.com.tvanalogica.app;
import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

public class MainActivity extends Activity {
  private static class Channel {
    final String name, stream, note;
    Channel(String n,String s,String d){name=n;stream=s;note=d;}
  }
  // Apenas sinais HLS públicos identificados. Sem páginas WebView ou links privados.
  private final Channel[] channels={
    new Channel("TV BRASIL","https://tvbrasil-stream.ebc.com.br/index.m3u8","Sinal público da EBC"),
    new Channel("TV CULTURA","https://player-tvcultura.stream.uol.com.br/live/tvcultura.m3u8","Transmissão ao vivo"),
    new Channel("TV CÂMARA","https://stream3.camara.gov.br/tv1/manifest.m3u8","Canal público da Câmara dos Deputados"),
    new Channel("SBT",null,"Não foi confirmado endereço direto público oficial."),
    new Channel("GLOBO",null,"A Globo exige acesso pelo serviço oficial; não há sinal direto público confirmado."),
    new Channel("RECORD",null,"Não foi confirmado sinal direto público oficial."),
    new Channel("BAND",null,"Não foi confirmado sinal direto público oficial."),
    new Channel("REDETV!",null,"Não foi confirmado sinal direto público oficial.")
  };
  private int current=0;
  private ExoPlayer exoPlayer;
  private PlayerView playerView;
  private TextView channelName,status,number;

  @Override public void onCreate(Bundle state){
    super.onCreate(state);
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
    if(state!=null) current=Math.max(0,Math.min(channels.length-1,state.getInt("channel",0)));
    buildScreen();
    exoPlayer=new ExoPlayer.Builder(this).build();
    playerView.setPlayer(exoPlayer);
    exoPlayer.addListener(new Player.Listener(){
      @Override public void onPlaybackStateChanged(int s){
        if(s==Player.STATE_BUFFERING) status.setText("SINTONIZANDO...");
        else if(s==Player.STATE_READY) status.setText("SINAL RECEBIDO");
        else if(s==Player.STATE_ENDED) status.setText("TRANSMISSÃO ENCERRADA");
      }
      @Override public void onPlayerError(PlaybackException e){status.setText("FALHA NO SINAL • TENTE OUTRO CANAL");}
    });
    tune(current);
  }
  private GradientDrawable shape(int c,int stroke,int r){
    GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(r);d.setStroke(2,stroke);return d;
  }
  private TextView label(String v,int size,int color,boolean bold){
    TextView t=new TextView(this);t.setText(v);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER);
    if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;
  }
  private Button makeButton(String v){
    Button b=new Button(this);b.setText(v);b.setTextColor(Color.WHITE);b.setTextSize(13);b.setAllCaps(false);
    b.setFocusable(true);b.setBackground(shape(0xFF393939,0xFFFFB65B,12));return b;
  }
  private void buildScreen(){
    LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setGravity(Gravity.CENTER_HORIZONTAL);
    root.setPadding(12,8,12,8);root.setBackgroundColor(0xFF101010);
    root.addView(label("TV ANALÓGICO",23,0xFFFFD27A,true),new LinearLayout.LayoutParams(-1,38));
    LinearLayout cabinet=new LinearLayout(this);cabinet.setOrientation(1);cabinet.setPadding(8,8,8,8);
    cabinet.setBackground(shape(0xFF292929,0xFF777777,20));
    LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,0,1);cp.setMargins(0,5,0,7);root.addView(cabinet,cp);
    LinearLayout display=new LinearLayout(this);display.setOrientation(1);display.setBackground(shape(0xFF05090A,0xFF777777,12));
    cabinet.addView(display,new LinearLayout.LayoutParams(-1,0,1));
    LinearLayout info=new LinearLayout(this);info.setGravity(Gravity.CENTER_VERTICAL);info.setPadding(8,2,8,2);
    number=label("01",18,0xFFFFA34A,true);info.addView(number,new LinearLayout.LayoutParams(48,34));
    channelName=label("TV BRASIL",16,0xFFFFD27A,true);info.addView(channelName,new LinearLayout.LayoutParams(0,34,1));
    status=label("AGUARDANDO SINAL",10,0xFFB5C7C1,false);info.addView(status,new LinearLayout.LayoutParams(0,34,1));display.addView(info);
    playerView=new PlayerView(this);playerView.setUseController(true);playerView.setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS);
    playerView.setBackgroundColor(Color.BLACK);display.addView(playerView,new LinearLayout.LayoutParams(-1,0,1));
    LinearLayout controls=new LinearLayout(this);controls.setGravity(Gravity.CENTER_VERTICAL);controls.setPadding(2,5,2,2);
    Button prev=makeButton("CH −"),next=makeButton("CH +"),list=makeButton("CANAIS");
    prev.setOnClickListener(v->tune(current-1));next.setOnClickListener(v->tune(current+1));list.setOnClickListener(v->showChannels());
    controls.addView(prev,new LinearLayout.LayoutParams(0,52,1));controls.addView(next,new LinearLayout.LayoutParams(0,52,1));
    controls.addView(list,new LinearLayout.LayoutParams(0,52,1));cabinet.addView(controls);
    root.addView(label("CH + / CH − NO CONTROLE • OK PARA PAUSAR",10,0xFFBDB39E,false),new LinearLayout.LayoutParams(-1,23));
    setContentView(root);prev.requestFocus();
  }
  private void tune(int i){
    if(i<0)i=channels.length-1;if(i>=channels.length)i=0;current=i;
    Channel c=channels[current];number.setText(String.format("%02d",current+1));channelName.setText(c.name);
    if(exoPlayer!=null)exoPlayer.stop();
    if(c.stream==null){
      status.setText("SINAL DIRETO INDISPONÍVEL");
      new AlertDialog.Builder(this).setTitle(c.name).setMessage(c.note+"\n\nO aplicativo não usará links não autorizados nem abrirá páginas com propaganda.")
        .setPositiveButton("OK",null).show();return;
    }
    status.setText("SINTONIZANDO...");exoPlayer.setMediaItem(MediaItem.fromUri(c.stream));exoPlayer.prepare();exoPlayer.play();
  }
  private void showChannels(){
    String[] names=new String[channels.length];
    for(int i=0;i<channels.length;i++)names[i]=String.format("%02d   %s%s",i+1,channels[i].name,channels[i].stream==null?"  • indisponível":"");
    new AlertDialog.Builder(this).setTitle("SINTONIZAR CANAL").setItems(names,(d,w)->tune(w)).show();
  }
  @Override public boolean onKeyDown(int k,KeyEvent e){
    if(k==KeyEvent.KEYCODE_CHANNEL_UP||k==KeyEvent.KEYCODE_DPAD_UP){tune(current+1);return true;}
    if(k==KeyEvent.KEYCODE_CHANNEL_DOWN||k==KeyEvent.KEYCODE_DPAD_DOWN){tune(current-1);return true;}
    if(k>=KeyEvent.KEYCODE_1&&k<=KeyEvent.KEYCODE_8){tune(k-KeyEvent.KEYCODE_1);return true;}
    if(k==KeyEvent.KEYCODE_MENU||k==KeyEvent.KEYCODE_GUIDE){showChannels();return true;}
    return super.onKeyDown(k,e);
  }
  @Override protected void onSaveInstanceState(Bundle out){out.putInt("channel",current);super.onSaveInstanceState(out);}
  @Override protected void onStop(){super.onStop();if(exoPlayer!=null)exoPlayer.pause();}
  @Override protected void onDestroy(){if(exoPlayer!=null){exoPlayer.release();exoPlayer=null;}super.onDestroy();}
}