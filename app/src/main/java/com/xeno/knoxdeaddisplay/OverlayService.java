package com.xeno.knoxdeaddisplay;
import android.app.*; import android.content.*; import android.graphics.PixelFormat;
import android.os.*; import android.view.*; import android.widget.Toast;
public class OverlayService extends Service {
    private WindowManager wm; private BrokenView view; private long volDownAt;
    private final BroadcastReceiver screenRx=new BroadcastReceiver(){
        public void onReceive(Context c,Intent i){
            // after screen on / unlock, re-assert overlay on top
            if(view!=null){ view.postDelayed(()->{ try{wm.removeView(view);}catch(Exception ignored){}
                try{wm.addView(view,params()); view.requestFocus();}catch(Exception ignored){} },600); }
        }};
    private WindowManager.LayoutParams params(){
        WindowManager.LayoutParams lp=new WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN|WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
            |WindowManager.LayoutParams.FLAG_FULLSCREEN|WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
            PixelFormat.OPAQUE);
        lp.gravity=Gravity.TOP|Gravity.START;
        if(Build.VERSION.SDK_INT>=28) lp.layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        return lp;
    }
    @Override public int onStartCommand(Intent intent,int flags,int startId){
        int variant=intent!=null?intent.getIntExtra("variant",1):1;
        final long holdMs=intent!=null?intent.getLongExtra("holdMs",2000):2000;
        NotificationChannel ch=new NotificationChannel("dead","Dead Display",NotificationManager.IMPORTANCE_LOW);
        getSystemService(NotificationManager.class).createNotificationChannel(ch);
        Notification n=new Notification.Builder(this,"dead")
            .setContentTitle("KNOX DEAD DISPLAY active")
            .setContentText("Hold VOLUME UP to unlock")
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock).build();
        startForeground(1,n);
        wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        if(view!=null){try{wm.removeView(view);}catch(Exception ignored){}}
        view=new BrokenView(this,variant);
        view.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            |View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        view.onUnlock=this::stopSelf;
        view.setOnKeyListener((v,code,ev)->{
            // POWER cannot be intercepted by apps on Android; VOL UP hold is best effort.
            if(code==KeyEvent.KEYCODE_VOLUME_UP){
                if(ev.getAction()==KeyEvent.ACTION_DOWN && ev.getRepeatCount()==0) volDownAt=System.currentTimeMillis();
                if(ev.getAction()==KeyEvent.ACTION_UP && System.currentTimeMillis()-volDownAt>=holdMs) stopSelf();
                return true;
            }
            return false;
        });
        try{ wm.addView(view,params()); view.requestFocus(); }
        catch(Exception e){ Toast.makeText(this,"Overlay permission needed",Toast.LENGTH_LONG).show(); stopSelf(); }
        IntentFilter f=new IntentFilter(); f.addAction(Intent.ACTION_SCREEN_ON); f.addAction(Intent.ACTION_USER_PRESENT);
        try{registerReceiver(screenRx,f);}catch(Exception ignored){}
        return START_STICKY;
    }
    @Override public void onDestroy(){
        try{unregisterReceiver(screenRx);}catch(Exception ignored){}
        if(view!=null&&wm!=null){try{wm.removeView(view);}catch(Exception ignored){}}
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent i){return null;}
}
