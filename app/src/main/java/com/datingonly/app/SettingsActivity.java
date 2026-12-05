package com.datingonly.app;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public class SettingsActivity extends Activity {
    private static final int BG=0xff100e18, CARD=0xff1c1928, LINE=0xff353044, WHITE=0xfffbf7ff, MUTED=0xffc0b8cd, ACCENT=0xffe5a4ff, GREEN=0xff8ce3b5;
    private SharedPreferences prefs;
    private LinearLayout root, advanced;
    private TextView status, accessState, alertState, advancedArrow, statusDot;
    private boolean expanded=false;
    int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    GradientDrawable shape(int color,int radius,int stroke){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));if(stroke!=0)g.setStroke(dp(1),stroke);return g;}
    GradientDrawable gradient(int a,int b,int radius){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{a,b});g.setCornerRadius(dp(radius));return g;}
    TextView txt(String s,int sp,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(sp);t.setTextColor(color);t.setFontFeatureSettings("kern");if(bold)t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));return t;}
    void margin(LinearLayout parent,View child,int top,int bottom){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(top);p.bottomMargin=dp(bottom);parent.addView(child,p);}
    void gap(LinearLayout parent,int h){View v=new View(this);parent.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
    void line(LinearLayout p){View v=new View(this);v.setBackgroundColor(LINE);p.addView(v,new LinearLayout.LayoutParams(-1,dp(1)));}
    LinearLayout card(){LinearLayout c=vertical();c.setBackground(shape(CARD,22,LINE));c.setPadding(dp(16),dp(8),dp(16),dp(8));return c;}
    void section(String title,String caption){margin(root,txt(title,19,WHITE,true),23,4);margin(root,txt(caption,13,MUTED,false),0,12);}
    void ripple(View v,int color,int corner){v.setBackground(new RippleDrawable(ColorStateList.valueOf(0x28ffffff),shape(color,corner,0),null));}
    TextView action(String label,Runnable run,boolean primary){TextView t=txt(label,16,primary?0xff412157:WHITE,true);t.setGravity(Gravity.CENTER);t.setMinHeight(dp(52));t.setPadding(dp(12),dp(12),dp(12),dp(12));ripple(t,primary?0xfff6e8ff:0xff342b46,16);t.setClickable(true);t.setFocusable(true);t.setOnClickListener(v->run.run());return t;}
    TextView icon(String symbol,int bg){TextView t=txt(symbol,21,WHITE,true);t.setGravity(Gravity.CENTER);t.setBackground(shape(bg,14,0));t.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);return t;}
    LinearLayout rowBase(LinearLayout parent,String symbol,String title,String desc){
        LinearLayout r=horizontal();r.setMinimumHeight(dp(76));r.setPadding(0,dp(10),0,dp(10));
        r.addView(icon(symbol,0xff3a2a50),new LinearLayout.LayoutParams(dp(42),dp(42)));
        LinearLayout info=vertical();LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(0,-2,1);ip.leftMargin=dp(12);ip.rightMargin=dp(8);r.addView(info,ip);info.addView(txt(title,15,WHITE,true));gap(info,4);info.addView(txt(desc,12,MUTED,false));parent.addView(r,new LinearLayout.LayoutParams(-1,-2));return r;
    }
    TextView permission(LinearLayout parent,String symbol,String title,String desc,Runnable run){
        LinearLayout r=rowBase(parent,symbol,title,desc);TextView state=txt("Set up ›",12,ACCENT,true);state.setGravity(Gravity.END);r.addView(state,new LinearLayout.LayoutParams(-2,-2));r.setClickable(true);r.setFocusable(true);r.setForeground(new RippleDrawable(ColorStateList.valueOf(0x20ffffff),null,shape(Color.WHITE,12,0)));r.setOnClickListener(v->run.run());return state;
    }
    void link(LinearLayout parent,String symbol,String title,String desc,Runnable run){
        LinearLayout r=rowBase(parent,symbol,title,desc);r.addView(txt("›",24,ACCENT,true));r.setClickable(true);r.setFocusable(true);r.setForeground(new RippleDrawable(ColorStateList.valueOf(0x20ffffff),null,shape(Color.WHITE,12,0)));r.setOnClickListener(v->run.run());
    }
    void toggle(LinearLayout parent,String symbol,String title,String desc,String key,boolean def){
        LinearLayout r=rowBase(parent,symbol,title,desc);Switch sw=new Switch(this);sw.setShowText(false);sw.setContentDescription(title);sw.setChecked(prefs.getBoolean(key,def));
        sw.setThumbTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{0xfff5d8ff,0xffb7afc4}));
        sw.setTrackTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{0xff9c59ce,0xff484254}));
        r.addView(sw,new LinearLayout.LayoutParams(-2,dp(48)));sw.setOnCheckedChangeListener((v,c)->{prefs.edit().putBoolean(key,c).apply();refresh();});r.setOnClickListener(v->sw.setChecked(!sw.isChecked()));
    }
    @Override public void onCreate(Bundle state){
        super.onCreate(state);prefs=getSharedPreferences("prefs",0);DatingListener.ensureChannel(this);
        getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setClipToPadding(false);scroll.setVerticalScrollBarEnabled(false);scroll.setBackgroundColor(BG);
        root=vertical();root.setPadding(dp(20),dp(14),dp(20),dp(28));scroll.addView(root,new ScrollView.LayoutParams(-1,-2));setContentView(scroll);
        if(Build.VERSION.SDK_INT>=35)scroll.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets b=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());v.setPadding(b.left,b.top,b.right,b.bottom);return i;});
        LinearLayout header=horizontal();header.addView(icon("♡",0xff703ba8),new LinearLayout.LayoutParams(dp(44),dp(44)));
        LinearLayout brand=vertical();LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,-2,1);bp.leftMargin=dp(12);header.addView(brand,bp);brand.addView(txt("Dating Only",23,WHITE,true));brand.addView(txt("YOUR DATING COMPANION",10,MUTED,true));TextView version=txt("v1.2",12,ACCENT,true);version.setPadding(dp(10),dp(6),dp(10),dp(6));version.setBackground(shape(0xff2d233e,20,0));header.addView(version);margin(root,header,4,20);
        LinearLayout hero=vertical();hero.setBackground(gradient(0xff7036bd,0xffa63f80,26));hero.setPadding(dp(20),dp(18),dp(20),dp(18));
        LinearLayout heroTop=horizontal();TextView eyebrow=txt("YOUR SPACE",11,0xfff6dfff,true);eyebrow.setLetterSpacing(.13f);heroTop.addView(eyebrow,new LinearLayout.LayoutParams(0,-2,1));heroTop.addView(txt("♡",32,0xfff6dfff,true));hero.addView(heroTop);
        TextView h=txt("Make a connection.",28,WHITE,true);h.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));margin(hero,h,4,8);hero.addView(txt("Get straight to Facebook Dating without the distractions.",14,0xfff5e4ff,false));gap(hero,20);hero.addView(action("Open Facebook Dating   →",()->MainActivity.openDating(this),true),new LinearLayout.LayoutParams(-1,-2));margin(root,hero,0,12);
        LinearLayout statusRow=horizontal();statusRow.setBackground(shape(CARD,16,LINE));statusRow.setPadding(dp(14),dp(12),dp(14),dp(12));statusDot=txt("●",15,ACCENT,true);statusRow.addView(statusDot);status=txt("",13,WHITE,true);LinearLayout.LayoutParams st=new LinearLayout.LayoutParams(0,-2,1);st.leftMargin=dp(10);statusRow.addView(status,st);margin(root,statusRow,0,0);
        section("Notification setup","Get alerts for Dating activity Facebook sends.");
        LinearLayout setup=card();accessState=permission(setup,"◎","Notification access","Detect Dating alerts on this device",()->startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));line(setup);
        alertState=permission(setup,"♢","Allow alerts","Show notifications from Dating Only",this::requestAlerts);root.addView(setup);
        section("Preferences","Make your notifications work for you.");
        LinearLayout settings=card();toggle(settings,"♢","Dating notifications","Forward identifiable matches, likes and messages","enabled",true);line(settings);toggle(settings,"▤","Message previews","Show sender and message when available","previews",false);line(settings);toggle(settings,"↗","Quick launch","Open Dating from the home screen icon","auto",false);line(settings);link(settings,"♫","Sound & vibration","Customize the Android alert channel",this::openAlertSettings);line(settings);link(settings,"✓","Send test alert","Check your local notification settings",this::test);root.addView(settings);
        section("More","Optional configuration and help.");
        LinearLayout more=card();LinearLayout ar=rowBase(more,"⚙","Advanced settings","Custom notification channel");advancedArrow=txt("+",23,ACCENT,true);ar.addView(advancedArrow);advanced=vertical();advanced.setVisibility(View.GONE);line(advanced);gap(advanced,12);
        advanced.addView(txt("Exact Facebook Dating channel ID",13,MUTED,true));EditText channel=new EditText(this);channel.setSingleLine(true);channel.setTextColor(WHITE);channel.setHintTextColor(MUTED);channel.setTextSize(14);channel.setPadding(dp(12),dp(12),dp(12),dp(12));channel.setBackground(shape(BG,12,LINE));channel.setHint("Automatic detection");channel.setText(prefs.getString("custom_channel",""));margin(advanced,channel,8,10);advanced.addView(action("Save channel",()->{prefs.edit().putString("custom_channel",channel.getText().toString().trim()).apply();Toast.makeText(this,"Channel saved",Toast.LENGTH_SHORT).show();},false));gap(advanced,10);more.addView(advanced);
        ar.setClickable(true);ar.setFocusable(true);ar.setOnClickListener(v->{expanded=!expanded;advanced.setVisibility(expanded?View.VISIBLE:View.GONE);advancedArrow.setText(expanded?"−":"+");});
        line(more);link(more,"?","Help & privacy","How Dating Only works",this::help);root.addView(more);
        TextView foot=txt("Made for a simpler Dating experience.\nUnofficial companion • Not affiliated with Meta",12,MUTED,false);foot.setGravity(Gravity.CENTER);margin(root,foot,24,4);
        refresh();
    }
    void requestAlerts(){if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},10);else openAlertSettings();}
    @Override public void onResume(){super.onResume();refresh();}
    @Override public void onRequestPermissionsResult(int code,String[] permissions,int[] result){super.onRequestPermissionsResult(code,permissions,result);refresh();}
    void refresh(){if(status==null||accessState==null||alertState==null)return;NotificationManager nm=getSystemService(NotificationManager.class);String enabled=Settings.Secure.getString(getContentResolver(),"enabled_notification_listeners");
        boolean listener=Build.VERSION.SDK_INT>=27?nm.isNotificationListenerAccessGranted(new ComponentName(this,DatingListener.class)):enabled!=null&&enabled.contains(getPackageName());
        NotificationChannel ch=nm.getNotificationChannel(DatingListener.CHANNEL);boolean alerts=nm.areNotificationsEnabled()&&ch!=null&&ch.getImportance()!=NotificationManager.IMPORTANCE_NONE;
        boolean forward=prefs.getBoolean("enabled",true);accessState.setText(listener?"On ✓":"Set up ›");accessState.setTextColor(listener?GREEN:ACCENT);alertState.setText(alerts?"On ✓":"Set up ›");alertState.setTextColor(alerts?GREEN:ACCENT);
        boolean ready=listener&&alerts&&forward;statusDot.setTextColor(ready?GREEN:0xffffc58f);status.setText(!forward?"Dating alerts paused":ready?"Notification forwarding enabled":"Finish notification setup");
    }
    void openAlertSettings(){startActivity(new Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName()).putExtra(Settings.EXTRA_CHANNEL_ID,DatingListener.CHANNEL));}
    void help(){new AlertDialog.Builder(this).setTitle("About Dating Only").setMessage("Facebook must stay installed and send the original notifications. Direct Dating navigation is experimental; if Facebook opens normally, choose Menu → Dating.\n\nNotification access is a broad Android permission. This app only examines official Facebook alerts for Dating indicators, locally. No network, login or persistent message history. Original Facebook alerts remain visible.\n\nLong-press the Dating Only icon and choose Settings if Quick launch is enabled. For sideloaded apps, Android may require Allow restricted settings in App info before notification access can be enabled.").setPositiveButton("Got it",null).show();}
    void test(){NotificationManager nm=getSystemService(NotificationManager.class);NotificationChannel ch=nm.getNotificationChannel(DatingListener.CHANNEL);if(!nm.areNotificationsEnabled()||ch==null||ch.getImportance()==NotificationManager.IMPORTANCE_NONE){Toast.makeText(this,"Enable alerts first",Toast.LENGTH_SHORT).show();return;}PendingIntent tap=PendingIntent.getActivity(this,10,new Intent(this,SettingsActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);try{nm.notify(99,new Notification.Builder(this,DatingListener.CHANNEL).setSmallIcon(R.drawable.ic_heart).setContentTitle("Dating Only test").setContentText("Local alerts are working. This is not a real match.").setContentIntent(tap).setAutoCancel(true).build());Toast.makeText(this,"Test alert sent",Toast.LENGTH_SHORT).show();}catch(SecurityException ex){Toast.makeText(this,"Allow notifications first",Toast.LENGTH_SHORT).show();}}
}
