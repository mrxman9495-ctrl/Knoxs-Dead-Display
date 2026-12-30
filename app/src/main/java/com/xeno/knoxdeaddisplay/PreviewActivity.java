package com.xeno.knoxdeaddisplay;
import android.app.Activity; import android.os.Bundle; import android.view.View;
public class PreviewActivity extends Activity {
    @Override protected void onCreate(Bundle s){super.onCreate(s);
        BrokenView v=new BrokenView(this,getIntent().getIntExtra("variant",1));
        v.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        v.onUnlock=this::finish; setContentView(v);
    }
}
