package com.shahin.keyboard;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputConnection;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class KeyboardService extends InputMethodService {
    private LinearLayout root;
    private boolean arabic = true, shift = false, symbols = false, decor = false;
    private boolean translateMode = false;
    private int mode = 0, fromIdx = 0, toIdx = 1;
    private final StringBuilder buffer = new StringBuilder();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final String[] langNames = {"العربية","English","Français","Türkçe","Español","Deutsch","Русский","中文","한국어","हिन्दी","اردو","فارسی","Italiano","Português"};
    private final String[] langCodes = {"ar","en","fr","tr","es","de","ru","zh","ko","hi","ur","fa","it","pt"};

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }

    @Override public View onCreateInputView() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#E8EAF6"));
        root.setPadding(dp(4), dp(4), dp(4), dp(4));
        build();
        return root;
    }

    private TextView key(String text, String bg, float weight) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(16);
        t.setTextColor(Color.parseColor("#1A237E"));
        t.setGravity(Gravity.CENTER);
        t.setBackgroundColor(Color.parseColor(bg));
        t.setClickable(true);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(50), weight);
        p.setMargins(dp(2), dp(2), dp(2), dp(2));
        t.setLayoutParams(p);
        return t;
    }

    private void build() {
        root.removeAllViews();

        LinearLayout bar = new LinearLayout(this);
        TextView tr = key(translateMode ? "ترجم الآن" : "🌐 ترجمة", "#C5CAE9", 1.4f);
        tr.setOnClickListener(v -> { if (!translateMode) { translateMode = true; build(); } else translate(); });
        TextView dc = key(decor ? "زخرفة ✓" : "✨ زخرفة", "#F8BBD0", 1.2f);
        dc.setOnClickListener(v -> { decor = !decor; build(); });
        TextView em = key("😀", "#FFF9C4", 0.7f);
        em.setOnClickListener
