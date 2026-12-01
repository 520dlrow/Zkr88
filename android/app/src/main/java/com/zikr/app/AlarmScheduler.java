package com.zikr.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import java.util.Calendar;

public class AlarmScheduler {

    public static final String PREFS = "zikr_prefs";
    public static final String KEY_VIBRATION = "vibration_enabled";

    public static boolean schedule(Context context, String type, int hour, int minute) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return false;

        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        prefs.edit()
            .putInt(type + "_hour", hour)
            .putInt(type + "_minute", minute)
            .putBoolean(type + "_scheduled", true)
            .apply();

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        if (cal.getTimeInMillis() <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }

        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.setAction("com.zikr.app.ALARM_" + type.toUpperCase());
        intent.putExtra("type", type);
        intent.putExtra("hour", hour);
        intent.putExtra("minute", minute);

        int requestCode = "morning".equals(type) ? 1001 : 1002;

        int piFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            piFlags |= PendingIntent.FLAG_IMMUTABLE;
        }

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
            context, requestCode, intent, piFlags);

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (am.canScheduleExactAlarms()) {
                    am.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pendingIntent);
                } else {
                    am.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pendingIntent);
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pendingIntent);
            } else {
                am.setExact(
                    AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pendingIntent);
            }
            return true;
        } catch (SecurityException e) {
            try {
                am.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pendingIntent);
                return true;
            } catch (Exception ex) {
                return false;
            }
        }
    }

    public static void cancel(Context context, String type) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(type + "_scheduled", false).apply();

        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.setAction("com.zikr.app.ALARM_" + type.toUpperCase());

        int requestCode = "morning".equals(type) ? 1001 : 1002;

        int piFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            piFlags |= PendingIntent.FLAG_IMMUTABLE;
        }

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
            context, requestCode, intent, piFlags);

        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am != null) {
            am.cancel(pendingIntent);
        }
    }
}
