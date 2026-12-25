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
    boolean arabic = true, emojiMode = false;
    LinearLayout root;
    String[] bgs = {"#FCE4EC","#E3F2FD","#EDE7F6","#212121","#E8F5E9","#FFF8E1","#FFEBEE","#E0F7FA"};
    String[] keys = {"#FFFFFF","#FFFFFF","#FFFFFF","#424242","#FFFFFF","#FFFFFF","#FFFFFF","#FFFFFF"};
    String[] texts = {"#AD1457","#1565C0","#4527A0","#FFFFFF","#2E7D32","#F57F17","#C62828","#00838F"};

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
        top.addView(special("🌐 " + (arabic ? "EN" : "عربي"), v -> { arabic = !arabic; emojiMode = false; build(); }));
        top.addView(special("😀 إيموجي", v -> { emojiMode = !emojiMode; build(); }));
        top.addView(special("🎨 خلفية", v -> {
            SharedPreferences sp = getSharedPreferences("kb", MODE_PRIVATE);
            sp.edit().putInt("theme", (theme() + 1) % bgs.length).apply();
            build();
        }));
   
        
        root.addView(top);
                if (emojiMode) {
            root.addView(emojiPanel());
        } else if (arabic) {
            addRow("١٢٣٤٥٦٧٨٩٠");
            addRow("ضصثقفغعهخحجد");
            addRow("شسيبلاتنمكط");
            addRow("ئءؤرلاىةوزظ");
        } else {
            addRow("1234567890");
            addRow("qwertyuiop");
            addRow("asdfghjkl");
            addRow("zxcvbnm");
        }
        LinearLayout bottom = new LinearLayout(this);
        bottom.addView(special("⌫", v -> delete()));
        Button space = special("مسافة", v -> commit(" "));
        space.setLayoutParams(new LinearLayout.LayoutParams(0, dp(52), 3));
        bottom.addView(space);
        bottom.addView(special(".", v -> commit(".")));
        bottom.addView(special("↵", v -> enter()));
        root.addView(bottom);
    }

    void addRow(String s) {
        LinearLayout row = new LinearLayout(this);
        for (int i = 0; i < s.length(); i++) {
            String ch = String.valueOf(s.charAt(i));
            Button b = key(ch);
            b.setOnClickListener(v -> commit(ch));
            row.addView(b);
        }
        root.addView(row);
    }

    Button key(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(18);
        b.setTextColor(Color.parseColor(texts[theme()]));
        b.setBackgroundColor(Color.parseColor(keys[theme()]));
        b.setPadding(0, 0, 0, 0);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(52), 1);
        p.setMargins(dp(2), dp(2), dp(2), dp(2));
        b.setLayoutParams(p);
        return b;
    }

    Button special(String label, View.OnClickListener click) {
        Button b = key(label);
        b.setTextSize(15);
        b.setOnClickListener(click);
        return b;
    }
        View emojiPanel() {
        String all = "😀 😁 😂 🤣 😊 😍 😘 😎 🤩 🥳 😇 🙂 🙃 😉 😌 😴 🤤 😷 🤒 🤕 🥵 🥶 😱 😭 😢 😡 🤬 🥺 😳 🤯 🥴 🤠 😈 👻 💀 🤖 👽 🎃 😺 😸 😻 🙈 🙉 🙊 "
            + "❤️ 🧡 💛 💚 💙 💜 🖤 🤍 🤎 💔 ❣️ 💕 💞 💓 💗 💖 💘 💝 💟 ♥️ 💌 💋 🌹 🌸 🌺 🌻 🌼 🌷 🍀 🌿 🌱 🌲 🌴 🌵 🍎 🍐 🍊 🍋 🍉 🍇 🍓 🫐 🍒 🍑 🥭 🍍 🥥 🥝 🍅 🥑 🍆 🥕 🌽 🍔 🍟 🍕 🌭 🍿 🧀 🍰 🎂 🍩 🍪 🍫 🍬 🍭 ☕ 🍵 🥤 🧋 "
            + "🐶 🐱 🐭 🐹 🐰 🦊 🐻 🐼 🐨 🐯 🦁 🐮 🐷 🐸 🐵 🐔 🐧 🐦 🦆 🦅 🦉 🦇 🐺 🐗 🐴 🦄 🐝 🐛 🦋 🐌 🐞 🐜 🕷️ 🦂 🐢 🐍 🦎 🐙 🦑 🦐 🦀 🐡 🐠 🐟 🐬 🐳 🐋 🦈 🐊 🐅 🐆 🦓 🦍 🐘 🦛 🦏 🐪 🐫 🦒 🦘 🐃 🐂 🐄 🐎 🐖 🐏 🐑 🦙 🐐 🦌 🐕 🐩 🐈 🐓 🦃 🦚 🦜 🦢 🦩 🕊️ 🐇 🦝 🦨 🦡 🦦 🦥 🐁 🐀 🐿️ 🦔 "
            + "⚽ 🏀 🏈 ⚾ 🎾 🏐 🎱 🏓 🏸 🥅 🏒 🏏 ⛳ 🏹 🎣 🥊 🥋 🛹 🛼 ⛸️ 🎿 🏂 🏋️ 🤸 🤾 🏇 🧘 🏄 🏊 🚣 🚴 🏆 🥇 🥈 🥉 🏅 🎖️ 🏵️ 🎗️ 🎫 🎟️ 🎭 🎨 🎬 🎤 🎧 🎼 🎹 🥁 🎷 🎺 🎸 🎻 🎲 ♟️ 🎯 🎳 🎮 🎰 🧩 "
            + "🚗 🚕 🚙 🚌 🚎 🏎️ 🚓 🚑 🚒 🚐 🛻 🚚 🚛 🚜 🏍️ 🛵 🚲 🛴 🚏 🛣️ ⛽ 🚨 🚥 🚦 🛑 🚧 ⚓ ⛵ 🚤 🛳️ ⛴️ 🚢 ✈️ 🛩️ 🛫 🛬 🪂 💺 🚁 🚟 🚠 🚡 🛰️ 🚀 🛸 🛎️ 🧳 ⌛ ⏳ ⌚ ⏰ ⏱️ ⏲️ 🕰️ "
            + "🔥 ✨ ⭐ 🌟 💫 ⚡ ☀️ 🌤️ ⛅ 🌥️ ☁️ 🌦️ 🌧️ ⛈️ 🌩️ 🌨️ ❄️ ☃️ ⛄ 🌬️ 💨 🌪️ 🌫️ 🌊 💧 💦 ☔ ☂️ 🌈 🌍 🌎 🌏 🌕 🌖 🌗 🌘 🌑 🌒 🌓 🌔 🌙 🌚 🌝 🌞 🪐 💥 ☄️ "
            + "👍 👎 👊 ✊ 🤛 🤜 🤞 ✌️ 🤟 🤘 👌 🤌 🤏 👈 👉 👆 👇 ☝️ ✋ 🤚 🖐️ 🖖 👋 🤙 💪 ✍️ 🙏 🦶 🦵 🦿 🦾 🧠 🦷 🦴 👀 👁️ 👅 👄 💋 🩸 "
            + "🎉 🎊 🎈 🎁 🎀 🧁 🎄 🎆 🎇 🧨 🎋 🎍 🎎 🎏 🎐 🧧 🏮 🪔 📿 💎 🔮 🧿 👑 🎩 🧢 👒 🎓 ⛑️ 💄 💍 👗 👘 🥻 👙 👚 👛 👜 👝 🛍️ 🎒 👞 👟 🥾 👠 👡 👢 🧣 🧤 🧥 👖 👕 👔";
        ScrollView sv = new ScrollView(this);
        sv.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(260)));
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(8);
        for (String e : all.split(" ")) {
            Button b = key(e);
            b.setTextSize(24);
            b.setLayoutParams(new GridLayout.LayoutParams());
            b.setOnClickListener(v -> commit(e));
            grid.addView(b);
        }
        sv.addView(grid);
        return sv;
    }

    void commit(String s) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(s, 1);
    }

    void delete() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.deleteSurroundingText(1, 0);
    }

    void enter() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
    }
}
