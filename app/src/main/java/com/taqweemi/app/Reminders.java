package com.taqweemi.app;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import org.json.JSONArray;
import org.json.JSONObject;


public class Reminders {
    static final String PREF = "tqw_alarms";

    static void setGroup(Context ctx, String group, String json) {
        SharedPreferences sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        cancelAll(ctx, sp.getString(group, "[]"));
        sp.edit().putString(group, json).apply();
        scheduleAll(ctx, json);
    }

    static void rescheduleEverything(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        for (String k : sp.getAll().keySet()) scheduleAll(ctx, sp.getString(k, "[]"));
    }

    private static PendingIntent pi(Context ctx, int id, String title, String body, String ch) {
        Intent i = new Intent(ctx, ReminderReceiver.class);
        i.putExtra("id", id); i.putExtra("title", title); i.putExtra("body", body); i.putExtra("ch", ch);
        return PendingIntent.getBroadcast(ctx, id, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static void scheduleAll(Context ctx, String json) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        long now = System.currentTimeMillis();
        try {
            JSONArray a = new JSONArray(json);
            for (int n = 0; n < a.length(); n++) {
                JSONObject o = a.getJSONObject(n);
                long t = o.getLong("t");
                if (t <= now) continue;
                PendingIntent p = pi(ctx, o.getInt("id"), o.optString("title"), o.optString("body"), o.optString("ch", "rem"));
                boolean exact = true;
                if (Build.VERSION.SDK_INT >= 31) exact = am.canScheduleExactAlarms();
                if (exact) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, p);
                else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, p);
            }
        } catch (Exception ignored) {}
    }

    private static void cancelAll(Context ctx, String json) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        try {
            JSONArray a = new JSONArray(json);
            for (int n = 0; n < a.length(); n++) {
                JSONObject o = a.getJSONObject(n);
                am.cancel(pi(ctx, o.getInt("id"), "", "", "rem"));
            }
        } catch (Exception ignored) {}
    }

    static void channels(Context ctx) {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager nm = ctx.getSystemService(NotificationManager.class);
        if (nm == null) return;
        NotificationChannel a = new NotificationChannel("adhan", "مواقيت الصلاة", NotificationManager.IMPORTANCE_HIGH);
        a.setDescription("تنبيه عند دخول وقت كل صلاة");
        NotificationChannel r = new NotificationChannel("rem", "التذكيرات", NotificationManager.IMPORTANCE_DEFAULT);
        r.setDescription("الراتب والكهف والأذكار والأيام البيض");
        nm.createNotificationChannel(a);
        nm.createNotificationChannel(r);
    }

    static void show(Context ctx, int id, String title, String body, String ch) {
        channels(ctx);
        Intent open = new Intent(ctx, MainActivity.class);
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent cp = PendingIntent.getActivity(ctx, 1, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        NotificationCompat.Builder b = new NotificationCompat.Builder(ctx, "adhan".equals(ch) ? "adhan" : "rem")
                .setSmallIcon(R.drawable.ic_stat)
                .setColor(0xFFC9A24A)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setAutoCancel(true)
                .setContentIntent(cp)
                .setPriority("adhan".equals(ch) ? NotificationCompat.PRIORITY_HIGH : NotificationCompat.PRIORITY_DEFAULT);
        try { NotificationManagerCompat.from(ctx).notify(id, b.build()); } catch (SecurityException ignored) {}
    }
}
