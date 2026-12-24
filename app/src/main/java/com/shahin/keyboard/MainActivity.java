package com.shahin.keyboard;
import android.app.Activity;
import android.os.Bundle;
import android.provider.Settings;
import android.content.Intent;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.LinearLayout;
public class MainActivity extends Activity {
 protected void onCreate(Bundle b){
  super.onCreate(b);
  LinearLayout l=new LinearLayout(this);
  l.setOrientation(LinearLayout.VERTICAL);
  Button a=new Button(this);
  a.setText("تفعيل الكيبورد");
  a.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
  Button c=new Button(this);
  c.setText("اختيار الكيبورد");
  c.setOnClickListener(v->((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker());
  l.addView(a);
  l.addView(c);
  setContentView(l);
 }
}
