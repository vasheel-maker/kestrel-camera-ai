package org.kestrel.camera;
import android.graphics.*;
public final class Enhancer {
 static int clamp(double x){return (int)Math.max(0,Math.min(255,Math.round(x)));}
 static double lum(int p){return .2126*Color.red(p)+.7152*Color.green(p)+.0722*Color.blue(p);}
 public static Bitmap apply(Bitmap src,float strength){int w=src.getWidth(),h=src.getHeight();Bitmap sample=Bitmap.createScaledBitmap(src,Math.min(w,256),Math.min(h,256),true);int[] s=new int[sample.getWidth()*sample.getHeight()];sample.getPixels(s,0,sample.getWidth(),0,0,sample.getWidth(),sample.getHeight());double mean=0;for(int p:s)mean+=lum(p);mean/=s.length;if(sample!=src)sample.recycle();double lift=Math.max(-.12,Math.min(.42,(125-mean)/180));Bitmap out=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);int[] row=new int[w];for(int y=0;y<h;y++){src.getPixels(row,0,w,0,y,w,1);for(int x=0;x<w;x++){int p=row[x];double l=lum(p),n=l/255.;double shadow=Math.max(0,1-n*2);double highlight=Math.max(0,(n-.75)*4);double delta=strength*(lift*255*4*n*(1-n)+.08*(l-128)*4*n*(1-n)+22*shadow*shadow-12*highlight*highlight);double sat=1+.06*strength;row[x]=Color.rgb(clamp(l+(Color.red(p)-l)*sat+delta),clamp(l+(Color.green(p)-l)*sat+delta),clamp(l+(Color.blue(p)-l)*sat+delta));}out.setPixels(row,0,w,0,y,w,1);}return out;}
}
