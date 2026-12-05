package com.datingonly.app;
import android.app.*;
import android.content.*;
import android.os.*;
import android.service.notification.*;
import java.util.*;
public class DatingListener extends NotificationListenerService {
    static final String CHANNEL = "dating_alerts";
    static final String PREFS = "prefs";
    private final LinkedHashMap<String,String> seen = new LinkedHashMap<>();
    static void ensureChannel(Context c) {
        NotificationChannel channel = new NotificationChannel(CHANNEL,"Dating alerts",NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription("Facebook Dating alerts forwarded locally"); channel.enableVibration(true);
        c.getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }
    static String value(CharSequence s) { return s == null ? "" : s.toString(); }
    static String lower(String s) { return s.toLowerCase(Locale.ROOT); }
    static boolean dating(String channel, String content) {
        String ch = lower(channel), msg = lower(content);
        return ch.contains("dating") || msg.matches("(?s).*\\bfacebook dating\\b.*") || msg.matches("(?s).*\\bdating (profile|match|message|like|notification|crush)\\b.*") || msg.matches("(?s).*\\b(on|in|from) dating\\b.*") || msg.trim().equals("dating");
    }
    @Override public void onListenerConnected() { ensureChannel(this); }
    @Override public void onNotificationPosted(StatusBarNotification sbn) {
        if (!MainActivity.FB.equals(sbn.getPackageName())) return;
        Notification n = sbn.getNotification();
        if ((n.flags & Notification.FLAG_GROUP_SUMMARY) != 0) return;
        Bundle e = n.extras;
        if (e == null) return;
        String title = value(e.getCharSequence(Notification.EXTRA_TITLE));
        String body = value(e.getCharSequence(Notification.EXTRA_BIG_TEXT));
        if (body.isEmpty()) body = value(e.getCharSequence(Notification.EXTRA_TEXT));
        String sub = value(e.getCharSequence(Notification.EXTRA_SUB_TEXT));
        String channel = value(n.getChannelId());
        Ranking rank = new Ranking(); RankingMap map = getCurrentRanking();
        if (map != null && map.getRanking(sbn.getKey(),rank) && rank.getChannel()!=null) channel += " " + value(rank.getChannel().getName());
        SharedPreferences p = getSharedPreferences(PREFS,0);
        String custom = p.getString("custom_channel", "").trim();
        boolean match = dating(channel,title+"\n"+body+"\n"+sub) || (!custom.isEmpty() && custom.equals(n.getChannelId()));
        if (!match || !p.getBoolean("enabled",true)) return;
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED) return;
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (!manager.areNotificationsEnabled()) return;
        String signature = title+"\n"+body+"\n"+sub;
        if (signature.equals(seen.get(sbn.getKey()))) return;
        seen.put(sbn.getKey(),signature); if(seen.size()>128) seen.remove(seen.keySet().iterator().next());
        boolean previews = p.getBoolean("previews",false);
        String text = lower(title+" "+body);
        String kind = text.contains("message") ? "New Dating message" : text.contains("match") ? "Dating match" : text.contains("like") ? "Dating like" : "Facebook Dating alert";
        PendingIntent tap = n.contentIntent;
        if (tap == null) tap = PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        ensureChannel(this);
        Notification alert = new Notification.Builder(this,CHANNEL).setSmallIcon(com.datingonly.app.R.drawable.ic_heart)
            .setContentTitle(previews && !title.isEmpty()?title:kind).setContentText(previews && !body.isEmpty()?body:"Open Facebook Dating")
            .setStyle(new Notification.BigTextStyle().bigText(previews && !body.isEmpty()?body:"Open Facebook Dating"))
            .setContentIntent(tap).setAutoCancel(true).setVisibility(Notification.VISIBILITY_PRIVATE).setCategory(Notification.CATEGORY_SOCIAL).build();
        try { manager.notify(sbn.getKey(),1,alert); } catch(SecurityException ignored) { return; }
        // Do not cancel the original Facebook notification: it remains available if forwarding fails.
    }
    @Override public void onNotificationRemoved(StatusBarNotification sbn) { if(MainActivity.FB.equals(sbn.getPackageName())) seen.remove(sbn.getKey()); }
}
