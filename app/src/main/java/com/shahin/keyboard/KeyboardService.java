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
