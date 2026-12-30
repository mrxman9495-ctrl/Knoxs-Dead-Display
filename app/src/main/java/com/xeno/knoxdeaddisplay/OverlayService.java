package com.xeno.knoxdeaddisplay;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
public class OverlayService extends Service {
 public static final String STOP="com.xeno.knoxdeaddisplay.STOP";
 WindowManager wm; ImageView view; Handler h=new Handler(Looper.getMainLooper()); BroadcastReceiver rx; boolean volHeld;
 Runnable volUnlock=()->{Prefs.p(this).edit().putBoolean("active",false).apply();stopSelf();};
 Notification notif(boolean full){
  String ch="kdd";NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
  if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new NotificationChannel(ch,"Dead Display",NotificationManager.IMPORTANCE_HIGH));
  Intent i=new Intent(this,DeadActivity.class);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);
  PendingIntent pi=PendingIntent.getActivity(this,7,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,ch):new Notification.Builder(this);
  b.setSmallIcon(android.R.drawable.ic_lock_idle_lock).setContentTitle("KNOX DEAD DISPLAY").setContentText("Active").setOngoing(true).setContentIntent(pi).setCategory(Notification.CATEGORY_ALARM).setPriority(Notification.PRIORITY_MAX).setVisibility(Notification.VISIBILITY_SECRET);
  if(full)b.setFullScreenIntent(pi,true);
  return b.build();
 }
 void launchDead(){
  if(!Prefs.active(this))return;
  Intent i=new Intent(this,DeadActivity.class);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_NO_ANIMATION);
  try{startActivity(i);}catch(Exception ignored){}
  try{NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);nm.notify(42,notif(true));}catch(Exception ignored){}
 }
 WindowManager.LayoutParams params(){
  int type=Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE;
  WindowManager.LayoutParams lp=new WindowManager.LayoutParams(-1,-1,type,
   WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN|WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS|WindowManager.LayoutParams.FLAG_FULLSCREEN|WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
   PixelFormat.OPAQUE);
  lp.gravity=Gravity.TOP|Gravity.START;lp.x=0;lp.y=0;
  if(Build.VERSION.SDK_INT>=28)lp.layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
  return lp;
 }
 void showOverlay(){
  if(!Prefs.active(this)||!Settings.canDrawOverlays(this))return;
  try{if(view!=null&&view.getParent()!=null)wm.removeView(view);}catch(Exception ignored){}
  view=new ImageView(this);view.setImageResource(Prefs.image(this));view.setScaleType(ImageView.ScaleType.CENTER_CROP);view.setBackgroundColor(Color.BLACK);view.setFitsSystemWindows(false);
  view.setFocusable(true);view.setFocusableInTouchMode(true);
  view.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
  view.setOnKeyListener((v,code,e)->{
   if(code==KeyEvent.KEYCODE_VOLUME_UP){
    if(e.getAction()==KeyEvent.ACTION_DOWN&&!volHeld){volHeld=true;h.postDelayed(volUnlock,Prefs.hold(this));}
    if(e.getAction()==KeyEvent.ACTION_UP){volHeld=false;h.removeCallbacks(volUnlock);}
    return true;
   }return code==KeyEvent.KEYCODE_VOLUME_DOWN;
  });
  long[] down={0};
  view.setOnTouchListener((v,e)->{
   if(e.getAction()==MotionEvent.ACTION_DOWN&&e.getX()<220&&e.getY()>v.getHeight()-220)down[0]=System.currentTimeMillis();
   if(e.getAction()==MotionEvent.ACTION_UP&&down[0]>0&&System.currentTimeMillis()-down[0]>=3000){Prefs.p(this).edit().putBoolean("active",false).apply();stopSelf();}
   return true;
  });
  try{wm.addView(view,params());view.requestFocus();}catch(Exception ignored){}
 }
 public void onCreate(){super.onCreate();wm=(WindowManager)getSystemService(WINDOW_SERVICE);
  try{startForeground(41,notif(false));}catch(Exception ignored){}
  rx=new BroadcastReceiver(){public void onReceive(Context c,Intent i){
   if(Intent.ACTION_SCREEN_OFF.equals(i.getAction())){try{if(view!=null&&view.getParent()!=null)wm.removeView(view);}catch(Exception ignored){}}
   else{h.postDelayed(()->{showOverlay();launchDead();},250);}
  }};
  IntentFilter f=new IntentFilter();f.addAction(Intent.ACTION_SCREEN_ON);f.addAction(Intent.ACTION_USER_PRESENT);f.addAction(Intent.ACTION_SCREEN_OFF);
  registerReceiver(rx,f);
 }
 public int onStartCommand(Intent i,int flags,int id){
  if(i!=null&&STOP.equals(i.getAction())){Prefs.p(this).edit().putBoolean("active",false).apply();stopSelf();return START_NOT_STICKY;}
  Prefs.p(this).edit().putBoolean("active",true).apply();
  showOverlay();h.postDelayed(this::launchDead,350);
  return START_STICKY;
 }
 public void onDestroy(){
  h.removeCallbacks(volUnlock);
  try{if(rx!=null)unregisterReceiver(rx);}catch(Exception ignored){}
  try{if(view!=null&&view.getParent()!=null)wm.removeView(view);}catch(Exception ignored){}
  try{NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);nm.cancel(42);}catch(Exception ignored){}
  super.onDestroy();
 }
 public IBinder onBind(Intent i){return null;}
}
