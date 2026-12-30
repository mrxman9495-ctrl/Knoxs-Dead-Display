package com.xeno.knoxdeaddisplay;
import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
public class MainActivity extends Activity {
 TextView status;
 Button btn(String s){Button b=new Button(this);b.setText(s);b.setAllCaps(false);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,8,0,8);b.setLayoutParams(lp);return b;}
 void refresh(){status.setText("Design: "+Prefs.variant(this)+"  •  Unlock hold: "+(Prefs.hold(this)/1000)+"s\nOverlay permission: "+(Settings.canDrawOverlays(this)?"GRANTED":"NOT GRANTED")+"\nActive: "+Prefs.active(this));}
 protected void onResume(){super.onResume();refresh();}
 protected void onCreate(Bundle b){super.onCreate(b);
  if(Build.VERSION.SDK_INT>=33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);
  ScrollView sv=new ScrollView(this); LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(36,36,36,36); root.setBackgroundColor(0xFF0B0D10); sv.addView(root);
  TextView t=new TextView(this);t.setText("KNOX DEAD DISPLAY MODE");t.setTextColor(Color.WHITE);t.setTextSize(25);t.setGravity(Gravity.CENTER);root.addView(t);
  TextView sub=new TextView(this);sub.setText("v1.1 • XENO Technology");sub.setTextColor(0xFF9AA0A6);sub.setGravity(Gravity.CENTER);root.addView(sub);
  status=new TextView(this);status.setTextColor(0xFFCFD8DC);status.setPadding(0,28,0,12);root.addView(status);
  Button perm=btn("1. OVERLAY PERMISSION");perm.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()))));root.addView(perm);
  Button fsi=btn("2. FULL-SCREEN / LOCK SCREEN PERMISSION");fsi.setOnClickListener(v->{try{if(Build.VERSION.SDK_INT>=34)startActivity(new Intent("android.settings.MANAGE_APP_USE_FULL_SCREEN_INTENT",Uri.parse("package:"+getPackageName())));else Toast.makeText(this,"Android 13 or lower: no separate switch",1).show();}catch(Exception e){startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName())));}});root.addView(fsi);
  Button dnd=btn("3. DO NOT DISTURB SETTINGS (optional)");dnd.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)));root.addView(dnd);
  Button design=btn("CHANGE DESIGN (1 / 2 / 3)");design.setOnClickListener(v->{int n=Prefs.variant(this)%3+1;Prefs.p(this).edit().putInt("variant",n).apply();refresh();});root.addView(design);
  Button hold=btn("UNLOCK HOLD TIME");hold.setOnClickListener(v->{int n=Prefs.hold(this)>=4000?1000:Prefs.hold(this)+1000;Prefs.p(this).edit().putInt("hold",n).apply();refresh();});root.addView(hold);
  Button prev=btn("BROKEN DISPLAY PREVIEW");prev.setOnClickListener(v->{Intent i=new Intent(this,DeadActivity.class);i.putExtra("preview",true);startActivity(i);});root.addView(prev);
  Button start=btn("START DEAD DISPLAY");start.setOnClickListener(v->{if(!Settings.canDrawOverlays(this)){Toast.makeText(this,"Overlay permission first",1).show();return;}Prefs.p(this).edit().putBoolean("active",true).apply();Intent i=new Intent(this,OverlayService.class);if(Build.VERSION.SDK_INT>=26)startForegroundService(i);else startService(i);refresh();});root.addView(start);
  Button stop=btn("STOP DEAD DISPLAY");stop.setOnClickListener(v->{Prefs.p(this).edit().putBoolean("active",false).apply();Intent i=new Intent(this,OverlayService.class);i.setAction(OverlayService.STOP);startService(i);refresh();});root.addView(stop);
  TextView note=new TextView(this);note.setTextColor(0xFF9AA0A6);note.setPadding(0,24,0,0);
  note.setText("Unlock: VOLUME UP hold. Recovery: bottom-left corner long-press 3s.\n\nHonest limit: secure PIN/pattern lock, incoming-call and emergency screens are Android system UI. No normal app can guarantee hiding them or intercept POWER. This app restores fake display on screen-on/unlock and never blocks calls.");root.addView(note);
  setContentView(sv);refresh();
 }
}
