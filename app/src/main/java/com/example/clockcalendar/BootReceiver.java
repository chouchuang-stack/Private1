package com.example.clockcalendar;
import android.content.*;
public class BootReceiver extends BroadcastReceiver { @Override public void onReceive(Context c,Intent i){ android.content.SharedPreferences p=c.getSharedPreferences("prefs",0); if(p.getBoolean("enabled",false)) AlarmScheduler.schedule(c,p.getInt("hour",7),p.getInt("minute",0)); } }
