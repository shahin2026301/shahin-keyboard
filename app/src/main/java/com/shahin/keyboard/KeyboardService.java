package com.shahin.keyboard;
import android.content.Intent;import android.graphics.Color;import android.inputmethodservice.InputMethodService;import android.net.Uri;import android.view.View;import android.widget.*;
public class KeyboardService extends InputMethodService{
boolean ar=true;int mode=0,th=0;
int[] bg={0xFF000000,0xFF0A143C,0xFF320050,0xFF003C28,0xFFFFFFFF};
int[] ky={0xFF282828,0xFF1E3264,0xFF5A2882,0xFF146446,0xFFE6E6E6};
public View onCreateInputView(){return build();}
Button b(String t,View.OnClickListener c){Button x=new Button(this);x.setText(t);x.setTextSize(18);x.setPadding(0,0,0,0);x.setBackgroundColor(ky[th]);x.setTextColor(th==4?Color.BLACK:Color.WHITE);x.setLayoutParams(new LinearLayout.LayoutParams(0,120,1));x.setOnClickListener(c);return x;}
void ty(String s){getCurrentInputConnection().commitText(s,1);}
LinearLayout row(LinearLayout r){LinearLayout x=new LinearLayout(this);r.addView(x);return x;}
View build(){LinearLayout r=new LinearLayout(this);r.setOrientation(1);r.setBackgroundColor(bg[th]);r.setPadding(6,6,6,6);
if(mode==1){String[] s="😂 😍 🥰 😎 🤔 😭 🔥 ❤️ 👍 🙏 🎉 ⭐ 🌙 🦅 👑 💯 😴 🤣".split(" ");
for(int i=0;i<s.length;i+=6){LinearLayout x=row(r);for(int j=i;j<i+6;j++){String z=s[j];x.addView(b(z,v->ty(z)));}}}
else if(mode==2){String[] n={"أسود","أزرق","بنفسجي","أخضر","أبيض"};
for(int i=0;i<5;i++){int t=i;row(r).addView(b(n[i],v->{th=t;mode=0;setInputView(build());}));}}
