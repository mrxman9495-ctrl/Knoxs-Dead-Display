package com.xeno.knoxdeaddisplay;
import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.os.*;
import android.view.*;
import android.widget.*;
public class DeadActivity extends Activity {
 boolean preview, unlocking; long volAt; Handler h=new Handler(Looper.getMainLooper());
 Runnable unlockRun=()->doUnlock();
 void doUnlock(){if(unlocking)return;unlocking=true;Prefs.p(this).edit().putBoolean("active",false).apply();Intent i=new Intent(this,OverlayService.class);i.setAction(OverlayService.STOP);try{startService(i);}catch(Exception ignored){}finish();}
 void immersive(){
  Window w=getWindow();
  w.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN|WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
  w.clearFlags(WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN);
  if(Build.VERSION.SDK_INT>=27)w.getAttributes().layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
  if(Build.VERSION.SDK_INT>=30){
   w.setDecorFitsSystemWindows(false);
   WindowInsetsController c=w.getInsetsController();
   if(c!=null){c.hide(WindowInsets.Type.statusBars()|WindowInsets.Type.navigationBars());c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);}
  }
  w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
 }
 protected void onCreate(Bundle b){super.onCreate(b);preview=getIntent().getBooleanExtra("preview",false);
  if(Build.VERSION.SDK_INT>=27){setShowWhenLocked(true);setTurnScreenOn(true);}
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED|WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON|WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);
  FrameLayout root=new FrameLayout(this);root.setBackgroundColor(Color.BLACK);root.setFitsSystemWindows(false);
  ImageView img=new ImageView(this);img.setImageResource(Prefs.image(this));img.setScaleType(ImageView.ScaleType.CENTER_CROP);img.setBackgroundColor(Color.BLACK);
  root.addView(img,new FrameLayout.LayoutParams(-1,-1));
  View corner=new View(this);FrameLayout.LayoutParams cp=new FrameLayout.LayoutParams(220,220,Gravity.BOTTOM|Gravity.START);root.addView(corner,cp);
  corner.setOnLongClickListener(v->{doUnlock();return true;});
  setContentView(root);immersive();
 }
 protected void onResume(){super.onResume();immersive();}
 public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);if(f)immersive();}
 public boolean dispatchKeyEvent(KeyEvent e){
  if(e.getKeyCode()==KeyEvent.KEYCODE_VOLUME_UP){
   if(e.getAction()==KeyEvent.ACTION_DOWN&&e.getRepeatCount()==0){volAt=System.currentTimeMillis();h.removeCallbacks(unlockRun);h.postDelayed(unlockRun,preview?600:Prefs.hold(this));}
   if(e.getAction()==KeyEvent.ACTION_UP)h.removeCallbacks(unlockRun);
   return true;
  }
  if(e.getKeyCode()==KeyEvent.KEYCODE_VOLUME_DOWN||e.getKeyCode()==KeyEvent.KEYCODE_BACK)return true;
  return super.dispatchKeyEvent(e);
 }
 public void onBackPressed(){if(preview)finish();}
 protected void onDestroy(){h.removeCallbacks(unlockRun);super.onDestroy();}
}
