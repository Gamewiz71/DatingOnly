package com.datingonly.app;
import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
public class MainActivity extends Activity {
    static final String FB = "com.facebook.katana";
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (!getSharedPreferences("prefs",0).getBoolean("auto",false)) {
            startActivity(new Intent(this, SettingsActivity.class));
        } else { openDating(this); }
        finish();
    }
    static void openDating(Activity a) {
        String[] links = {"fb://dating", "https://www.facebook.com/dating"};
        for (String link : links) {
            try {
                a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(link)).setPackage(FB));
                return;
            } catch (ActivityNotFoundException | SecurityException ignored) { }
        }
        Intent fallback = a.getPackageManager().getLaunchIntentForPackage(FB);
        if (fallback != null) {
            Toast.makeText(a,"Open Menu → Dating in Facebook if it does not open directly.",Toast.LENGTH_LONG).show();
            a.startActivity(fallback);
        } else Toast.makeText(a,"Install the official Facebook app first.",Toast.LENGTH_LONG).show();
    }
}
