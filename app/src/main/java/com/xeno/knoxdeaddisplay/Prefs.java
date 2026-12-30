package com.xeno.knoxdeaddisplay;
import android.content.*;
public class Prefs {
 static SharedPreferences p(Context c){return c.getSharedPreferences("kdd",0);}
 static int variant(Context c){return p(c).getInt("variant",2);}
 static int hold(Context c){return p(c).getInt("hold",2000);}
 static boolean active(Context c){return p(c).getBoolean("active",false);}
 static int image(Context c){int v=variant(c); return v==1?R.drawable.design1:(v==3?R.drawable.design3:R.drawable.design2);}
}
