package com.shahin.keyboard;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class KeyboardService extends InputMethodService {

    private LinearLayout root;
    private boolean arabic = true;
    private boolean numbers = false;
    private boolean shift = false;
    private int mode = 0; // 0 حروف 1 إيموجي 2 GIF 3 حافظة 4 إعدادات
    private int bgColor = 0xFFF3EAD8;
    private int keyColor = Color.WHITE;
    private int textColor = Color.BLACK;
    private int fontSize = 21;

    private final String[][] AR = {
        {"ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج","د"},
        {"ش","س","ي","ب","ل","ا","ت","ن","م","ك","ط"},
        {"ئ","ء","ؤ","ر","لا","ى","ة","و","ز","ظ"}
    };
    private final String[][] EN = {
        {"q","w","e","r","t","y","u","i","o","p"},
        {"a","s","d","f","g","h","j","k","l"},
        {"z","x","c","v","b","n","m"}
    };
    private final String[][] NUM = {
        {"1","2","3","4","5","6","7","8","9","0"},
        {"-","/",":",";","(",")","$","&","@","\""},
        {".",",","?","!","'","#","%","*","+"}
    };
    private final String[][] EMOJI = {
        {"😀","😁","😂","🤣","😊","😍","😘","😎"},
        {"😢","😭","😡","🥺","😴","🤔","🙄","😱"},
        {"👍","👎","👏","🙏","💪","✌️","🤝","👋"},
        {"❤️","💔","🔥","⭐","🎉","💯","✅","❌"},
        {"🌹","🌸","☀️","🌙","⚽","🚗","🍔","☕"}
    };
    private final String[][] GIF = {
        {"( ͡° ͜ʖ ͡°)","¯\\_(ツ)_/¯"},
        {"(╯°□°)╯︵ ┻━┻","┬─┬ ノ( ゜-゜ノ)"},
        {"(づ｡◕‿‿◕｡)づ","(◕‿◕)"},
        {"ʕ•ᴥ•ʔ","(=^･ω･^=)"},
        {"(¬‿¬)","(ಥ﹏ಥ)"}
    };

    @Override
    public View onCreateInputView() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(4), dp(4), dp(4), dp(4));
        build();
        return root;
    }

    private void build() {
        root.removeAllViews();
        root.setBackgroundColor(bgColor);

        LinearLayout top = row();
        top.addView(topBtn("⚙️", v -> { mode = mode == 4 ? 0 : 4; build(); }));
        top.addView(topBtn("GIF", v -> { mode = mode == 2 ? 0 : 2; build(); }));
        top.addView(topBtn("😊", v -> { mode = mode == 1 ? 0 : 1; build(); }));
        top.addView(topBtn("📋", v -> { mode = mode == 3 ? 0 : 3; build(); }));
        top.addView(topBtn("a→ع", v -> translate()));
        top.addView(topBtn("🌐", v -> { arabic = !arabic; numbers = false; mode = 0; build(); }));
        top.addView(topBtn("En", v -> { arabic = false; numbers = false; mode = 0; build(); }));
        Button arBtn = topBtn("ع", v -> { arabic = true; numbers = false; mode = 0; build(); });
        if (arabic && !numbers && mode == 0) arBtn.setBackground(bg(0xFFBFE3DD));
        top.addView(arBtn);
        root.addView(top);

        if (mode == 1) { buildEmoji(); return; }
        if (mode == 2) { buildGif(); return; }
        if (mode == 3) { buildClip(); return; }
        if (mode == 4) { buildSettings(); return; }
        buildKeys();
    }

    private void buildKeys() {
        String[][] keys = numbers ? NUM : (arabic ? AR : EN);
        for (int i = 0; i < keys.length; i++) {
            LinearLayout r = row();
            if (i == 1) r.addView(spacer(0.5f));
            if (i == 2) {
                Button s = btn("⇧", 1.5f, v -> { shift = !shift; build(); });
                if (shift) s.setBackground(bg(0xFFBFE3DD));
                r.addView(s);
            }
            for (String k : keys[i]) {
                String label = (!arabic && !numbers && shift) ? k.toUpperCase() : k;
                r.addView(btn(label, 1, v -> {
                    commit(label);
                    if (shift) { shift = false; build(); }
                }));
            }
            if (i == 1) r.addView(spacer(0.5f));
            if (i == 2) r.addView(btn("⌫", 1.5f, v -> delete()));
            root.addView(r);
        }
        LinearLayout bottom = row();
        bottom.addView(btn("@؟!", 1.6f, v -> { numbers = true; build(); }));
        bottom.addView(btn("123", 1.6f, v -> { numbers = !numbers; build(); }));
        bottom.addView(btn("،", 1, v -> commit("،")));
        bottom.addView(btn("🎤 مسافة", 4, v -> commit(" ")));
        bottom.addView(btn(".", 1, v -> commit(".")));
        bottom.addView(btn("⏎", 1.6f, v -> enter()));
        root.addView(bottom);
    }

    private void buildEmoji() {
        for (String[] r : EMOJI) {
            LinearLayout row = row();
            for (String e : r) {
                Button b = btn(e, 1, v -> commit(e));
                b.setTextSize(26);
                row.addView(b);
            }
            root.addView(row);
        }
        root.addView(backRow());
    }

    private void buildGif() {
        for (String[] r : GIF) {
            LinearLayout row = row();
            for (String g : r) {
                Button b = btn(g, 1, v -> commit(g));
                b.setTextSize(16);
                row.addView(b);
            }
            root.addView(row);
        }
        root.addView(backRow());
    }

    private void buildClip() {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        String copied = "";
        if (cm != null && cm.hasPrimaryClip()) {
            ClipData clip = cm.getPrimaryClip();
            if (clip != null && clip.getItemCount() > 0) {
                CharSequence t = clip.getItemAt(0).coerceToText(this);
                if (t != null) copied = t.toString();
            }
        }
        LinearLayout r1 = row();
        if (copied.isEmpty()) {
            Button b = btn("الحافظة فاضية، انسخ أي نص أول", 1, v -> {});
            b.setTextSize(16);
            r1.addView(b);
        } else {
            String text = copied;
            String label = text.length() > 40 ? text.substring(0, 40) + "..." : text;
            Button b = btn("📋 " + label, 1, v -> { commit(text); mode = 0; build(); });
            b.setTextSize(16);
            r1.addView(b);
        }
        root.addView(r1);

        LinearLayout r2 = row();
        r2.addView(btn("مسح الحافظة", 1, v -> {
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("", ""));
            build();
        }));
        root.addView(r2);
        root.addView(backRow());
    }

    private void buildSettings() {
        LinearLayout r1 = row();
        r1.addView(colorBtn("بيج", 0xFFF3EAD8, Color.WHITE, Color.BLACK));
        r1.addView(colorBtn("أبيض", 0xFFEEEEEE, Color.WHITE, Color.BLACK));
        r1.addView(colorBtn("أسود", 0xFF1C1C1E, 0xFF3A3A3C, Color.WHITE));
        r1.addView(colorBtn("وردي", 0xFFFCE4EC, Color.WHITE, Color.BLACK));
        r1.addView(colorBtn("أزرق", 0xFFE3F2FD, Color.WHITE, Color.BLACK));
        root.addView(r1);

        LinearLayout r2 = row();
        r2.addView(btn("الحرف -", 1, v -> { if (fontSize > 16) fontSize--; build(); }));
        Button cur = btn("الحجم " + fontSize, 1, v -> {});
        cur.setTextSize(16);
        r2.addView(cur);
        r2.addView(btn("الحرف +", 1, v -> { if (fontSize < 28) fontSize++; build(); }));
        root.addView(r2);
        root.addView(backRow());
    }

    private Button colorBtn(String name, int bg, int key, int text) {
        Button b = btn(name, 1, v -> {
            bgColor = bg; keyColor = key; textColor = text; build();
        });
        b.setTextSize(16);
        return b;
    }

    private LinearLayout backRow() {
        LinearLayout bottom = row();
        bottom.addView(btn("عربي", 2, v -> { mode = 0; arabic = true; build(); }));
        bottom.addView(btn("En", 2, v -> { mode = 0; arabic = false; build(); }));
        bottom.addView(btn("مسافة", 4, v -> commit(" ")));
        bottom.addView(btn("⌫", 2, v -> delete()));
        return bottom;
    }

    private void translate() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        CharSequence before = ic.getTextBeforeCursor(500, 0);
        if (before == null || before.toString().trim().isEmpty()) {
            toast("اكتب نص أول بعدين اضغط الترجمة");
            return;
        }
        String text = before.toString();
        String trimmed = text.trim();
        boolean isArabic = trimmed.matches(".*[\\u0600-\\u06FF].*");
        String pair = isArabic ? "ar|en" : "en|ar";
        toast("جاري الترجمة...");
        new Thread(() -> {
            try {
                String url = "https://api.mymemory.translated.net/get?q="
                    + URLEncoder.encode(trimmed, "UTF-8") + "&langpair=" + pair;
                HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), "UTF-8"));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                reader.close();
                String result = new JSONObject(sb.toString())
                    .getJSONObject("responseData").getString("translatedText");
                new Handler(Looper.getMainLooper()).post(() -> {
                    ic.deleteSurroundingText(text.length(), 0);
                    ic.commitText(result, 1);
                });
            } catch (Exception e) {
                new Handler(Looper.getMainLooper()).post(() ->
                    toast("فشلت الترجمة، تأكد من النت"));
            }
        }).start();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable bg(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(10));
        return d;
    }

    private View spacer(float weight) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(0, dp(56), weight));
        return v;
    }

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER);
        return r;
    }

    private Button topBtn(String text, View.OnClickListener click) {
        Button b = btn(text, 1, click);
        b.setTextSize(15);
        b.setBackground(bg(0x00000000));
        LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) b.getLayoutParams();
        p.height = dp(42);
        b.setLayoutParams(p);
        return b;
    }

    private Button btn(String text, float weight, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(fontSize);
        b.setTextColor(textColor);
        b.setAllCaps(false);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setPadding(0, 0, 0, 0);
        b.setBackground(bg(keyColor));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(56), weight);
        p.setMargins(dp(2), dp(3), dp(2), dp(3));
        b.setLayoutParams(p);
        b.setOnClickListener(click);
        return b;
    }

    private void commit(String text) {
        if (getCurrentInputConnection() != null)
            getCurrentInputConnection().commitText(text, 1);
    }

    private void delete() {
        if (getCurrentInputConnection() != null)
            getCurrentInputConnection().deleteSurroundingText(1, 0);
    }

    private void enter() {
        if (getCurrentInputConnection() != null)
            getCurrentInputConnection().sendKeyEvent(
                new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}
