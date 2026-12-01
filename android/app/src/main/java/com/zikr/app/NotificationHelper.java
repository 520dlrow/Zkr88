package com.zikr.app;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

public class NotificationHelper {

    public static final String CHANNEL_ID = "azkar_reminders";

    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = context.getSystemService(NotificationManager.class);
            if (nm == null) return;

            NotificationChannel existing = nm.getNotificationChannel(CHANNEL_ID);
            if (existing != null) return;

            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "تذكير الأذكار",
                NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("تنبيهات أذكار الصباح والمساء بصيغة منبثقة");
            channel.enableVibration(true);
            channel.enableLights(true);
            channel.setShowBadge(true);
            channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            channel.setBypassDnd(false);
            nm.createNotificationChannel(channel);
        }
    }

    public static void showAzkarReminder(Context context, String type) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        boolean isMorning = "morning".equals(type);
        String title = isMorning ? "حان وقت أذكار الصباح" : "حان وقت أذكار المساء";
        String body = isMorning
            ? "ابدأ يومك بذكر الله — اضغط لفتح أذكار الصباح"
            : "اختم يومك بذكر الله — اضغط لفتح أذكار المساء";
        String targetTab = isMorning ? "sabah" : "masaa";

        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.putExtra("open_tab", targetTab);

        int piFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            piFlags |= PendingIntent.FLAG_IMMUTABLE;
        }

        PendingIntent pi = PendingIntent.getActivity(
            context, type.hashCode(), intent, piFlags);

        long[] vibrationPattern = new long[]{0, 200, 120, 200};

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setVibrate(vibrationPattern)
            .setAutoCancel(true)
            .setOnlyAlertOnce(false)
            .setContentIntent(pi);

        try {
            NotificationManagerCompat nm = NotificationManagerCompat.from(context);
            nm.notify(type.hashCode(), builder.build());
        } catch (SecurityException ignored) {}
    }
}
