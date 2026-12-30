package com.xeno.knoxdeaddisplay;
import android.content.Context; import android.graphics.*; import android.view.View; import java.util.Random;
public class BrokenView extends View {
    public int variant; public Runnable onUnlock;
    private long downAt; private float downX, downY;
    public BrokenView(Context c,int v){super(c);variant=v;setFocusable(true);setFocusableInTouchMode(true);}
    @Override protected void onDraw(Canvas cv){
        int w=getWidth(),h=getHeight(); if(w==0)return;
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0,0,0,h,0xFF8A8D91,0xFF55585C,Shader.TileMode.CLAMP));
        cv.drawRect(0,0,w,h,p); p.setShader(null); p.setColor(0xFF000000);
        Path ink=new Path();
        if(variant==0){ // ink dripping from top
            ink.moveTo(0,0); ink.lineTo(w,0); ink.lineTo(w,h*0.18f);
            float[] d={0.42f,0.25f,0.55f,0.32f,0.48f,0.22f,0.38f};
            for(int i=0;i<d.length;i++){float x=w*(1f-(i+1f)/(d.length+1));ink.lineTo(x+w*0.05f,h*d[i]);ink.lineTo(x,h*0.16f);}
            ink.lineTo(0,h*0.30f); ink.close();
        } else if(variant==1){ // right side + bottom dead (approved design 13 style)
            ink.moveTo(w*0.72f,0);
            float[][] pts={{0.78f,0.12f},{0.70f,0.24f},{0.80f,0.36f},{0.68f,0.48f},{0.79f,0.60f},{0.66f,0.72f},{0.75f,0.84f}};
            for(float[] q:pts) ink.lineTo(w*q[0],h*q[1]);
            ink.lineTo(w*0.62f,h*0.90f); ink.lineTo(w*0.45f,h*0.86f); ink.lineTo(w*0.30f,h*0.93f);
            ink.lineTo(w*0.15f,h*0.88f); ink.lineTo(0,h*0.94f); ink.lineTo(0,h); ink.lineTo(w,h); ink.lineTo(w,0); ink.close();
        } else { // center blob + bottom dead
            ink.addOval(new RectF(w*0.18f,h*0.22f,w*0.88f,h*0.68f),Path.Direction.CW);
            Path b=new Path(); b.moveTo(0,h*0.86f); b.lineTo(w*0.25f,h*0.80f); b.lineTo(w*0.5f,h*0.88f);
            b.lineTo(w*0.75f,h*0.81f); b.lineTo(w,h*0.87f); b.lineTo(w,h); b.lineTo(0,h); b.close(); ink.addPath(b);
        }
        cv.drawPath(ink,p);
        // soft ink edge
        p.setAlpha(90); p.setMaskFilter(new BlurMaskFilter(18,BlurMaskFilter.Blur.NORMAL));
        cv.drawPath(ink,p); p.setMaskFilter(null); p.setAlpha(255);
        // dead pixels only (dark dots, no white/color lines)
        Random r=new Random(42+variant); p.setColor(0xFF1A1A1A);
        for(int i=0;i<900;i++) cv.drawRect(r.nextFloat()*w,r.nextFloat()*h,2,2,p);
    }
    @Override public boolean onTouchEvent(android.view.MotionEvent e){
        if(e.getAction()==android.view.MotionEvent.ACTION_DOWN){downAt=System.currentTimeMillis();downX=e.getX();downY=e.getY();}
        if(e.getAction()==android.view.MotionEvent.ACTION_UP){
            long held=System.currentTimeMillis()-downAt;
            // recovery: long-press bottom-left corner 3s
            if(held>=3000 && downX<getWidth()*0.3f && downY>getHeight()*0.7f && onUnlock!=null) onUnlock.run();
        }
        return true;
    }
}
