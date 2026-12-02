package com.lessons.widget;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class SplashActivity extends Activity {
    TextView t(String s, int sp, int col) {
        TextView x = new TextView(this); x.setText(s); x.setTextSize(sp); x.setTextColor(col);
        x.setTypeface(Typeface.MONOSPACE, Typeface.BOLD); x.setLetterSpacing(0.2f); x.setGravity(Gravity.CENTER);
        return x;
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER);
        l.setBackgroundColor(Color.BLACK);
        l.addView(t("●", 44, 0xFFFF2D2D));
        l.addView(t("РОЗКЛАД", 26, Color.WHITE));
        l.addView(t("· · · · · · · ·", 14, 0xFF8A8A8E));
        l.setAlpha(0f);
        setContentView(l);
        l.animate().alpha(1f).setDuration(600).start();
        new Handler().postDelayed(() -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }, 1500);
    }
}
