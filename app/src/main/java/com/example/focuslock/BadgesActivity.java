package com.example.focuslock;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.TimeZone;

public class BadgesActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        SharedPreferences prefs = getSharedPreferences("focus", MODE_PRIVATE);
        int score = prefs.getInt("score", 0);
        long now = System.currentTimeMillis();
        long today = (now + TimeZone.getDefault().getOffset(now)) / 86400000L;
        int streak = today - prefs.getLong("lastDay", -1) > 1 ? 0 : prefs.getInt("streak", 0);
        int level = score / 50 + 1;
        int toNext = 50 - score % 50;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF0F172A);
        root.setFitsSystemWindows(true);
        root.setPadding(48, 48, 48, 48);

        TextView title = text("Level " + level, 32, 0xFF2DD4BF);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView next = text(toNext + " points to Level " + (level + 1), 16, 0xFF94A3B8);
        next.setGravity(Gravity.CENTER);
        root.addView(next);

        ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(50);
        bar.setProgress(score % 50);
        root.addView(bar);

        root.addView(text("\nBadges", 22, 0xFFFFFFFF));
        root.addView(badge("First Session", score >= 1));
        root.addView(badge("100 Points", score >= 100));
        root.addView(badge("500 Points", score >= 500));
        root.addView(badge("3 Day Streak", streak >= 3));
        root.addView(badge("7 Day Streak", streak >= 7));

        setContentView(root);
    }

    TextView text(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    TextView badge(String name, boolean earned) {
        TextView t = text((earned ? "🏅 " : "🔒 ") + name, 20,
                earned ? 0xFFFFFFFF : 0xFF64748B);
        t.setPadding(0, 24, 0, 0);
        return t;
    }
}