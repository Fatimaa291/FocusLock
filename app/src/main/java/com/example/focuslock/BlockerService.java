package com.example.focuslock;

import android.accessibilityservice.AccessibilityService;
import android.content.*;
import android.view.accessibility.AccessibilityEvent;
import java.util.HashSet;

public class BlockerService extends AccessibilityService {
    long lastBlock = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getPackageName() == null) return;
        String pkg = event.getPackageName().toString();
        SharedPreferences prefs = getSharedPreferences("focus", MODE_PRIVATE);
        boolean active = prefs.getLong("endTime", 0) > System.currentTimeMillis();
        boolean isBlocked = prefs.getStringSet("blocked", new HashSet<>()).contains(pkg);
        long now = System.currentTimeMillis();
        if (active && isBlocked && now - lastBlock > 1500) {
            lastBlock = now;
            startActivity(new Intent(this, BlockActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        }
    }

    @Override
    public void onInterrupt() { }
}