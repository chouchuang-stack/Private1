package com.example.clockcalendar;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private TextView clock, date, weather, alarmLabel;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
    private final SimpleDateFormat dateFmt = new SimpleDateFormat("yyyy年MM月dd日 EEEE", Locale.CHINA);
    private final Runnable ticker = new Runnable(){ public void run(){
        Date now=new Date(); clock.setText(timeFmt.format(now)); date.setText(dateFmt.format(now)); handler.postDelayed(this,1000);
    }};
    @Override public void onCreate(Bundle b){ super.onCreate(b); buildUi(); requestNeededPermissions(); updateAlarmLabel(); refreshWeather(); }
    @Override protected void onResume(){ super.onResume(); handler.post(ticker); updateAlarmLabel(); }
    @Override protected void onPause(){ super.onPause(); handler.removeCallbacks(ticker); }
    private void buildUi(){
        getWindow().setStatusBarColor(Color.rgb(7,20,38)); getWindow().setNavigationBarColor(Color.rgb(7,20,38));
        ScrollView sc=new ScrollView(this); sc.setBackgroundColor(Color.rgb(7,20,38));
        LinearLayout root=new LinearLayout(this); root.setPadding(24,40,24,32); root.setGravity(Gravity.CENTER_HORIZONTAL); root.setOrientation(LinearLayout.VERTICAL); sc.addView(root); setContentView(sc);
        TextView brand=txt("时钟 · 日历",18,"#93C5FD"); root.addView(brand);
        clock=txt("--:--:--",58,"#FFFFFF"); LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2); cp.topMargin=35; clock.setGravity(Gravity.CENTER); root.addView(clock,cp);
        date=txt("",19,"#CBD5E1"); date.setGravity(Gravity.CENTER); root.addView(date);
        weather=txt("正在获取当地天气…",18,"#E0F2FE"); weather.setGravity(Gravity.CENTER); LinearLayout.LayoutParams wp=new LinearLayout.LayoutParams(-1,-2); wp.topMargin=42; wp.bottomMargin=28; weather.setPadding(18,24,18,24); weather.setBackgroundColor(Color.rgb(15,39,65)); root.addView(weather,wp);
        Button refresh=button("刷新天气"); root.addView(refresh); refresh.setOnClickListener(v->refreshWeather());
        alarmLabel=txt("天气语音播报：尚未设置",16,"#E2E8F0"); LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,-2); ap.topMargin=32; alarmLabel.setGravity(Gravity.CENTER); root.addView(alarmLabel,ap);
        Button set=button("设置每日天气语音播报时间"); root.addView(set); set.setOnClickListener(v->pickTime());
        Button cancel=button("关闭天气语音播报"); root.addView(cancel); cancel.setOnClickListener(v->{getSharedPreferences("prefs",0).edit().putBoolean("enabled",false).apply(); AlarmScheduler.cancel(this); updateAlarmLabel(); Toast.makeText(this,"已关闭每日播报",Toast.LENGTH_SHORT).show();});
        TextView note=txt("24小时制  ·  自动定位  ·  普通话播报",13,"#94A3B8"); LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,-2); np.topMargin=32; note.setGravity(Gravity.CENTER); root.addView(note,np);
    }
    private TextView txt(String s,int size,String color){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(Color.parseColor(color)); return t; }
    private Button button(String s){ Button b=new Button(this); b.setText(s); b.setTextColor(Color.WHITE); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(29,78,121))); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.topMargin=10; b.setLayoutParams(p); return b; }
    private void requestNeededPermissions(){ ArrayList<String> req=new ArrayList<>(); if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED) req.add(Manifest.permission.ACCESS_FINE_LOCATION); if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED) req.add(Manifest.permission.POST_NOTIFICATIONS); if(!req.isEmpty()) requestPermissions(req.toArray(new String[0]),10); }
    private void pickTime(){ Calendar c=Calendar.getInstance(); TimePickerDialog d=new TimePickerDialog(this,(view,h,m)->{getSharedPreferences("prefs",0).edit().putInt("hour",h).putInt("minute",m).putBoolean("enabled",true).apply(); AlarmScheduler.schedule(this,h,m); updateAlarmLabel(); Toast.makeText(this,String.format(Locale.CHINA,"已设置每天 %02d:%02d 播报天气",h,m),Toast.LENGTH_LONG).show();},c.get(Calendar.HOUR_OF_DAY),c.get(Calendar.MINUTE),true); d.setTitle("选择每日天气播报时间（24小时制）"); d.show(); }
    private void updateAlarmLabel(){ SharedPreferences p=getSharedPreferences("prefs",0); boolean on=p.getBoolean("enabled",false); alarmLabel.setText(on?String.format(Locale.CHINA,"每日天气语音播报：%02d:%02d",p.getInt("hour",7),p.getInt("minute",0)):"天气语音播报：尚未设置"); }
    private void refreshWeather(){ weather.setText("正在获取当地天气…"); new Thread(()->{String result=WeatherData.fetch(this); runOnUiThread(()->weather.setText(result));}).start(); }
}
