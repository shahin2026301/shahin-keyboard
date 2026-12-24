package com.shahin.keyboard;
import android.content.Intent;
import android.graphics.Color;
import android.inputmethodservice.InputMethodService;
import android.net.Uri;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
public class KeyboardService extends InputMethodService{
boolean arabic=true;int mode=0;int theme=0;
int[] bgs={Color.BLACK,Color.rgb(10,20,60),Color.rgb(50,0,80),Color.rgb(0,60,40),Color.WHITE};
int[] keys={Color.rgb(40,40,40),Color.rgb(30,50,100),Color.rgb(90,40,130),Color.rgb(20,100,70),Color.rgb(230,230,230)};
public View onCreateInputView(){return build();}
LinearLayout row(){LinearLayout r=new LinearLayout(this);r.setOrientation(LinearLayout.HORIZONTAL);return r;}
Button btn(String t,View.OnClickListener c){
Button b=new Button(this);b.setText(t);b.setTextSize(18);b.setPadding(0,0,0,0);
b.setBackgroundColor(keys[theme]);b.setTextColor(theme==4?Color.BLACK:Color.WHITE);
b.setLayoutParams(new LinearLayout.LayoutParams(0,120,1));b.setOnClickListener(c);return b;}
void type(String s){getCurrentInputConnection().commitText(s,1);}
View build(){
LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
root.setBackgroundColor(bgs[theme]);root.setPadding(6,6,6,6);
if(mode==1){
String[] st={"😂","😍","🥰","😎","🤔","😭","🔥","❤️","👍","🙏","🎉","⭐","🌙","🦅","👑","💯","😴","🤣","😡","🥺","👏","💪","🌹","☕"};
for(int i=0;i<st.length;i+=6){LinearLayout r=row();
for(int j=i;j<i+6&&j<st.length;j++){final String s=st[j];r.addView(btn(s,v->type(s)));}
root.addView(r);}
}else if(mode==2){
String[] names={"أسود","أزرق","بنفسجي","أخضر","أبيض"};
for(int i=0;i<names.length;i++){final int t=i;LinearLayout r=row();
r.addView(btn(names[i],v->{theme=t;mode=0;setInputView(build());}));root.addView(r);}
}else{
String[] rows=arabic?new String[]{"ضصثقفغعهخحجد","شسيبلاتنمكط","ئءؤرلاىةوزظ"}
:new String[]{"qwertyuiop","asdfghjkl","zxcv
             
