package com.example.focuslock;

import android.content.*;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.*;

public class AppSelectActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        String[] names = {"Instagram", "Facebook", "TikTok", "TikTok (Asia)", "Snapchat", "YouTube", "WhatsApp"};
        String[] pkgs = {"com.instagram.android", "com.facebook.katana", "com.zhiliaoapp.musically",
                "com.ss.android.ugc.trill", "com.snapchat.android", "com.google.android.youtube", "com.whatsapp"};
        SharedPreferences prefs = getSharedPreferences("focus", MODE_PRIVATE);
        Set<String> blocked = new HashSet<>(prefs.getStringSet("blocked", new HashSet<>()));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFitsSystemWindows(true);

        Button permission = new Button(this);
        permission.setText("Enable blocking permission");
        permission.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        root.addView(permission);

        for (int i = 0; i < names.length; i++) {
            String pkg = pkgs[i];
            CheckBox box = new CheckBox(this);
            box.setText(names[i]);
            box.setTextSize(20);
            box.setChecked(blocked.contains(pkg));
            box.setOnCheckedChangeListener((v, checked) -> {
                if (checked) blocked.add(pkg);
                else blocked.remove(pkg);
                prefs.edit().putStringSet("blocked", new HashSet<>(blocked)).apply();
            });
            root.addView(box);
        }
        setContentView(root);
    }
}