package com.touchetonnez;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import java.util.Calendar;

public class AlarmScheduler {

    public static final String PREFS = "prefs";
    public static final String KEY_START = "start";
    public static final String KEY_END = "end";
    public static final String KEY_ACTIVE = "active";

    public static void scheduleNext(Context context) {
        SharedPreferences p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (!p.getBoolean(KEY_ACTIVE, false)) {
            cancel(context);
            return;
        }
        int start = p.getInt(KEY_START, 8);
        int end = p.getInt(KEY_END, 22);

        Calendar now = Calendar.getInstance();
        Calendar next = null;

        for (int day = 0; day < 2 && next == null; day++) {
            for (int h = 0; h < 24; h++) {
                if (h < start || h > end) continue;
                int minute = (h % 12 == 0) ? 12 : (h % 12);
                Calendar c = Calendar.getInstance();
                c.add(Calendar.DAY_OF_YEAR, day);
                c.set(Calendar.HOUR_OF_DAY, h);
                c.set(Calendar.MINUTE, minute);
                c.set(Calendar.SECOND, 0);
                c.set(Calendar.MILLISECOND, 0);
                if (c.after(now)) {
                    next = c;
                    break;
                }
            }
        }
        if (next == null) return;

        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pi = pendingIntent(context);
        if (android.os.Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
            am.set(AlarmManager.RTC_WAKEUP, next.getTimeInMillis(), pi);
        } else {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.getTimeInMillis(), pi);
        }
    }

    public static void cancel(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        am.cancel(pendingIntent(context));
    }

    private static PendingIntent pendingIntent(Context context) {
        Intent i = new Intent(context, AlarmReceiver.class);
        return PendingIntent.getBroadcast(context, 0, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
