package com.datingfinder.app;
import android.app.*;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.graphics.*;
import android.graphics.drawable.*;
import android.content.res.ColorStateList;
import android.text.InputFilter;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import org.json.*;
import java.util.*;

public class MainActivity extends Activity {
 static final int BG=0xff100e18,CARD=0xff201a2b,LINE=0xff40354f,WHITE=0xfffbf7ff,MUTED=0xffc9bfd5,PINK=0xffedb3ff;
 LinearLayout root,history; EditText first,last,city,school,work; Switch remember; SharedPreferences prefs;
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 GradientDrawable shape(int c,int r,int s){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));if(s!=0)d.setStroke(dp(1),s);return d;}
 LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.create("sans-serif-medium",0));return t;}
 void add(LinearLayout l,View v,int top,int bottom){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(top);p.bottomMargin=dp(bottom);l.addView(v,p);}
 LinearLayout card(){LinearLayout l=column();l.setPadding(dp(16),dp(16),dp(16),dp(16));l.setBackground(shape(CARD,24,LINE));return l;}
 TextView button(String s,boolean primary,Runnable action){TextView t=text(s,16,primary?0xff412157:WHITE,true);t.setGravity(Gravity.CENTER);t.setPadding(dp(14),dp(16),dp(14),dp(16));t.setMinHeight(dp(54));t.setBackground(new RippleDrawable(ColorStateList.valueOf(0x22ffffff),shape(primary?0xfff1dfff:0xff463454,16,0),null));t.setClickable(true);t.setFocusable(true);t.setOnClickListener(v->action.run());return t;}
 EditText field(LinearLayout l,String label,String hint){add(l,text(label,13,MUTED,true),12,6);EditText e=new EditText(this);e.setSingleLine(true);e.setTextSize(16);e.setTextColor(WHITE);e.setHintTextColor(0xffa99db7);e.setHint(hint);e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(100)});e.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS);e.setPadding(dp(13),dp(12),dp(13),dp(12));e.setBackground(shape(BG,14,LINE));e.setMinHeight(dp(50));l.addView(e,new LinearLayout.LayoutParams(-1,-2));return e;}
 @Override public void onCreate(Bundle b){super.onCreate(b);prefs=getSharedPreferences("local",0);
 ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(BG);scroll.setClipToPadding(false);root=column();root.setPadding(dp(20),dp(16),dp(20),dp(30));root.setFocusableInTouchMode(true);scroll.addView(root);setContentView(scroll);
 if(Build.VERSION.SDK_INT>=35)scroll.setOnApplyWindowInsetsListener((v,i)->{Insets bars=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());v.setPadding(bars.left,bars.top,bars.right,Math.max(bars.bottom,i.getInsets(WindowInsets.Type.ime()).bottom));return i;});
 LinearLayout header=row();TextView badge=text("♡",27,WHITE,true);badge.setGravity(Gravity.CENTER);badge.setBackground(shape(0xff7739be,16,0));header.addView(badge,new LinearLayout.LayoutParams(dp(46),dp(46)));LinearLayout brand=column();LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.leftMargin=dp(12);header.addView(brand,p);brand.addView(text("Dating Finder",24,WHITE,true));brand.addView(text("PUBLIC PROFILE SEARCH",10,MUTED,true));header.addView(text("v1.0",12,PINK,true));add(root,header,0,20);
 LinearLayout hero=column();GradientDrawable gradient=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff6733b7,0xffa73c83});gradient.setCornerRadius(dp(26));hero.setBackground(gradient);hero.setPadding(dp(20),dp(20),dp(20),dp(20));add(hero,text("Find a connection",27,WHITE,true),0,6);hero.addView(text("Search Facebook using a name someone has shared with you.",14,0xfff7e5ff,false));add(root,hero,0,18);
 LinearLayout form=card();form.addView(text("Search details",20,WHITE,true));first=field(form,"First name","Required");last=field(form,"Last name","Optional");city=field(form,"City","Optional");school=field(form,"School","Optional");work=field(form,"Workplace","Optional");remember=new Switch(this);remember.setText("Save search on this device");remember.setTextColor(MUTED);remember.setTextSize(14);remember.setChecked(prefs.getBoolean("remember",false));remember.setOnCheckedChangeListener((v,c)->{prefs.edit().putBoolean("remember",c).apply();});add(form,remember,12,8);
 add(form,button("Search Facebook  →",true,()->search(false)),8,0);add(form,button("Search public Google results  ↗",false,()->search(true)),10,0);add(form,button("Clear fields",false,this::clear),10,0);root.addView(form);
 LinearLayout h=row();h.addView(text("Recent searches",18,WHITE,true),new LinearLayout.LayoutParams(0,-2,1));TextView clear=text("Clear",14,PINK,true);clear.setPadding(dp(12),dp(12),dp(4),dp(12));clear.setOnClickListener(v->{prefs.edit().remove("history").apply();renderHistory();});h.addView(clear);add(root,h,20,4);history=card();root.addView(history);renderHistory();
 add(root,text("Privacy & accuracy",16,WHITE,true),24,6);root.addView(text("Only ordinary Facebook and public web searches. No Dating access, automatic identification, scraping or account collection. Search terms go to the service you select. A matching name is not proof of identity; respect people's privacy and contact preferences.",13,MUTED,false));add(root,text("Unofficial • Not affiliated with Meta",12,MUTED,false),16,0);
 root.requestFocus();
 }
 String val(EditText e){return e.getText().toString().trim();}
 String clean(String s){return s.replaceAll("[\\p{Cntrl}]", " ").replaceAll("\\s+"," ").trim();}
 String[] values(){return new String[]{clean(val(first)),clean(val(last)),clean(val(city)),clean(val(school)),clean(val(work))};}
 void clear(){for(EditText e:new EditText[]{first,last,city,school,work})e.setText("");root.requestFocus();}
 void search(boolean google){String[] a=values();if(a[0].isEmpty()){first.setError("Enter a first name");first.requestFocus();return;}String name=(a[0]+" "+a[1]).trim();StringBuilder q=new StringBuilder(google?"site:facebook.com "+name:name);for(int i=2;i<a.length;i++)if(!a[i].isEmpty())q.append(" ").append(a[i]);
 if(remember.isChecked())save(a);
 ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(first.getWindowToken(),0);
 Uri u=Uri.parse(google?"https://www.google.com/search":"https://www.facebook.com/search/people/").buildUpon().appendQueryParameter("q",q.toString()).build();
 try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(ActivityNotFoundException e){Toast.makeText(this,"Install a web browser to search",Toast.LENGTH_LONG).show();}
 }
 JSONArray read(){try{return new JSONArray(prefs.getString("history","[]"));}catch(JSONException e){return new JSONArray();}}
 void save(String[] a){JSONArray item=new JSONArray(Arrays.asList(a));JSONArray prev=read(),next=new JSONArray();next.put(item);for(int i=0;i<prev.length()&&next.length()<12;i++){JSONArray x=prev.optJSONArray(i);if(x!=null&&!x.toString().equals(item.toString()))next.put(x);}prefs.edit().putString("history",next.toString()).apply();renderHistory();}
 void renderHistory(){history.removeAllViews();JSONArray list=read();if(list.length()==0){history.addView(text("No saved searches. History is optional.",14,MUTED,false));return;}for(int i=0;i<list.length();i++){JSONArray a=list.optJSONArray(i);if(a==null)continue;String name=(a.optString(0)+" "+a.optString(1)).trim();LinearLayout r=row();TextView t=text(name,16,WHITE,true);t.setPadding(0,dp(12),0,dp(12));r.addView(t,new LinearLayout.LayoutParams(0,-2,1));TextView arrow=text("›",23,PINK,true);r.addView(arrow);r.setOnClickListener(v->{EditText[] es={first,last,city,school,work};for(int k=0;k<es.length;k++)es[k].setText(a.optString(k));Toast.makeText(this,"Search details restored",Toast.LENGTH_SHORT).show();});history.addView(r);if(i<list.length()-1){View div=new View(this);div.setBackgroundColor(LINE);history.addView(div,new LinearLayout.LayoutParams(-1,dp(1)));}}}
}
