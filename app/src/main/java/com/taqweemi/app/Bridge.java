package com.taqweemi.app;

import android.app.AlarmManager;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.webkit.JavascriptInterface;

public class Bridge {
    private final Context ctx;
    Bridge(Context c) { ctx = c.getApplicationContext(); }

    /** items: JSON array of {id:int, t:epochMillis, title, body, ch:"adhan"|"rem"} */
    @JavascriptInterface
    public void scheduleGroup(String group, String itemsJson) {
        Reminders.setGroup(ctx, group, itemsJson);
    }

    @JavascriptInterface
    public void cancelGroup(String group) {
        Reminders.setGroup(ctx, group, "[]");
    }

    @JavascriptInterface
    public boolean canExact() {
        if (Build.VERSION.SDK_INT < 31) return true;
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        return am != null && am.canScheduleExactAlarms();
    }

    @JavascriptInterface
    public void openExactSettings() {
        if (Build.VERSION.SDK_INT >= 31) {
            Intent i = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + ctx.getPackageName()));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try { ctx.startActivity(i); } catch (Exception ignored) {}
        }
    }

    /** json: {city:"", prayers:[[name, epochMillis],...]} */
    @JavascriptInterface
    public void setWidget(String json) {
        ctx.getSharedPreferences("tqw", Context.MODE_PRIVATE).edit().putString("widget", json).apply();
        AppWidgetManager m = AppWidgetManager.getInstance(ctx);
        int[] ids = m.getAppWidgetIds(new ComponentName(ctx, DateWidget.class));
        if (ids != null && ids.length > 0) DateWidget.updateAll(ctx, m, ids);
    }

    @JavascriptInterface
    public void testNotification() {
        Reminders.show(ctx, 99999, "تقويمي", "التنبيهات شغالة ✓", "rem");
    }
}
