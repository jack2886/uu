package com.example.mibandnavbridge;

import android.content.Context;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.util.Log;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NavListenerService extends NotificationListenerService {
    private static final String TAG = "NavListenerService";
    private static final String GAODE_PKG = "com.autonavi.minimap";

    // regex patterns for extracting directions and distances (CN/EN)
    private static final Pattern CN_PATTERN = Pattern.compile("(前方|右转|左转|直行|到达).{0,20}?([0-9]{1,5})?\u7c73?");
    private static final Pattern EN_PATTERN = Pattern.compile("(turn right|turn left|go straight|arrive).{0,20}?([0-9]{1,6})?\\s?(m|km)?", Pattern.CASE_INSENSITIVE);

    @Override
    public void onListenerConnected() {
        super.onListenerConnected();
        Log.i(TAG, "Listener connected");
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        super.onNotificationPosted(sbn);
        try {
            String pkg = sbn.getPackageName();
            if (GAODE_PKG.equals(pkg)) {
                CharSequence title = sbn.getNotification().extras.getCharSequence("android.title");
                CharSequence text = sbn.getNotification().extras.getCharSequence("android.text");
                String combined = ((title != null ? title.toString() : "") + " " + (text != null ? text.toString() : "")).trim();
                Log.i(TAG, "Gaode notification: " + combined);

                String navTip = parseGaodeNotification(combined, getApplicationContext());
                if (navTip != null && !navTip.isEmpty()) {
                    // post our notification so Mi Fit / Zepp Life can forward it to the band
                    NotificationPoster.postNavigationNotification(getApplicationContext(), navTip);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "onNotificationPosted error", e);
        }
    }

    private String parseGaodeNotification(String text, Context ctx) {
        if (text == null || text.isEmpty()) return null;

        // remove newlines
        text = text.replaceAll("\\n", " ").trim();

        // try Chinese pattern first
        Matcher m = CN_PATTERN.matcher(text);
        if (m.find()) {
            String dir = m.group(1) != null ? m.group(1) : "";
            String dist = m.group(2) != null ? m.group(2) : "";
            return String.format(Locale.getDefault(), "%s %s米", dir, dist).trim();
        }

        // try English pattern
        m = EN_PATTERN.matcher(text);
        if (m.find()) {
            String dir = m.group(1) != null ? m.group(1) : "";
            String dist = m.group(2) != null ? m.group(2) : "";
            String unit = m.group(3) != null ? m.group(3) : "";
            return String.format(Locale.getDefault(), "%s %s%s", dir, dist, unit).trim();
        }

        // fallback: if contains common keywords, return short text
        if (text.contains("前方") || text.contains("右转") || text.contains("左转") || text.toLowerCase().contains("turn")) {
            // limit length
            return text.length() > 40 ? text.substring(0, 40) + "..." : text;
        }
        return null;
    }
}
