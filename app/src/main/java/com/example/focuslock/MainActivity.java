package com.example.focuslock;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;
import java.util.TimeZone;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(b);
        setContentView(R.layout.activity_main);
        findViewById(R.id.btnStart).setOnClickListener(v ->
                startActivity(new Intent(this, TimerActivity.class)));
        findViewById(R.id.btnBadges).setOnClickListener(v ->
                startActivity(new Intent(this, BadgesActivity.class)));
        findViewById(R.id.btnProof).setOnClickListener(v ->
                startActivity(new Intent(this, StudyProofActivity.class)));
        findViewById(R.id.btnApps).setOnClickListener(v ->
                startActivity(new Intent(this, AppSelectActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences prefs = getSharedPreferences("focus", MODE_PRIVATE);
        long now = System.currentTimeMillis();
        long today = (now + TimeZone.getDefault().getOffset(now)) / 86400000L;
        int streak = today - prefs.getLong("lastDay", -1) > 1 ? 0 : prefs.getInt("streak", 0);
        ((TextView) findViewById(R.id.tvStreak)).setText("" + streak);
        ((TextView) findViewById(R.id.tvScore)).setText("" + prefs.getInt("score", 0));
    }
}