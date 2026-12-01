package com.zikr.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.PowerManager;

public class AlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String type = intent.getStringExtra("type");
        if (type == null) return;

        int hour = intent.getIntExtra("hour", 0);
        int minute = intent.getIntExtra("minute", 0);

        PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        PowerManager.WakeLock wl = null;
        if (pm != null) {
            wl = pm.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK,
                "zikr:alarm");
            wl.acquire(10000);
        }

        try {
            NotificationHelper.showAzkarReminder(context, type);

            SharedPreferences prefs = context.getSharedPreferences(
                AlarmScheduler.PREFS, Context.MODE_PRIVATE);
            boolean stillEnabled = prefs.getBoolean(type + "_scheduled", false);
            if (stillEnabled) {
                AlarmScheduler.schedule(context, type, hour, minute);
            }
        } finally {
            if (wl != null && wl.isHeld()) {
                wl.release();
            }
        }
    }
}
