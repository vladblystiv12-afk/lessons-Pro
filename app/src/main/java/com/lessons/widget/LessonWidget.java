package com.lessons.widget;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.RemoteViews;
import java.util.Calendar;

public class LessonWidget extends AppWidgetProvider {
    static final String ACTION = "com.lessons.widget.REFRESH";

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { refreshAll(c); }

    @Override public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        if (ACTION.equals(i.getAction())) refreshAll(c);
    }

    @Override public void onDisabled(Context c) {
        ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE)).cancel(pi(c));
    }

    static PendingIntent pi(Context c) {
        Intent i = new Intent(c, LessonWidget.class).setAction(ACTION);
        return PendingIntent.getBroadcast(c, 0, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    static void refreshAll(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, LessonWidget.class));
        if (ids.length == 0) return;
        RemoteViews v = build(c);
        for (int id : ids) m.updateAppWidget(id, v);
        ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE)).setAndAllowWhileIdle(
            AlarmManager.RTC, System.currentTimeMillis() + 60000, pi(c));
    }

    static int m(String s) {
        try { String[] q = s.split(":"); return Integer.parseInt(q[0]) * 60 + Integer.parseInt(q[1]); }
        catch (Exception e) { return 0; }
    }

    static String cs(boolean caps, String s) { return caps ? s.toUpperCase() : s; }

    static RemoteViews build(Context c) {
        Schedule.load(c);
        SharedPreferences p = c.getSharedPreferences("p", 0);
        boolean caps = p.getBoolean("caps", true);
        Calendar cal = Calendar.getInstance();
        int d = cal.get(Calendar.DAY_OF_WEEK) - 1;
        int mins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE);
        String label = "Наступний урок", when = "";
        int day = d, idx = -1;
        float frac = 0;
        if (Schedule.D[d] != null) {
            for (int i = 0; i < Schedule.D[d].length && i < 8; i++) {
                int s = m(Schedule.T[i][0]), e = m(Schedule.T[i][1]);
                if (mins >= s && mins < e) { idx = i; label = "Зараз"; when = "Ще " + (e - mins) + " хв"; frac = (mins - s) / (float) Math.max(1, e - s); break; }
                if (s > mins) { idx = i; when = "О " + Schedule.T[i][0]; break; }
            }
        }
        if (idx < 0) {
            int nd = d, k = 0;
            do { nd = (nd + 1) % 7; k++; } while (Schedule.D[nd] == null && k < 8);
            if (Schedule.D[nd] != null) {
                day = nd; idx = 0;
                when = (nd == (d + 1) % 7 ? "Завтра" : Schedule.DN[nd]) + " · " + Schedule.T[0][0];
            } else day = -1;
        }
        String[] cur = day < 0 ? new String[]{"Немає уроків", "", ""} : Schedule.D[day][idx].split("\\|", -1);
        String[] inf = Schedule.info(cur[0]);
        int bg = p.getBoolean("auto", false) ? Color.parseColor(inf[2]) : p.getInt("bg", 0xFF000000);
        int tx = p.getInt("tx", 0xFFFFFFFF), ac = p.getInt("ac", 0xFFFF2D2D);
        int dim = (tx & 0xFFFFFF) | 0xB3000000;
        int r = p.getInt("radius", 1);

        int[] FL = {R.layout.widget_f0, R.layout.widget_f1, R.layout.widget_f2, R.layout.widget_f3, R.layout.widget_f4, R.layout.widget_f5, R.layout.widget_f6, R.layout.widget_f7, R.layout.widget_f8, R.layout.widget_f9, R.layout.widget_f10, R.layout.widget_f11, R.layout.widget_f12, R.layout.widget_f13, R.layout.widget_f14, R.layout.widget_f15, R.layout.widget_f16};
        int fi = p.getInt("font", 0);
        RemoteViews v = new RemoteViews(c.getPackageName(), FL[fi >= 0 && fi < FL.length ? fi : 0]);
        v.setImageViewResource(R.id.bg, r == 0 ? R.drawable.bg_s : r == 2 ? R.drawable.bg_l : R.drawable.bg_m);
        v.setInt(R.id.bg, "setColorFilter", bg | 0xFF000000);
        v.setInt(R.id.bg, "setImageAlpha", p.getInt("alpha", 255));
        int tex = p.getInt("tex", 0);
        int[] TD = {0, R.drawable.tex_dots, R.drawable.tex_grid, R.drawable.tex_lines, R.drawable.tex_grain};
        if (tex > 0 && tex < TD.length) {
            v.setViewVisibility(R.id.tex, View.VISIBLE);
            v.setImageViewResource(R.id.tex, TD[tex]);
            v.setInt(R.id.tex, "setColorFilter", tx | 0xFF000000);
            v.setInt(R.id.tex, "setImageAlpha", p.getInt("texa", 45));
        } else v.setViewVisibility(R.id.tex, View.GONE);
        v.setInt(R.id.sbg, "setColorFilter", tx | 0xFF000000);
        v.setInt(R.id.sbg, "setImageAlpha", 70);
        v.setViewVisibility(R.id.side, p.getBoolean("next", true) ? View.VISIBLE : View.GONE);

        v.setTextColor(R.id.dot, ac); v.setTextColor(R.id.label, dim); v.setTextColor(R.id.name, tx);
        v.setTextColor(R.id.room, dim); v.setTextColor(R.id.when, ac); v.setTextColor(R.id.sl, dim);
        v.setTextColor(R.id.n1, tx); v.setTextColor(R.id.n2, tx); v.setTextColor(R.id.n3, tx);

        v.setTextViewText(R.id.label, cs(caps, label));
        v.setTextViewText(R.id.emoji, day < 0 ? "🎉" : Schedule.emoji(cur));
        v.setTextViewText(R.id.name, cs(caps, cur[0]));
        String rm = Schedule.room(cur);
        v.setTextViewText(R.id.room, rm.isEmpty() ? "" : cs(caps, "каб. " + rm));
        v.setViewVisibility(R.id.room, rm.isEmpty() ? View.GONE : View.VISIBLE);
        v.setTextViewText(R.id.when, cs(caps, when));

        SpannableStringBuilder sb = new SpannableStringBuilder("●●●●●●●●●●");
        int f = Math.round(frac * 10);
        if (f > 0) sb.setSpan(new ForegroundColorSpan(ac), 0, f, 0);
        if (f < 10) sb.setSpan(new ForegroundColorSpan(dim & 0x66FFFFFF | 0x66000000), f, 10, 0);
        v.setTextViewText(R.id.prog, sb);
        v.setViewVisibility(R.id.prog, day < 0 ? View.GONE : View.VISIBLE);

        int[] ns = {R.id.n1, R.id.n2, R.id.n3};
        for (int k = 0; k < 3; k++) {
            int j = idx + 1 + k;
            if (day >= 0 && j < Schedule.D[day].length && j < 8) {
                String[] x = Schedule.D[day][j].split("\\|", -1);
                String t = Schedule.emoji(x) + " " + x[0] + "\n" + Schedule.T[j][0] + (Schedule.room(x).isEmpty() ? "" : " · " + Schedule.room(x));
                v.setTextViewText(ns[k], cs(caps, t));
                v.setViewVisibility(ns[k], View.VISIBLE);
            } else if (k == 0) {
                v.setTextViewText(ns[k], cs(caps, "Уроки закінчились"));
            } else v.setViewVisibility(ns[k], View.GONE);
        }
        Intent open = new Intent(c, MainActivity.class);
        v.setOnClickPendingIntent(R.id.root, PendingIntent.getActivity(c, 1, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
        return v;
    }
}
