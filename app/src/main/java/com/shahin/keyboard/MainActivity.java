package com.shahin.keyboard;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    String[] names = {"وردي 🌸","أزرق 💙","بنفسجي 💜","أسود 🖤","أخضر 💚","ذهبي ✨","أحمر ❤️","سماوي 🩵"};
    String[] bgs = {"#FCE4EC","#E3F2FD","#EDE7F6","#212121","#E8F5E9","#FFF8E1","#FFEBEE","#E0F7FA"};
    String[] keys = {"#FFFFFF","#FFFFFF","#FFFFFF","#424242","#FFFFFF","#FFFFFF","#FFFFFF","#FFFFFF"};
    String[] texts = {"#AD1457","#1565C0","#4527A0","#FFFFFF","#2E7D32","#F57F17","#C62828","#00838F"};

    int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        SharedPreferences sp = getSharedPreferences("kb", MODE_PRIVATE);

        ScrollView sv = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(24), dp(20), dp(24));
        root.setBackgroundColor(Color.parseColor("#FFF0F5"));
        sv.addView(root);

        TextView title = new TextView(this);
        title.setText("كيبورد شاهين 🌸");
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);
        title.setTextColor(Color.parseColor("#AD1457"));
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("ترجمة • زخرفة • إيموجيات • خلفيات");
        sub.setTextSize(16);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, dp(6), 0, dp(20));
        root.addView(sub);

        Button enable = new Button(this);
        enable.setText("1️⃣ تفعيل الكيبورد");
        enable.setTextSize(18);
        enable.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        root.addView(enable);

        Button pick = new Button(this);
        pick.setText("2️⃣ اختيار الكيبورد");
        pick.setTextSize(18);
        pick.setOnClickListener(v -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            imm.showInputMethodPicker();
        });
        root.addView(pick);

        TextView th = new TextView(this);
        th.setText("🎨 اختر خلفية الكيبورد");
        th.setTextSize(22);
        th.setPadding(0, dp(24), 0, dp(10));
        root.addView(th);

        for (int i = 0; i < names.length; i++) {
            final int idx = i;
            Button btn = new Button(this);
            btn.setText(names[i] + (sp.getInt("theme", 0) == i ? "  ✓" : ""));
            btn.setTextSize(19);
            btn.setTextColor(Color.parseColor(texts[i]));
            btn.setBackgroundColor(Color.parseColor(bgs[i]));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(58));
            p.setMargins(0, dp(5), 0, dp(5));
            btn.setLayoutParams(p);
            btn.setOnClickListener(v -> {
                sp.edit().putInt("theme", idx).apply();
                Toast.makeText(this, "تم اختيار " + names[idx], Toast.LENGTH_SHORT).show();
                recreate();
            });
            root.addView(btn);
        }
        setContentView(sv);
    }
}
