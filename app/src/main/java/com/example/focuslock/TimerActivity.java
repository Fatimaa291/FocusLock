package com.example.focuslock;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;
import java.util.TimeZone;

public class TimerActivity extends AppCompatActivity {
    SharedPreferences prefs;
    TextView tvTime, tvTree;
    EditText etMinutes;
    Button btnGo;
    CountDownTimer timer;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_timer);
        prefs = getSharedPreferences("focus", MODE_PRIVATE);
        tvTime = findViewById(R.id.tvTime);
        tvTree = findViewById(R.id.tvTree);
        etMinutes = findViewById(R.id.etMinutes);
        btnGo = findViewById(R.id.btnGo);
        btnGo.setOnClickListener(v -> {
            if (prefs.getLong("endTime", 0) > 0) confirmGiveUp();
            else start();
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (prefs.getLong("endTime", 0) > 0) run();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (timer != null) timer.cancel();
    }

    void start() {
        String text = etMinutes.getText().toString();
        int min = text.isEmpty() ? 0 : Integer.parseInt(text);
        if (min < 1 || min > 180) {
            Toast.makeText(this, "Enter 1 to 180 minutes", Toast.LENGTH_SHORT).show();
            return;
        }
        prefs.edit().putInt("minutes", min)
                .putLong("endTime", System.currentTimeMillis() + min * 60000L).apply();
        run();
    }

    void run() {
        long left = prefs.getLong("endTime", 0) - System.currentTimeMillis();
        if (left <= 0) {
            complete();
            return;
        }
        final long total = prefs.getInt("minutes", 1) * 60000L;
        btnGo.setText("Give Up");
        etMinutes.setEnabled(false);
        timer = new CountDownTimer(left, 1000) {
            public void onTick(long ms) {
                long s = ms / 1000;
                tvTime.setText(String.format(Locale.US, "%02d:%02d", s / 60, s % 60));
                double done = 1.0 - (double) ms / total;
                tvTree.setText(done < 0.33 ? "🌱" : done < 0.66 ? "🌿" : "🌳");
            }
            public void onFinish() {
                complete();
            }
        }.start();
    }

    void stop() {
        if (timer != null) timer.cancel();
        prefs.edit().remove("endTime").apply();
        tvTime.setText("00:00");
        tvTree.setText("🌱");
        btnGo.setText("Start");
        etMinutes.setEnabled(true);
    }

    void confirmGiveUp() {
        new AlertDialog.Builder(this)
                .setTitle("Give up this session?")
                .setMessage("Your tree will wither and your streak will reset to 0.")
                .setNegativeButton("Keep going", null)
                .setPositiveButton("Give Up", (d, w) -> {
                    prefs.edit().putInt("streak", 0).putLong("lastDay", -1).apply();
                    stop();
                    tvTree.setText("🥀");
                    Toast.makeText(this, "Streak lost", Toast.LENGTH_LONG).show();
                }).show();
    }

    void complete() {
        long end = prefs.getLong("endTime", 0);
        long day = (end + TimeZone.getDefault().getOffset(end)) / 86400000L;
        long last = prefs.getLong("lastDay", -1);
        int streak = prefs.getInt("streak", 0);
        if (day != last) streak = (day == last + 1) ? streak + 1 : 1;
        prefs.edit()
                .putInt("score", prefs.getInt("score", 0) + prefs.getInt("minutes", 0))
                .putInt("streak", streak)
                .putLong("lastDay", day).apply();
        stop();
        tvTree.setText("🌳");
        Toast.makeText(this, "Session complete! Streak: " + streak + " days",
                Toast.LENGTH_LONG).show();
    }
}