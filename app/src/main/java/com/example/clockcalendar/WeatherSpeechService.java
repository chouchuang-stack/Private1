package com.example.clockcalendar;
import android.app.*; import android.content.*; import android.location.*; import android.os.*; import android.speech.tts.TextToSpeech; import java.util.*;
public class WeatherSpeechService extends Service implements TextToSpeech.OnInitListener {
 private TextToSpeech tts; private String speech="正在获取天气信息。"; private boolean ready=false, weatherReady=false, spoken=false;
 @Override public void onCreate(){super.onCreate(); if(Build.VERSION.SDK_INT>=26){NotificationChannel ch=new NotificationChannel("weather_speech","天气语音播报",NotificationManager.IMPORTANCE_LOW);((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(ch); Notification n=new Notification.Builder(this,"weather_speech").setContentTitle("天气语音播报").setContentText("正在准备天气播报").setSmallIcon(android.R.drawable.ic_lock_idle_alarm).build();startForeground(88,n);} tts=new TextToSpeech(this,this); }
 @Override public int onStartCommand(Intent i,int f,int id){new Thread(()->{speech=WeatherData.fetch(this).replace("\n","。 "); weatherReady=true; new Handler(Looper.getMainLooper()).post(()->speakIfReady());}).start(); return START_NOT_STICKY;}
 @Override public void onInit(int status){if(status==TextToSpeech.SUCCESS){ready=true; tts.setLanguage(Locale.SIMPLIFIED_CHINESE); speakIfReady();}}
 private void speakIfReady(){if(ready&&weatherReady&&!spoken&&tts!=null){spoken=true; tts.speak("早上好，今天的天气情况如下。"+speech,TextToSpeech.QUEUE_FLUSH,null,"weather"); new Handler(Looper.getMainLooper()).postDelayed(()->{stopSelf();},30000);}}
 @Override public void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
 @Override public android.os.IBinder onBind(Intent i){return null;}
}
