package com.example.clockcalendar;
import android.content.*; import android.os.Build;
public class AlarmReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c,Intent i){ Intent s=new Intent(c,WeatherSpeechService.class); if(Build.VERSION.SDK_INT>=26)c.startForegroundService(s); else c.startService(s);
  android.content.SharedPreferences p=c.getSharedPreferences("prefs",0); if(p.getBoolean("enabled",false)) AlarmScheduler.schedule(c,p.getInt("hour",7),p.getInt("minute",0));
 }
}
