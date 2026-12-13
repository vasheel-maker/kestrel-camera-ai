package org.kestrel.camera;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import ai.onnxruntime.*;
import java.io.*;
import java.nio.FloatBuffer;
import java.util.Collections;

public final class NeuralEnhancer {
 private NeuralEnhancer(){}
 public static Bitmap apply(Context context, Bitmap src, float strength) throws Exception {
  int w=src.getWidth(),h=src.getHeight();
  float scale=Math.min(1f,512f/Math.max(w,h));
  int sw=Math.max(32,Math.round(w*scale/8)*8),sh=Math.max(32,Math.round(h*scale/8)*8);
  Bitmap small=Bitmap.createScaledBitmap(src,sw,sh,true);
  int n=sw*sh;int[] pixels=new int[n];small.getPixels(pixels,0,sw,0,0,sw,sh);
  if(small!=src)small.recycle();
  float[] input=new float[3*n];double mean=0;
  for(int i=0;i<n;i++){int p=pixels[i];input[i]=Color.red(p)/255f;input[n+i]=Color.green(p)/255f;input[2*n+i]=Color.blue(p)/255f;mean+=Enhancer.lum(p);}
  String model=mean/n<70?"iat_lol_v2.onnx":"iat_exposure.onnx";
  File dir=new File(context.getCacheDir(),"iat-v1");if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("Model directory");
  for(String name:new String[]{model,model+".data"}){File file=new File(dir,name);try(InputStream in=context.getAssets().open(name);OutputStream out=new FileOutputStream(file)){byte[] buf=new byte[8192];int count;while((count=in.read(buf))!=-1)out.write(buf,0,count);}}
  OrtEnvironment env=OrtEnvironment.getEnvironment();
  float[][][] prediction;
  try(OrtSession.SessionOptions opts=new OrtSession.SessionOptions()){
   opts.setIntraOpNumThreads(2);
   try(OrtSession session=env.createSession(new File(dir,model).getAbsolutePath(),opts);
       OnnxTensor tensor=OnnxTensor.createTensor(env,FloatBuffer.wrap(input),new long[]{1,3,sh,sw});
       OrtSession.Result result=session.run(Collections.singletonMap("input",tensor))){
    prediction=((float[][][][])result.get("enhanced").orElseThrow(()->new IllegalStateException("Missing enhanced output")).getValue())[0];
   }
  }
  if(prediction.length!=3||prediction[0].length!=sh||prediction[0][0].length!=sw)throw new IOException("Unexpected output shape");
  float amount=Float.isNaN(strength)?0:Math.max(0,Math.min(1,strength));
  for(int c=0;c<3;c++)for(int y=0;y<sh;y++)for(int x=0;x<sw;x++){float v=prediction[c][y][x];if(!Float.isFinite(v))throw new IOException("Nonfinite model output");prediction[c][y][x]=Math.max(0,Math.min(1,v))-input[c*n+y*sw+x];}
  Bitmap out=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);int[] row=new int[w];
  for(int y=0;y<h;y++){src.getPixels(row,0,w,0,y,w,1);float fy=y*(sh-1f)/Math.max(1,h-1);int y0=(int)fy,y1=Math.min(sh-1,y0+1);float dy=fy-y0;
   for(int x=0;x<w;x++){float fx=x*(sw-1f)/Math.max(1,w-1);int x0=(int)fx,x1=Math.min(sw-1,x0+1);float dx=fx-x0;int p=row[x];int r=Color.red(p),g=Color.green(p),b=Color.blue(p);
    r=Enhancer.clamp(r+255*amount*sample(prediction[0],x0,x1,y0,y1,dx,dy));g=Enhancer.clamp(g+255*amount*sample(prediction[1],x0,x1,y0,y1,dx,dy));b=Enhancer.clamp(b+255*amount*sample(prediction[2],x0,x1,y0,y1,dx,dy));row[x]=Color.rgb(r,g,b);}
   out.setPixels(row,0,w,0,y,w,1);
  }return out;
 }
 private static float sample(float[][] a,int x0,int x1,int y0,int y1,float dx,float dy){return (a[y0][x0]*(1-dx)+a[y0][x1]*dx)*(1-dy)+(a[y1][x0]*(1-dx)+a[y1][x1]*dx)*dy;}
}
