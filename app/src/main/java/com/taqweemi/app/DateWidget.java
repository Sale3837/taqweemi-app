package com.taqweemi.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.icu.util.Calendar;
import android.icu.util.IslamicCalendar;
import android.icu.util.TimeZone;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

public class DateWidget extends AppWidgetProvider {
    static final String[] HM = {"محرم","صفر","ربيع الأول","ربيع الآخر","جمادى الأولى","جمادى الآخرة","رجب","شعبان","رمضان","شوال","ذو القعدة","ذو الحجة"};
    static final String[] GM = {"يناير","فبراير","مارس","أبريل","مايو","يونيو","يوليو","أغسطس","سبتمبر","أكتوبر","نوفمبر","ديسمبر"};
    static final String[] DAY = {"الأحد","الاثنين","الثلاثاء","الأربعاء","الخميس","الجمعة","السبت"};

    static String ar(long n) {
        String s = String.valueOf(n);
        StringBuilder b = new StringBuilder();
        for (char c : s.toCharArray()) b.append(c >= '0' && c <= '9' ? (char) ('٠' + (c - '0')) : c);
        return b.toString();
    }

    @Override
    public void onUpdate(Context ctx, AppWidgetManager m, int[] ids) {
        updateAll(ctx, m, ids);
    }

    static void updateAll(Context ctx, AppWidgetManager m, int[] ids) {
        TimeZone tz = TimeZone.getTimeZone("Asia/Riyadh");
        Calendar g = Calendar.getInstance(tz);
        IslamicCalendar h = new IslamicCalendar(tz);
        h.setCalculationType(IslamicCalendar.CalculationType.ISLAMIC_UMALQURA);
        h.setTimeInMillis(g.getTimeInMillis());
        String day = DAY[g.get(Calendar.DAY_OF_WEEK) - 1];
        String hij = ar(h.get(Calendar.DAY_OF_MONTH)) + " " + HM[h.get(Calendar.MONTH)] + " " + ar(h.get(Calendar.YEAR)) + " هـ";
        String gre = ar(g.get(Calendar.DAY_OF_MONTH)) + " " + GM[g.get(Calendar.MONTH)] + " " + ar(g.get(Calendar.YEAR)) + " م";
        String next = "افتح التطبيق لمواقيت الصلاة";
        try {
            String js = ctx.getSharedPreferences("tqw", Context.MODE_PRIVATE).getString("widget", null);
            if (js != null) {
                JSONObject o = new JSONObject(js);
                JSONArray p = o.getJSONArray("prayers");
                long now = System.currentTimeMillis();
                for (int i = 0; i < p.length(); i++) {
                    JSONArray it = p.getJSONArray(i);
                    long t = it.getLong(1);
                    if (t > now) {
                        Calendar c = Calendar.getInstance(tz);
                        c.setTimeInMillis(t);
                        int hh = c.get(Calendar.HOUR_OF_DAY), mm = c.get(Calendar.MINUTE);
                        String ap = hh >= 12 ? "م" : "ص";
                        int h12 = hh % 12 == 0 ? 12 : hh % 12;
                        next = "الصلاة الجاية: " + it.getString(0) + " " + ar(h12) + ":" + (mm < 10 ? "٠" : "") + ar(mm) + " " + ap;
                        break;
                    }
                }
            }
        } catch (Exception ignored) {}
        Intent open = new Intent(ctx, MainActivity.class);
        open.putExtra("page", "today.html");
        PendingIntent pi = PendingIntent.getActivity(ctx, 7, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        for (int id : ids) {
            RemoteViews v = new RemoteViews(ctx.getPackageName(), R.layout.widget_date);
            v.setTextViewText(R.id.w_day, day);
            v.setTextViewText(R.id.w_hijri, hij);
            v.setTextViewText(R.id.w_greg, gre);
            v.setTextViewText(R.id.w_next, next);
            v.setOnClickPendingIntent(R.id.w_root, pi);
            m.updateAppWidget(id, v);
        }
    }
}
