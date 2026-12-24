package com.shahin.keyboard;
import android.content.Intent;import android.graphics.Color;import android.inputmethodservice.InputMethodService;import android.net.Uri;import android.view.View;import android.widget.*;
public class KeyboardService extends InputMethodService{
boolean ar=true;int mode=0,th=0;
int[] bg={0xFF000000,0xFF0A143C,0xFF320050,0xFF003C28,0xFFFFFFFF};
