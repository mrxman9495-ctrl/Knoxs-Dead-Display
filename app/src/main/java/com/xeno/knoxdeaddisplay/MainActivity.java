package com.xeno.knoxdeaddisplay;
import android.app.Activity; import android.content.*; import android.graphics.Color;
import android.net.Uri; import android.os.*; import android.provider.Settings;
import android.view.Gravity; import android.widget.*; import java.io.File;
public class MainActivity extends Activity {
    private int variant=1; private long holdMs=2000; private boolean advanced=false;
    private TextView status;
    private Button btn(String t){Button b=new Button(this);b.setText(t);b.setTextColor(Color.WHITE);
        b.setBackgroundColor(0xFF1C1F24);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,10,0,10);b.setLayoutParams(lp);return b;}
    private boolean rooted(){String[] p={"/system/xbin/su","/system/bin/su","/sbin/su","/data/local/xbin/su"};
        for(String s:p) if(new File(s).exists()) return true; return false;}
    private void refresh(){status.setText("Overlay permission: "+(Settings.canDrawOverlays(this)?"GRANTED":"NOT GRANTED")
        +"\nRoot status: "+(rooted()?"ROOT DETECTED (not used)":"NOT ROOTED")
        +"\nMode: "+(advanced?"ADVANCED":"DEMO")+"  |  Design: "+(variant+1)+"  |  Unlock hold: "+(holdMs/1000)+"s");}
    @Override protected void onCreate(Bundle s){super.onCreate(s);
        ScrollView sv=new ScrollView(this); LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL); root.setPadding(48,64,48,48);
        root.setBackgroundColor(0xFF0B0D10); sv.addView(root);
        TextView title=new TextView(this); title.setText("KNOX DEAD DISPLAY MODE");
        title.setTextColor(Color.WHITE); title.setTextSize(26); title.setGravity(Gravity.CENTER); root.addView(title);
        TextView sub=new TextView(this); sub.setText("XENO Technology • Fake broken LCD • Black ink only");
        sub.setTextColor(0xFF9AA0A6); sub.setGravity(Gravity.CENTER); root.addView(sub);
        status=new TextView(this); status.setTextColor(0xFFCFD8DC); status.setPadding(0,32,0,16); root.addView(status);
        Button perm=btn("PERMISSION STATUS / ALLOW OVERLAY");
        perm.setOnClickListener(v->{ if(!Settings.canDrawOverlays(this))
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));
            if(Build.VERSION.SDK_INT>=33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);});
        root.addView(perm);
        Button design=btn("BROKEN LCD DESIGN: 2 (tap to change)");
        design.setOnClickListener(v->{variant=(variant+1)%3;design.setText("BROKEN LCD DESIGN: "+(variant+1)+" (tap to change)");refresh();});
        root.addView(design);
        Button preview=btn("BROKEN LCD PREVIEW");
        preview.setOnClickListener(v->{Intent i=new Intent(this,PreviewActivity.class);i.putExtra("variant",variant);startActivity(i);});
        root.addView(preview);
        Button start=btn("START DEAD DISPLAY"); start.setBackgroundColor(0xFFB71C1C);
        start.setOnClickListener(v->{ if(!Settings.canDrawOverlays(this)){perm.performClick();return;}
            Intent i=new Intent(this,OverlayService.class);i.putExtra("variant",variant);i.putExtra("holdMs",holdMs);
            startForegroundService(i); moveTaskToBack(true);});
        root.addView(start);
        Button stop=btn("STOP DEAD DISPLAY");
        stop.setOnClickListener(v->stopService(new Intent(this,OverlayService.class))); root.addView(stop);
        Button mode=btn("DEMO MODE / ADVANCED MODE");
        mode.setOnClickListener(v->{advanced=!advanced;refresh();}); root.addView(mode);
        Button hold=btn("SETTINGS: UNLOCK HOLD TIME");
        hold.setOnClickListener(v->{holdMs=holdMs>=4000?1000:holdMs+1000;refresh();}); root.addView(hold);
        TextView note=new TextView(this); note.setTextColor(0xFF9AA0A6);
        note.setText("\nUnlock: hold VOLUME UP. Android apps cannot intercept POWER button, so POWER+VOL UP is best effort only.\n"
            +"Recovery: long-press bottom-left corner 3 seconds.\nEmergency calls are never blocked. System call screen may appear above overlay.");
        root.addView(note);
        setContentView(sv); refresh();
    }
    @Override protected void onResume(){super.onResume(); if(status!=null)refresh();}
}
