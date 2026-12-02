package com.lessons.widget;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.function.IntConsumer;

public class MainActivity extends Activity {
    static final int BLK = 0xFF000000, WHT = 0xFFFFFFFF, RED = 0xFFFF2D2D, GRY = 0xFF8A8A8E, CARD = 0xFF151517, LN = 0xFF333336;
    SharedPreferences p; ScrollView sv; FrameLayout prev; LinearLayout list; int sel;
    ArrayList<EditText[]> rows = new ArrayList<>();
    static final String[] FN = {"Mono", "Sans", "Narrow", "Light", "Serif", "Casual", "Script", "Type", "Arsenal", "Geist", "P.Mono", "P.Serif", "JetBrains", "Jura", "Lora", "Poiret", "Tektur"};
    static final String[] FF = {"monospace", "sans-serif", "sans-serif-condensed", "sans-serif-light", "serif", "casual", "cursive", "serif-monospace"};
    static final int[] FR = {R.font.arsenal_sc, R.font.geist_mono, R.font.ibm_plex_mono, R.font.ibm_plex_serif, R.font.jetbrains_mono, R.font.jura, R.font.lora, R.font.poiret_one, R.font.tektur};

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    TextView tv(String t, int sp, int col, boolean bold) {
        TextView x = new TextView(this); x.setText(t); x.setTextSize(sp); x.setTextColor(col);
        x.setTypeface(Typeface.MONOSPACE, bold ? Typeface.BOLD : Typeface.NORMAL); x.setLetterSpacing(0.04f);
        return x;
    }

    GradientDrawable shape(int fill, int r, int stroke) {
        GradientDrawable g = new GradientDrawable(); g.setColor(fill); g.setCornerRadius(dp(r));
        if (stroke != 0) g.setStroke(dp(1), stroke);
        return g;
    }

    LinearLayout row() { LinearLayout l = new LinearLayout(this); l.setGravity(Gravity.CENTER_VERTICAL); return l; }

    LinearLayout.LayoutParams lp(int w, int h, float wt, int top, int right) {
        LinearLayout.LayoutParams q = new LinearLayout.LayoutParams(w, h, wt); q.topMargin = dp(top); q.rightMargin = dp(right); return q;
    }

    TextView hdr(String t) { TextView x = tv("● " + t.toUpperCase(), 12, GRY, true); x.setPadding(0, dp(24), 0, dp(8)); return x; }

    TextView chip(String t, boolean on, Runnable r) {
        TextView x = tv(t, 12, on ? BLK : WHT, true); x.setGravity(Gravity.CENTER);
        x.setBackground(shape(on ? WHT : CARD, 19, on ? 0 : LN)); x.setOnClickListener(v -> r.run());
        return x;
    }

    EditText et(String t, String hint) {
        EditText e = new EditText(this); e.setText(t); e.setHint(hint); e.setTextColor(WHT); e.setHintTextColor(0xFF555555);
        e.setTypeface(Typeface.MONOSPACE); e.setTextSize(14); e.setSingleLine(); e.setBackground(shape(CARD, 10, LN));
        e.setPadding(dp(8), dp(8), dp(8), dp(8));
        return e;
    }

