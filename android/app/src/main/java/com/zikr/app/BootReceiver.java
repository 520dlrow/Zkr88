package com.zikr.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;

        SharedPreferences prefs = context.getSharedPreferences(
            AlarmScheduler.PREFS, Context.MODE_PRIVATE);

        if (prefs.getBoolean("morning_scheduled", false)) {
            int h = prefs.getInt("morning_hour", 5);
            int m = prefs.getInt("morning_minute", 30);
            AlarmScheduler.schedule(context, "morning", h, m);
        }

        if (prefs.getBoolean("evening_scheduled", false)) {
            int h = prefs.getInt("evening_hour", 17);
            int m = prefs.getInt("evening_minute", 0);
            AlarmScheduler.schedule(context, "evening", h, m);
        }
    }
}
