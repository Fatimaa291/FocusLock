package com.example.focuslock;

import android.accessibilityservice.AccessibilityService;
import android.content.*;
import android.view.accessibility.AccessibilityEvent;
import java.util.HashSet;

public class BlockerService extends AccessibilityService {
    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getPackageName() == null) return;
        SharedPreferences prefs = getSharedPreferences("focus", MODE_PRIVATE);
        boolean active = prefs.getLong("endTime", 0) > System.currentTimeMillis();
        if (active && prefs.getStringSet("blocked", new HashSet<>())
                .contains(event.getPackageName().toString())) {
            startActivity(new Intent(this, BlockActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        }
    }

    @Override
    public void onInterrupt() { }
}