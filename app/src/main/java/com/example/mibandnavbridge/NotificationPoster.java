package com.example.mibandnavbridge;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

public class NotificationPoster extends Service {
    private static final String TAG = "NotificationPoster";
    private static final int FG_ID = 8888;
    private static final String CHANNEL_ID = "miband_nav_bridge_channel";

    @Override
    public void onCreate() {
        super.onCreate();
        startForeground(FG_ID, buildForegroundNotification("MiBandNavBridge 正在运行")); 
    }

    private Notification buildForegroundNotification(String text) {
        NotificationCompat.Builder b = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("MiBandNavBridge")
                .setContentText(text)
                .setSmallIcon(android.R.drawable.ic_menu_mylocation)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setCategory(NotificationCompat.CATEGORY_SERVICE);
        return b.build();
    }

    public static void postNavigationNotification(Context ctx, String text) {
        try {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            NotificationCompat.Builder b = new NotificationCompat.Builder(ctx, CHANNEL_ID)
                    .setContentTitle("导航")
                    .setContentText(text)
                    .setSmallIcon(android.R.drawable.ic_menu_compass)
                    .setAutoCancel(false)
                    .setOngoing(true)
                    .setPriority(NotificationCompat.PRIORITY_HIGH);

            // attach action/icon hint for direction (simple heuristic)
            if (text.contains("右转") || text.toLowerCase().contains("turn right")) {
                b.setSmallIcon(android.R.drawable.arrow_up_float);
            } else if (text.contains("左转") || text.toLowerCase().contains("turn left")) {
                b.setSmallIcon(android.R.drawable.ic_media_previous);
            }

            nm.notify(12345, b.build());
            Log.i(TAG, "Posted nav notification: " + text);
        } catch (Exception e) {
            Log.e(TAG, "postNavigationNotification error", e);
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
