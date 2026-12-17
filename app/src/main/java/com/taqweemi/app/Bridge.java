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
import android.util.Base64;
import androidx.core.content.FileProvider;
import java.io.File;
import java.io.FileOutputStream;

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

    @JavascriptInterface
    public void shareText(String text) {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, text);
        Intent c = Intent.createChooser(i, "مشاركة");
        c.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try { ctx.startActivity(c); } catch (Exception ignored) {}
    }

    /** dataUrl: "data:image/png;base64,..." */
    @JavascriptInterface
    public void shareImage(String dataUrl, String text) {
        try {
            String b64 = dataUrl.substring(dataUrl.indexOf(',') + 1);
            byte[] bytes = Base64.decode(b64, Base64.DEFAULT);
            File dir = new File(ctx.getCacheDir(), "share");
            dir.mkdirs();
            File f = new File(dir, "taqweemi.png");
            FileOutputStream o = new FileOutputStream(f);
            o.write(bytes);
            o.close();
            Uri u = FileProvider.getUriForFile(ctx, ctx.getPackageName() + ".files", f);
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("image/png");
            i.putExtra(Intent.EXTRA_STREAM, u);
            i.putExtra(Intent.EXTRA_TEXT, text);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            Intent c = Intent.createChooser(i, "مشاركة");
            c.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            ctx.startActivity(c);
        } catch (Exception e) {
            shareText(text);
        }
    }
}
