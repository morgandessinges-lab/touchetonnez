package com.touchetonnez;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class AlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        NotificationManager nm =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        NotificationChannel channel = new NotificationChannel(
                "nez", "Touche ton nez", NotificationManager.IMPORTANCE_HIGH);
        nm.createNotificationChannel(channel);

        Notification n = new Notification.Builder(context, "nez")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Touche ton nez")
                .setAutoCancel(true)
                .build();
        nm.notify(1, n);

        AlarmScheduler.scheduleNext(context);
    }
}
