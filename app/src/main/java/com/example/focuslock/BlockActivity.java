package com.example.focuslock;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class BlockActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(0xFF0F172A);

        TextView text = new TextView(this);
        text.setText("🔒 Stay focused!\nThis app is blocked during your study session.");
        text.setTextColor(0xFFFFFFFF);
        text.setTextSize(24);
        text.setGravity(Gravity.CENTER);
        text.setPadding(48, 0, 48, 48);
        root.addView(text);

        Button home = new Button(this);
        home.setText("Back to studying");
        home.setOnClickListener(v -> {
            startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME));
            finishAndRemoveTask();
        });
        root.addView(home);
        setContentView(root);
    }
}