package com.example.clockcalendar;
import android.app.*; import android.content.*; import android.os.Build; import java.util.*;
public class AlarmScheduler {
 static final int ID=7201;
 public static void schedule(Context c,int hour,int minute){
  AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE); Intent i=new Intent(c,AlarmReceiver.class);
  PendingIntent pi=PendingIntent.getBroadcast(c,ID,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  Calendar t=Calendar.getInstance(); t.set(Calendar.HOUR_OF_DAY,hour); t.set(Calendar.MINUTE,minute); t.set(Calendar.SECOND,0); t.set(Calendar.MILLISECOND,0); if(t.getTimeInMillis()<=System.currentTimeMillis()) t.add(Calendar.DAY_OF_YEAR,1);
  if(Build.VERSION.SDK_INT>=31 && !am.canScheduleExactAlarms()){ am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,t.getTimeInMillis(),pi); } else if(Build.VERSION.SDK_INT>=23){ am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,t.getTimeInMillis(),pi); } else am.setExact(AlarmManager.RTC_WAKEUP,t.getTimeInMillis(),pi);
 }
 public static void cancel(Context c){ AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE); Intent i=new Intent(c,AlarmReceiver.class); PendingIntent pi=PendingIntent.getBroadcast(c,ID,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE); am.cancel(pi); }
}
