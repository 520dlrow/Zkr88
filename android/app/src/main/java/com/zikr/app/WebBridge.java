package com.zikr.app;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;
import android.webkit.JavascriptInterface;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import java.util.Locale;

public class WebBridge {

    public static final int REQ_NOTIFICATIONS = 1001;

    private final Activity activity;
    private final Context context;
    private final SharedPreferences prefs;

    public WebBridge(Activity activity, Context context) {
        this.activity = activity;
        this.context = context;
        this.prefs = context.getSharedPreferences(AlarmScheduler.PREFS, Context.MODE_PRIVATE);
    }

    @JavascriptInterface
    public void vibrate() {
        if (!prefs.getBoolean(AlarmScheduler.KEY_VIBRATION, true)) return;
        Vibrator v = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        if (v == null || !v.hasVibrator()) return;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                v.vibrate(40);
            }
        } catch (Exception ignored) {}
    }

    @JavascriptInterface
    public boolean getVibrationEnabled() {
        return prefs.getBoolean(AlarmScheduler.KEY_VIBRATION, true);
    }

    @JavascriptInterface
    public void setVibrationEnabled(boolean enabled) {
        prefs.edit().putBoolean(AlarmScheduler.KEY_VIBRATION, enabled).apply();
    }

    @JavascriptInterface
    public boolean hasNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    @JavascriptInterface
    public void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (!hasNotificationPermission()) {
                activity.runOnUiThread(() -> ActivityCompat.requestPermissions(
                    activity,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    REQ_NOTIFICATIONS
                ));
            }
        }
    }

    @JavascriptInterface
    public boolean canScheduleExactAlarms() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            return am != null && am.canScheduleExactAlarms();
        }
        return true;
    }

    @JavascriptInterface
    public void openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            activity.runOnUiThread(() -> {
                try {
                    Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                    intent.setData(Uri.parse("package:" + context.getPackageName()));
                    context.startActivity(intent);
                } catch (Exception e) {
                    try {
                        Intent fallback = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                        fallback.setData(Uri.parse("package:" + context.getPackageName()));
                        context.startActivity(fallback);
                    } catch (Exception ignored) {}
                }
            });
        }
    }

    @JavascriptInterface
    public boolean scheduleAlarm(String type, int hour, int minute) {
        return AlarmScheduler.schedule(context, type, hour, minute);
    }

    @JavascriptInterface
    public void cancelAlarm(String type) {
        AlarmScheduler.cancel(context, type);
    }

    @JavascriptInterface
    public String getAlarmTime(String type) {
        int h = prefs.getInt(type + "_hour", -1);
        int m = prefs.getInt(type + "_minute", -1);
        if (h < 0 || m < 0) return "";
        return String.format(Locale.US, "%02d:%02d", h, m);
    }

    @JavascriptInterface
    public boolean isAlarmScheduled(String type) {
        return prefs.getBoolean(type + "_scheduled", false);
    }
}
