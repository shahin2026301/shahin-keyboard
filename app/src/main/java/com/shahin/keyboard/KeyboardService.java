package com.shahin.keyboard;
import android.inputmethodservice.InputMethodService;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
public class KeyboardService extends InputMethodService {
 public View onCreateInputView(){
  LinearLayout root=new LinearLayout(this);
  root.setOrientation(LinearLayout.VERTICAL);
  String[] rows={"ضصثقفغعهخحجد","شسيبلاتنمكط","ئءؤرلاىةوزظ"};
  for(String row:rows){
   LinearLayout r=new LinearLayout(this);
   for(char ch:row.toCharArray()){
    Button b=new Button(this);
    b.setText(String.valueOf(ch));
    b.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
    b.setOnClickListener(v->getCurrentInputConnection().commitText(String.valueOf(ch),1));
    r.addView(b);
   }
   root.addView(r);
  }
  LinearLayout r=new LinearLayout(this);
  Button del=new Button(this);
  del.setText("⌫");
  del.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
  del.setOnClickListener(v->getCurrentInputConnection().deleteSurroundingText(1,0));
  Button space=new Button(this);
  space.setText("مسافة");
  space.setLayoutParams(new LinearLayout.LayoutParams(0,-2,3));
  space.setOnClickListener(v->getCurrentInputConnection().commitText(" ",1));
  Button enter=new Button(this);
  enter.setText("↵");
  enter.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
  enter.setOnClickListener(v->getCurrentInputConnection().commitText("\n",1));
  r.addView(del);
  r.addView(space);
  r.addView(enter);
  root.addView(r);
  return root;
 }
}
