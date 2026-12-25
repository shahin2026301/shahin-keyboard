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
import android.widget.Button;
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
    private int mode = 0; //0 keys 1 emoji 2 langFrom 3 langTo
    private int fromIdx = 0, toIdx = 1;
    private final StringBuilder buffer = new StringBuilder();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final String[] langNames = {"العربية","English","Français","Türkçe","Español","Deutsch","Русский","中文","한국어","हिन्दी","اردو","فارسی","Italiano","Português"};
    private final String[] langCodes = {"ar","en","fr","tr","es","de","ru","zh","ko","hi","ur","fa","it","pt"};

    @Override public View onCreateInputView() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#E8EAF6"));
        root.setPadding(8,8,8,8);
        build();
        return root;
    }

    private Button btn(String text, String bg) {
        Button b = new Button(this);
        b.setText(text); b.setAllCaps(false); b.setTextSize(15);
        b.setTextColor(Color.parseColor("#1A237E"));
        b.setBackgroundColor(Color.parseColor(bg));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        p.setMargins(3,3,3,3); b.setLayoutParams(p);
        return b;
    }

    private void build() {
        root.removeAllViews();
        LinearLayout bar = new LinearLayout(this);
        Button tr = btn(translateMode ? "ترجم الآن" : "🌐 ترجمة", "#C5CAE9");
        tr.setOnClickListener(v -> { if (!translateMode) { translateMode = true; build(); } else translate(); });
        Button dc = btn(decor ? "زخرفة ✓" : "✨ زخرفة", "#F8BBD0");
        dc.setOnClickListener(v -> { decor = !decor; build(); });
        Button em = btn("😀", "#FFF9C4");
        em.setOnClickListener(v -> { mode = mode == 1 ? 0 : 1; build(); });
        Button cp = btn("📋", "#C8E6C9");
        cp.setOnClickListener(v -> paste());
        Button lg = btn(arabic ? "EN" : "عربي", "#BBDEFB");
        lg.setOnClickListener(v -> { arabic = !arabic; symbols = false; build(); });
        bar.addView(tr); bar.addView(dc); bar.addView(em); bar.addView(cp); bar.addView(lg);
        root.addView(bar);

        if (translateMode) {
            LinearLayout t = new LinearLayout(this);
            Button f = btn(langNames[fromIdx], "#FFFFFF");
            f.setOnClickListener(v -> { mode = 2; build(); });
            Button sw = btn("⇄", "#FFE082");
            sw.setOnClickListener(v -> { int x = fromIdx; fromIdx = toIdx; toIdx = x; build(); });
            Button to = btn(langNames[toIdx], "#FFFFFF");
            to.setOnClickListener(v -> { mode = 3; build(); });
            Button x = btn("✕", "#FFCDD2");
            x.setOnClickListener(v -> { translateMode = false; buffer.setLength(0); mode = 0; build(); });
            t.addView(f); t.addView(sw); t.addView(to); t.addView(x);
            root.addView(t);
            TextView tv = new TextView(this);
            tv.setText(buffer.length() == 0 ? "اكتب النص هنا ثم اضغط ترجم الآن" : buffer.toString());
            tv.setTextSize(17); tv.setPadding(16,10,16,10);
            tv.setBackgroundColor(Color.WHITE);
            root.addView(tv);
        }

        if (mode == 1) buildEmoji();
        else if (mode == 2 || mode == 3) buildLanguages();
        else buildKeys();
    }

    private void buildLanguages() {
        ScrollView sv = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < langNames.length; i++) {
            final int idx = i;
            Button b = btn(langNames[i], "#FFFFFF");
            b.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            b.setOnClickListener(v -> { if (mode == 2) fromIdx = idx; else toIdx = idx; mode = 0; build(); });
            list.addView(b);
        }
        sv.addView(list);
        root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 700));
    }

    private void buildEmoji() {
        String[][] rows = {
            {"😀","😂","😍","😎","😢","😡","👍","👎","🙏","🔥"},
            {"❤️","💔","🎉","🌹","⭐","🌙","☀️","⚽","🚗","🏠"},
            {"😴","🤔","😱","🥰","😘","🤲","💪","👏","✌️","🤝"}
        };
        for (String[] row : rows) {
            LinearLayout l = new LinearLayout(this);
            for (String e : row) {
                Button b = btn(e, "#FFFFFF");
                b.setOnClickListener(v -> commit(e));
                l.addView(b);
            }
            root.addView(l);
        }
    }

    private void buildKeys() {
        String[][] rows;
        if (symbols) rows = new String[][]{
            {"1","2","3","4","5","6","7","8","9","0"},
            {"@","#","$","%","&","-","+","(",")","/"},
            {"*","\"","' ",":",";","!","?",".",","}
        };
        else if (arabic) rows = new String[][]{
            {"ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج","د"},
            {"ش","س","ي","ب","ل","ا","ت","ن","م","ك","ط"},
            {"ئ","ء","ؤ","ر","لا","ى","ة","و","ز","ظ"}
        };
        else rows = new String[][]{
            {"q","w","e","r","t","y","u","i","o","p"},
            {"a","s","d","f","g","h","j","k","l"},
            {"z","x","c","v","b","n","m"}
        };

        for (int r = 0; r < rows.length; r++) {
            LinearLayout l = new LinearLayout(this);
            l.setGravity(Gravity.CENTER);
            if (r == 2 && !symbols) {
                Button s = btn(shift ? "⬆✓" : "⬆", "#D1C4E9");
                s.setOnClickListener(v -> { shift = !shift; build(); });
                l.addView(s);
            }
            for (String k : rows[r]) {
                String label = (!arabic && shift && !symbols) ? k.toUpperCase() : k;
                Button b = btn(label, "#FFFFFF");
                b.setOnClickListener(v -> commit(label));
                l.addView(b);
            }
            if (r == 2) {
                Button d = btn("⌫", "#FFCDD2");
                d.setOnClickListener(v -> delete());
                l.addView(d);
            }
            root.addView(l);
        }

        LinearLayout bottom = new LinearLayout(this);
        Button sym = btn(symbols ? "ABC" : "?123", "#D1C4E9");
        sym.setOnClickListener(v -> { symbols = !symbols; build(); });
        Button comma = btn(arabic ? "،" : ",", "#FFFFFF");
        comma.setOnClickListener(v -> commit(arabic ? "،" : ","));
        Button space = btn(arabic ? "مسافة" : "Space", "#FFFFFF");
        space.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 4f));
        space.setOnClickListener(v -> commit(" "));
        Button dot = btn(".", "#FFFFFF");
        dot.setOnClickListener(v -> commit("."));
        Button enter = btn("⏎", "#A5D6A7");
        enter.setOnClickListener(v -> {
            if (translateMode) translate();
            else { InputConnection ic = getCurrentInputConnection(); if (ic != null) ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER)); }
        });
        bottom.addView(sym); bottom.addView(comma); bottom.addView(space); bottom.addView(dot); bottom.addView(enter);
        root.addView(bottom);
    }

    private String decorate(String s) {
        if (!decor || s.length() != 1) return s;
        char c = s.charAt(0);
        if (c >= '\u0627' && c <= '\u064A') return s + "\u0640\u064B";
        return s;
    }

    private void commit(String s) {
        s = decorate(s);
        if (translateMode) { buffer.append(s); build(); return; }
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(s, 1);
    }

    private void delete() {
        if (translateMode) {
            if (buffer.length() > 0) buffer.deleteCharAt(buffer.length() - 1);
            build(); return;
        }
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.deleteSurroundingText(1, 0);
    }

    private void paste() {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null && cm.hasPrimaryClip()) {
            ClipData.Item item = cm.getPrimaryClip().getItemAt(0);
            if (item.getText() != null) commit(item.getText().toString());
        } else Toast.makeText(this, "الحافظة فاضية", Toast.LENGTH_SHORT).show();
    }

    private void translate() {
        String text = buffer.toString().trim();
        if (text.isEmpty()) { Toast.makeText(this, "اكتب نص أول", Toast.LENGTH_SHORT).show(); return; }
        Toast.makeText(this, "جاري الترجمة...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            try {
                String q = URLEncoder.encode(text, "UTF-8");
                String url = "https://api.mymemory.translated.net/get?q=" + q + "&langpair=" + langCodes[fromIdx] + "|" + langCodes[toIdx];
                HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
                con.setConnectTimeout(10000); con.setReadTimeout(10000);
                BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder(); String line;
                while ((line = br.readLine()) != null) sb.append(line);
                String result = new JSONObject(sb.toString()).getJSONObject("responseData").getString("translatedText");
                handler.post(() -> {
                    InputConnection ic = getCurrentInputConnection();
                    if (ic != null) ic.commitText(result, 1);
                    buffer.setLength(0); translateMode = false; build();
                });
            } catch (Exception e) {
                handler.post(() -> Toast.makeText(this, "فشلت الترجمة، تأكد من النت", Toast.LENGTH_LONG).show());
            }
        }).start();
    }
}
