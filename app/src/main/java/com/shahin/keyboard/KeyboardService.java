package com.shahin.keyboard;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.inputmethodservice.InputMethodService;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;

public class KeyboardService extends InputMethodService {
    boolean arabic = true, emojiMode = false, themeMode = false;
    LinearLayout root;
    String[] names = {"اسود ذهبي","شهر رمضان","ستايل iOS","اسود بسيط","🌸 وردي","💙 أزرق ملكي","💜 بنفسجي","🔥 ناري","🩵 سماوي","❤️ أحمر","💚 زمردي","🦚 تركوازي"};
    String[] bgs = {"#000000","#1B1200","#D1D5DB","#000000","#FCE4EC","#0D47A1","#311B92","#212121","#E1F5FE","#B71C1C","#E8F5E9","#004D40"};
    String[] keys = {"#1A1A1A","#3E2723","#FFFFFF","#212121","#FFFFFF","#1565C0","#512DA8","#3E2723","#FFFFFF","#C62828","#FFFFFF","#00695C"};
    String[] texts = {"#FFD700","#FFD700","#000000","#00E5FF","#AD1457","#FFFFFF","#FFFFFF","#FF9100","#0277BD","#FFFFFF","#2E7D32","#FFFFFF"};

    int theme() { return getSharedPreferences("kb", MODE_PRIVATE).getInt("theme", 0); }
    int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }

    @Override public View onCreateInputView() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(4), dp(4), dp(4), dp(4));
        build();
        return root;
    }

    void build() {
        root.removeAllViews();
        root.setBackgroundColor(Color.parseColor(bgs[theme()]));
        LinearLayout top = new LinearLayout(this);
        top.addView(special("🌐 " + (arabic ? "EN" : "عربي"), v -> { arabic = !arabic; emojiMode = false; themeMode = false; build(); }));
        top.addView(special("😀 إيموجي", v -> { emojiMode = !emojiMode; themeMode = false; build(); }));
        top.addView(special("🎨 الأشكال", v -> { themeMode = !themeMode; emojiMode = false; build(); }));
       
        root.addView(top);
                if (themeMode) {
            ScrollView sv = new ScrollView(this);
            GridLayout g = new GridLayout(this);
            g.setColumnCount(2);
            int w = getResources().getDisplayMetrics().widthPixels / 2 - dp(12);
            for (int i = 0; i < names.length; i++) {
                int idx = i;
                Button b = new Button(this);
                b.setText(names[i] + "\nض ص ث ق ف\nش س ي ب ل");
                b.setTextSize(15);
                b.setBackgroundColor(Color.parseColor(bgs[i]));
                b.setTextColor(Color.parseColor(texts[i]));
                GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
                lp.width = w; lp.height = dp(95);
                lp.setMargins(dp(4), dp(4), dp(4), dp(4));
                b.setLayoutParams(lp);
                b.setOnClickListener(v -> {
                    getSharedPreferences("kb", MODE_PRIVATE).edit().putInt("theme", idx).apply();
                    themeMode = false; build();
                });
                g.addView(b);
            }
            sv.addView(g);
            root.addView(sv);
            return;
        }
        if (emojiMode) {
            String[] em = {"😀","😁","😂","🤣","😊","😍","😘","😎","🤩","😜","🤪","😴","🤔","😢","😭","😡","🥰","😇","🙂","🙃","😉","😌","😋","😛","🤤","😷","🤒","🥳","😏","😒","🙄","😬","🤥","😌","😔","😪","🤢","🥴","😵","🤯","🥺","😱","👍","👎","👏","🙏","💪","🔥","❤️","💔","✨","🎉","🌹","🌸","☀️","🌙","⭐","⚡","🍕","🍔","☕","⚽","🚗","✈️","🏠","📱"};
            ScrollView sv = new ScrollView(this);
            GridLayout g = new GridLayout(this);
            g.setColumnCount(8);
            int w = getResources().getDisplayMetrics().widthPixels / 8 - dp(4);
            for (String e : em) {
                Button b = new Button(this);
                b.setText(e); b.setTextSize(20);
                b.setBackgroundColor(Color.parseColor(keys[theme()]));
                GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
                lp.width = w; lp.height = dp(52);
                lp.setMargins(dp(2), dp(2), dp(2), dp(2));
                b.setLayoutParams(lp);
                b.setOnClickListener(v -> send(e));
                g.addView(b);
            }
            sv.addView(g);
            root.addView(sv);
            return;
        }
                String[] rows = arabic
            ? new String[]{"ضصثقفغعهخحجد", "شسيبلاتنمكط", "ئءؤرلاىةوزظ"}
            : new String[]{"qwertyuiop", "asdfghjkl", "zxcvbnm"};
        for (String row : rows) {
            LinearLayout line = new LinearLayout(this);
            for (int i = 0; i < row.length(); i++) {
                String ch = String.valueOf(row.charAt(i));
                line.addView(key(ch));
            }
            root.addView(line);
        }
        LinearLayout bottom = new LinearLayout(this);
        bottom.addView(special("؟", v -> send("؟")));
        bottom.addView(special("مسافة", v -> send(" ")));
        bottom.addView(special("،", v -> send("،")));
        bottom.addView(special("⌫", v -> delete()));
        bottom.addView(special("⏎", v -> enter()));
        root.addView(bottom);
    }
        Button key(String ch) {
        Button b = new Button(this);
        b.setText(ch); b.setTextSize(18);
        b.setBackgroundColor(Color.parseColor(keys[theme()]));
        b.setTextColor(Color.parseColor(texts[theme()]));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(54), 1);
        lp.setMargins(dp(2), dp(2), dp(2), dp(2));
        b.setLayoutParams(lp);
        b.setOnClickListener(v -> send(ch));
        return b;
    }

    Button special(String label, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(label); b.setTextSize(14);
        b.setBackgroundColor(Color.parseColor(keys[theme()]));
        b.setTextColor(Color.parseColor(texts[theme()]));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(48), 1);
        lp.setMargins(dp(2), dp(2), dp(2), dp(2));
        b.setLayoutParams(lp);
        b.setOnClickListener(click);
        return b;
    }

    void send(String s) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(s, 1);
    }

    void delete() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.deleteSurroundingText(1, 0);
    }

    void enter() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
            ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
        }
    }
}
