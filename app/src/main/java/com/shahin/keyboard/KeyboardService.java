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
    private int mode = 0;
    private int bgColor = 0xFFF3EAD8;
    private int keyColor = Color.WHITE;
    private int textColor = Color.BLACK;
    private int fontSize = 27;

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
        top.add
