package com.shahin.keyboard;

import android.inputmethodservice.InputMethodService;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

public class KeyboardService extends InputMethodService {

    private LinearLayout root;
    private boolean arabic = true;
    private boolean numbers = false;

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

    @Override
    public View onCreateInputView() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFF3EAD8);
        root.setPadding(6, 6, 6, 6);
        build();
        return root;
    }

    private void build() {
        root.removeAllViews();

        // الشريط العلوي نفس الصورة بالظبط
        LinearLayout top = row();
        top.addView(btn("⚙️", 1, v -> toast("الإعدادات")));
        top.addView(btn("GIF", 1, v -> toast("GIF")));
        top.addView(btn("😊", 1, v -> toast("الإيموجي")));
        top.addView(btn("📋", 1, v -> toast("الحافظة")));
        top.addView(btn("a→ع", 1, v -> toast("الترجمة")));
        top.addView(btn("🌐", 1, v -> { arabic = !arabic; numbers = false; build(); }));
        top.addView(btn("En", 1, v -> { arabic = false; numbers = false; build(); }));
        Button arBtn = btn("ع", 1, v -> { arabic = true; numbers = false; build(); });
        if (arabic && !numbers) arBtn.setBackgroundColor(0xFFBFE3DD);
        top.addView(arBtn);
        root.addView(top);

        String[][] keys = numbers ? NUM : (arabic ? AR : EN);

        for (int i = 0; i < keys.length; i++) {
            LinearLayout r = row();
            if (i == 2) r.addView(btn("⇧", 1.5f, v -> toast("Shift")));
            for (String k : keys[i]) {
                r.addView(btn(k, 1, v -> commit(k)));
            }
            if (i == 2) r.addView(btn("⌫", 1.5f, v -> delete()));
            root.addView(r);
        }

        // الشريط السفلي نفس الصورة
        LinearLayout bottom = row();
        bottom.addView(btn("@؟!", 1.6f, v -> { numbers = true; build(); }));
        bottom.addView(btn("123", 1.6f, v -> { numbers = !numbers; build(); }));
        bottom.addView(btn("،", 1, v -> commit("،")));
        bottom.addView(btn("🎤", 4, v -> commit(" ")));
        bottom.addView(btn(".", 1, v -> commit(".")));
        bottom.addView(btn("⏎", 1.6f, v -> enter()));
        root.addView(bottom);
    }

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER);
        return r;
    }

    private Button btn(String text, float weight, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(17);
        b.setAllCaps(false);
        b.setPadding(0, 12, 0, 12);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, weight);
        p.setMargins(3, 3, 3, 3);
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
