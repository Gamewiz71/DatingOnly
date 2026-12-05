package com.datingonly.app;
import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
public class SettingsActivity extends Activity {
    private SharedPreferences prefs;
    private TextView status;
    private LinearLayout root;
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
    void addText(String s,int size,int color){TextView t=text(s,size,color);t.setPadding(0,dp(8),0,dp(8));root.addView(t);}
    void button(String s,Runnable action){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextSize(16);b.setTextColor(Color.WHITE);GradientDrawable bg=new GradientDrawable();bg.setCornerRadius(dp(16));bg.setColor(0xff763d60);b.setBackground(bg);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(52));lp.setMargins(0,dp(6),0,dp(6));root.addView(b,lp);b.setOnClickListener(v->action.run());}
    void toggle(String name,String key,boolean def){Switch s=new Switch(this);s.setText(name);s.setTextColor(Color.WHITE);s.setTextSize(16);s.setPadding(0,dp(12),0,dp(12));s.setChecked(prefs.getBoolean(key,def));s.setOnCheckedChangeListener((v,c)->prefs.edit().putBoolean(key,c).apply());root.addView(s);}
    @Override public void onCreate(Bundle state){super.onCreate(state);prefs=getSharedPreferences("prefs",0);DatingListener.ensureChannel(this);
        ScrollView scroll=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(24),dp(24),dp(24),dp(24));root.setBackgroundColor(0xff141119);scroll.addView(root);setContentView(scroll);
        if(Build.VERSION.SDK_INT>=35) scroll.setOnApplyWindowInsetsListener((v,insets)->{android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;});
        TextView title=text("Dating Only",32,0xfff8d5e4);title.setTypeface(null,Typeface.BOLD);root.addView(title);
        addText("Your shortcut to Facebook Dating",16,0xffc5b7c3);
        status=text("",14,0xfff8d5e4);status.setPadding(0,dp(12),0,dp(12));root.addView(status);
        button("Open Facebook Dating",()->MainActivity.openDating(this));
        button("1 · Allow notification access",()->startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
        button("2 · Allow Dating Only alerts",()->{if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},10);else openAlertSettings();});
        toggle("Forward Dating notifications","enabled",true);
        toggle("Show message previews","previews",false);
        toggle("Open Dating directly from app icon","auto",false);
        button("Sound and vibration",this::openAlertSettings);
        button("Send test alert",this::test);
        addText("Optional: exact Facebook Dating notification channel ID",14,0xffc5b7c3);
        EditText channel=new EditText(this);channel.setSingleLine(true);channel.setHint("Leave blank for automatic filtering");channel.setText(prefs.getString("custom_channel",""));root.addView(channel);
        button("Save channel",()->{prefs.edit().putString("custom_channel",channel.getText().toString().trim()).apply();Toast.makeText(this,"Saved",Toast.LENGTH_SHORT).show();});
        addText("Long-press the app icon and select Settings to return here after enabling direct launch. Facebook must remain installed and send the original notifications. The direct link is experimental; Facebook may open its normal screen instead. Notifications are filtered on this device, with no server, account access or message storage. Original Facebook alerts are not removed.",14,0xffbcb1c0);
        addText("Unofficial companion · Not affiliated with Meta · v1.0",12,0xffa79baa);
    }
    @Override public void onResume(){super.onResume();refresh();}
    @Override public void onRequestPermissionsResult(int code,String[] permissions,int[] result){super.onRequestPermissionsResult(code,permissions,result);refresh();}
    void refresh(){if(status==null)return;NotificationManager nm=getSystemService(NotificationManager.class);boolean listener=Build.VERSION.SDK_INT>=27 ? nm.isNotificationListenerAccessGranted(new ComponentName(this,DatingListener.class)) : android.provider.Settings.Secure.getString(getContentResolver(),"enabled_notification_listeners")!=null && android.provider.Settings.Secure.getString(getContentResolver(),"enabled_notification_listeners").contains(getPackageName());boolean alerts=nm.areNotificationsEnabled() && nm.getNotificationChannel(DatingListener.CHANNEL).getImportance()!=NotificationManager.IMPORTANCE_NONE;status.setText("Notification access: "+(listener?"On":"Off")+"  ·  Alerts: "+(alerts?"On":"Off"));}
    void openAlertSettings(){startActivity(new Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName()).putExtra(Settings.EXTRA_CHANNEL_ID,DatingListener.CHANNEL));}
    void test(){NotificationManager nm=getSystemService(NotificationManager.class);if(!nm.areNotificationsEnabled()){Toast.makeText(this,"Enable alerts first",Toast.LENGTH_SHORT).show();return;}PendingIntent tap=PendingIntent.getActivity(this,10,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);try{nm.notify(99,new Notification.Builder(this,DatingListener.CHANNEL).setSmallIcon(R.drawable.ic_heart).setContentTitle("Dating Only test").setContentText("Local alerts are working. This is not a real match.").setContentIntent(tap).setAutoCancel(true).build());}catch(SecurityException ex){Toast.makeText(this,"Allow notifications first",Toast.LENGTH_SHORT).show();}}
}
