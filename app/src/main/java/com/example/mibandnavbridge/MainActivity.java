package com.example.mibandnavbridge;

import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.TextView;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationManagerCompat;

public class MainActivity extends Activity {

    private static final String CHANNEL_ID = "miband_nav_bridge_channel";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        createNotificationChannel();

        Button btnOpenListener = findViewById(R.id.btn_open_listener);
        Button btnOpenNotify = findViewById(R.id.btn_open_notify);
        TextView tvStatus = findViewById(R.id.tv_status);

        btnOpenListener.setOnClickListener(v -> openNotificationAccessSettings());
        btnOpenNotify.setOnClickListener(v -> requestNotificationPermission());

        boolean enabled = NotificationManagerCompat.getEnabledListenerPackages(this).contains(getPackageName());
        tvStatus.setText(enabled ? "Notification access: 已开启" : "Notification access: 未开启");

        // start foreground service
        startService(new Intent(this, NotificationPoster.class));
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "MiBand Nav Bridge", NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("用于转发导航通知到手环（通过手环配套 App）。");
            NotificationManager nm = (NotificationManager) getSystemService(NotificationManager.class);
            nm.createNotificationChannel(channel);
        }
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1001);
        }
    }

    private void openNotificationAccessSettings() {
        startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
    }
}