    void watch(EditText e, Runnable r) {
        e.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable s) { r.run(); }
        });
    }

    String hex(int c) { return String.format("#%06X", 0xFFFFFF & c); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        p = getSharedPreferences("p", 0);
        int d = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1;
        sel = (d >= 1 && d <= 5) ? d : 1;
        getWindow().setStatusBarColor(BLK); getWindow().setNavigationBarColor(BLK);
        sv = new ScrollView(this); sv.setBackgroundColor(BLK);
        setContentView(sv);
        build();
    }

    @Override protected void onResume() { super.onResume(); if (prev != null) refresh(); }

    void refresh() {
        LessonWidget.refreshAll(this);
        prev.removeAllViews();
        prev.addView(LessonWidget.build(this).apply(this, prev));
    }

    Typeface font(int k) {
        try {
            return k < 8 ? Typeface.create(FF[k], Typeface.BOLD) : Typeface.create(getResources().getFont(FR[k - 8]), Typeface.BOLD);
        } catch (Exception e) { return Typeface.DEFAULT_BOLD; }
    }

    void preset(int bg, int tx, int ac, boolean auto) {
        p.edit().putInt("bg", bg).putInt("tx", tx).putInt("ac", ac).putBoolean("auto", auto).apply();
        build();
    }

    void build() {
        int sy = sv.getScrollY();
        LinearLayout r = new LinearLayout(this); r.setOrientation(LinearLayout.VERTICAL);
        r.setPadding(dp(16), dp(44), dp(16), dp(40));
        sv.removeAllViews(); sv.addView(r);
        r.addView(tv("● РОЗКЛАД", 24, WHT, true));
        r.addView(tv("налаштування віджета · зміни застосовуються одразу", 11, GRY, false));
        prev = new FrameLayout(this); prev.setBackground(shape(0xFF222226, 20, 0)); prev.setPadding(dp(6), dp(6), dp(6), dp(6));
        r.addView(prev, lp(-1, dp(168), 0, 14, 0));

        r.addView(hdr("Стиль"));
        LinearLayout pr = row();
        pr.addView(chip("NOTHING", false, () -> preset(BLK, WHT, RED, false)), lp(0, dp(38), 1, 0, 6));
        pr.addView(chip("LIGHT", false, () -> preset(0xFFF2F2F2, 0xFF111111, RED, false)), lp(0, dp(38), 1, 0, 6));
        pr.addView(chip("COLOR", false, () -> preset(0xFF000000, WHT, 0xFFFFE08A, true)), lp(0, dp(38), 1, 0, 0));
        r.addView(pr);
        r.addView(sw("Колір фону за предметом", "auto", false));

        r.addView(hdr("Кольори RGB"));
        r.addView(rgb("Фон", "bg", BLK)); r.addView(rgb("Текст", "tx", WHT)); r.addView(rgb("Акцент", "ac", RED));

        r.addView(hdr("Вигляд"));
        r.addView(tv("Прозорість фону", 12, WHT, false));
        SeekBar a = new SeekBar(this); a.setMax(175); a.setProgress(p.getInt("alpha", 255) - 80);
        a.getProgressDrawable().setTint(WHT); a.getThumb().setTint(RED);
        a.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int v, boolean u) { if (u) { p.edit().putInt("alpha", v + 80).apply(); refresh(); } }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        r.addView(a);
        r.addView(tv("Заокруглення", 12, WHT, false), lp(-2, -2, 0, 10, 0));
        LinearLayout rr = row();
        String[] rn = {"S", "M", "L"};
        for (int k = 0; k < 3; k++) {
            final int kk = k;
            rr.addView(chip(rn[k], p.getInt("radius", 1) == k, () -> { p.edit().putInt("radius", kk).apply(); build(); }), lp(dp(56), dp(38), 0, 6, 6));
        }
        r.addView(rr);
        r.addView(tv("Текстура фону", 12, WHT, false), lp(-2, -2, 0, 14, 0));
        LinearLayout xr = row();
        String[] tn = {"Немає", "Крапки", "Сітка", "Лінії", "Зерно"};
        for (int k = 0; k < 5; k++) {
            final int kk = k;
            xr.addView(chip(tn[k], p.getInt("tex", 0) == k, () -> { p.edit().putInt("tex", kk).apply(); build(); }), lp(0, dp(38), 1, 6, k < 4 ? 6 : 0));
        }
        r.addView(xr);
        SeekBar ta = new SeekBar(this); ta.setMax(110); ta.setProgress(p.getInt("texa", 45) - 10);
        ta.getProgressDrawable().setTint(WHT); ta.getThumb().setTint(RED);
        ta.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar x, int v, boolean u) { if (u) { p.edit().putInt("texa", v + 10).apply(); refresh(); } }
            public void onStartTrackingTouch(SeekBar x) {}
            public void onStopTrackingTouch(SeekBar x) {}
        });
        r.addView(ta, lp(-1, -2, 0, 6, 0));
        r.addView(tv("Шрифт віджета", 12, WHT, false), lp(-2, -2, 0, 14, 0));
        for (int g = 0; g * 4 < FN.length; g++) {
            LinearLayout fr = row();
            for (int k = g * 4; k < g * 4 + 4; k++) {
                if (k >= FN.length) { fr.addView(new View(this), lp(0, dp(38), 1, 6, 0)); continue; }
                final int kk = k;
                TextView fc = chip(FN[k], p.getInt("font", 0) == k, () -> { p.edit().putInt("font", kk).apply(); build(); });
                fc.setTypeface(font(k));
                fr.addView(fc, lp(0, dp(38), 1, 6, k % 4 < 3 ? 6 : 0));
            }
            r.addView(fr);
        }
        r.addView(sw("Блок «Далі»", "next", true));
        r.addView(sw("Великі літери", "caps", true));

        r.addView(hdr("Розклад"));
        LinearLayout tabs = row();
        String[] dn = {"", "Пн", "Вт", "Ср", "Чт", "Пт"};
        for (int k = 1; k <= 5; k++) {
            final int kk = k;
            tabs.addView(chip(dn[k], k == sel, () -> { sel = kk; build(); }), lp(0, dp(38), 1, 0, k < 5 ? 6 : 0));
        }
        r.addView(tabs);
        list = new LinearLayout(this); list.setOrientation(LinearLayout.VERTICAL);
        r.addView(list, lp(-1, -2, 0, 10, 0));
        drawList();

        r.addView(hdr("Дзвінки"));
        Schedule.load(this);
        ArrayList<EditText[]> ts = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            LinearLayout l = row();
            TextView n = tv((i + 1) + "", 12, GRY, true); n.setWidth(dp(22));
            EditText s = et(Schedule.T[i][0], "9:00"), e = et(Schedule.T[i][1], "9:45");
            ts.add(new EditText[]{s, e});
            watch(s, () -> saveT(ts)); watch(e, () -> saveT(ts));
            l.addView(n); l.addView(s, lp(0, -2, 1, 0, 0)); l.addView(tv("  –  ", 14, GRY, true)); l.addView(e, lp(0, -2, 1, 0, 0));
            r.addView(l, lp(-1, -2, 0, 6, 0));
        }
        TextView rs = chip("СКИНУТИ РОЗКЛАД", false, () -> {
            SharedPreferences.Editor ed = p.edit().remove("tt");
            for (int k = 1; k <= 5; k++) ed.remove("d" + k);
            ed.apply(); build();
        });
        r.addView(rs, lp(-1, dp(40), 0, 24, 0));
        refresh();
        sv.post(() -> sv.scrollTo(0, sy));
    }

    View sw(String text, String key, boolean def) {
        Switch s = new Switch(this); s.setText(text); s.setTextSize(14); s.setTextColor(WHT); s.setTypeface(Typeface.MONOSPACE);
        s.setChecked(p.getBoolean(key, def)); s.setPadding(0, dp(10), 0, dp(10));
        s.setOnCheckedChangeListener((v, on) -> { p.edit().putBoolean(key, on).apply(); refresh(); });
        return s;
    }

    View rgb(String name, String key, int def) {
        int col = p.getInt(key, def);
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(12), dp(10), dp(12), dp(10)); box.setBackground(shape(CARD, 14, 0));
        LinearLayout top = row();
        TextView swatch = new TextView(this); swatch.setBackground(shape(col, 14, 0xFF555555));
        TextView hx = tv(name + "  " + hex(col), 13, WHT, true);
        top.addView(swatch, lp(dp(28), dp(28), 0, 0, 10)); top.addView(hx);
        box.addView(top);
        SeekBar[] b = new SeekBar[3];
        int[] tint = {0xFFFF5252, 0xFF4CAF50, 0xFF448AFF}, ch = {Color.red(col), Color.green(col), Color.blue(col)};
        String[] nm = {"R", "G", "B"};
        for (int k = 0; k < 3; k++) {
            LinearLayout line = row();
            TextView l = tv(nm[k], 12, tint[k], true); l.setWidth(dp(18));
            SeekBar s = new SeekBar(this); s.setMax(255); s.setProgress(ch[k]);
            s.getProgressDrawable().setTint(tint[k]); s.getThumb().setTint(tint[k]);
            b[k] = s;
            s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(SeekBar x, int v, boolean u) {
                    if (!u) return;
                    int c = Color.rgb(b[0].getProgress(), b[1].getProgress(), b[2].getProgress());
                    p.edit().putInt(key, c | 0xFF000000).apply();
                    swatch.setBackground(shape(c, 14, 0xFF555555)); hx.setText(name + "  " + hex(c)); refresh();
                }
                public void onStartTrackingTouch(SeekBar x) {}
                public void onStopTrackingTouch(SeekBar x) {}
            });
            line.addView(l); line.addView(s, lp(0, -2, 1, 0, 0)); box.addView(line);
        }
        box.setLayoutParams(lp(-1, -2, 0, 8, 0));
        return box;
    }

    String clean(String s) { return s.replaceAll("[;|]", " ").trim(); }

    ArrayList<String> collect(boolean skipEmpty) {
        ArrayList<String> q = new ArrayList<>();
        for (EditText[] e : rows) {
            String n = clean(e[0].getText().toString());
            if (skipEmpty && n.isEmpty()) continue;
            q.add(n + "|" + clean(e[1].getText().toString()) + "|" + clean(e[2].getText().toString()));
        }
        return q;
    }

    void store(ArrayList<String> q) { p.edit().putString("d" + sel, String.join(";", q)).apply(); }
    void saveDay() { store(collect(true)); refresh(); }

    void saveT(ArrayList<EditText[]> ts) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            String s = ts.get(i)[0].getText().toString().replaceAll("[^0-9:]", "");
            String e = ts.get(i)[1].getText().toString().replaceAll("[^0-9:]", "");
            String[] df = Schedule.DEF_T[i].split("-");
            if (s.isEmpty()) s = df[0];
            if (e.isEmpty()) e = df[1];
            sb.append(i > 0 ? "," : "").append(s).append("-").append(e);
        }
        p.edit().putString("tt", sb.toString()).apply(); refresh();
    }

    void drawList() {
        Schedule.load(this); list.removeAllViews(); rows.clear();
        String[] L = Schedule.D[sel] == null ? new String[0] : Schedule.D[sel];
        for (int i = 0; i < L.length; i++) {
            final int idx = i;
            String[] x = L[i].split("\\|", -1);
            LinearLayout r = row();
            TextView n = tv((i + 1) + "", 12, GRY, true); n.setWidth(dp(22));
            EditText a = et(x[0], "Предмет"), c = et(x.length > 1 ? x[1] : "", "каб"), e = et(x.length > 2 ? x[2] : "", "😀");
            rows.add(new EditText[]{a, c, e});
            for (EditText f : new EditText[]{a, c, e}) watch(f, this::saveDay);
            TextView del = tv("✕", 16, RED, true); del.setPadding(dp(12), 0, dp(4), 0);
            del.setOnClickListener(v -> { ArrayList<String> q = collect(false); q.remove(idx); store(q); drawList(); refresh(); });
            r.addView(n); r.addView(a, lp(0, -2, 1, 0, 6)); r.addView(c, lp(dp(60), -2, 0, 0, 6)); r.addView(e, lp(dp(52), -2, 0, 0, 0)); r.addView(del);
            list.addView(r, lp(-1, -2, 0, 6, 0));
        }
        if (L.length < 8) {
            list.addView(chip("+ ДОДАТИ УРОК", false, () -> {
                ArrayList<String> q = collect(false); q.add("Новий урок||"); store(q); drawList(); refresh();
            }), lp(-1, dp(40), 0, 10, 0));
        }
    }
}
