package com.oma.astra;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;

/** Shows a notification when a message arrives (the message carries only data; this app builds the notification). */
public class AstraFcmService extends FirebaseMessagingService {

    @Override
    public void onNewToken(String token) {
        // The page registers the phone again each time it opens, so nothing to do here.
    }

    @Override
    public void onMessageReceived(RemoteMessage msg) {
        try {
            Map<String, String> d = msg.getData();
            if (d == null || d.isEmpty()) return;
            String ti = d.get("ti"), bo = d.get("bo"), ss = d.get("ss"), tg = d.get("tg"), tp = d.get("tp"), ac = d.get("ac");
            String ch = d.get("ch"), cn = d.get("cn");
            if (ch == null || ch.length() == 0) ch = "ntf_x";
            if (cn == null || cn.length() == 0) cn = "Astra";
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationChannel c = new NotificationChannel(ch, cn, NotificationManager.IMPORTANCE_HIGH);
                nm.createNotificationChannel(c);
            }
            int seed = (int) (System.currentTimeMillis() & 0xfffffff);
            NotificationCompat.Builder b = new NotificationCompat.Builder(this, ch)
                .setSmallIcon(R.drawable.ic_stat_astra)
                .setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher))
                .setContentTitle(ti == null ? "Astra" : ti)
                .setContentText(bo == null ? "" : bo)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(bo == null ? "" : bo))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setColor(0xFF0E403D)
                .setAutoCancel(true);
            if (ss != null && ss.length() > 0) b.setSubText(ss);
            b.setContentIntent(tapIntent(tp, "", seed));
            if (ac != null && ac.length() > 0) {
                JSONArray a = new JSONArray(ac);
                for (int i = 0; i < a.length() && i < 2; i++) {
                    JSONObject o = a.getJSONObject(i);
                    String id = o.optString("id", "open");
                    b.addAction(0, o.optString("l", "Open"), tapIntent(tp, id, seed + 1 + i));
                }
            }
            nm.notify(tg == null ? "astra" : tg, 1, b.build());
        } catch (Exception e) {
            // never crash on a bad message
        }
    }

    private PendingIntent tapIntent(String tp, String ac, int code) {
        Intent i = new Intent(this, MainActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        if (tp != null) i.putExtra("astra_tap", tp);
        i.putExtra("astra_ac", ac);
        int fl = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) fl |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getActivity(this, code, i, fl);
    }
}
