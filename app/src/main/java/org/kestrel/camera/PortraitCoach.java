package org.kestrel.camera;
import android.graphics.Bitmap;
import android.graphics.PointF;
import android.media.FaceDetector;
import java.nio.ByteBuffer;
import androidx.camera.core.ImageProxy;
final class PortraitCoach {
 private PortraitCoach(){}
 static String inspect(ImageProxy frame){
  int rotation=frame.getImageInfo().getRotationDegrees();
  int w=frame.getWidth(),h=frame.getHeight();
  if(w<2||h<2)return "";
  int ow=rotation==90||rotation==270?h:w,oh=rotation==90||rotation==270?w:h;
  int dw=Math.max(2,Math.min(320,ow)&~1),dh=Math.max(2,Math.round(oh*(dw/(float)ow)));
  if(dh>640)return "";
  ImageProxy.PlaneProxy plane=frame.getPlanes()[0];ByteBuffer b=plane.getBuffer();int base=b.position(),row=plane.getRowStride(),pixel=plane.getPixelStride();
  int[] colors=new int[dw*dh];
  for(int y=0;y<dh;y++)for(int x=0;x<dw;x++){
   int u=x*ow/dw,v=y*oh/dh,sx=u,sy=v;
   if(rotation==90){sx=v;sy=h-1-u;}else if(rotation==180){sx=w-1-u;sy=h-1-v;}else if(rotation==270){sx=w-1-v;sy=u;}
   long i=(long)base+(long)sy*row+(long)sx*pixel;int l=i>=base&&i<b.limit()?b.get((int)i)&255:0;colors[y*dw+x]=0xff000000|(l<<16)|(l<<8)|l;
  }
  Bitmap image=Bitmap.createBitmap(dw,dh,Bitmap.Config.RGB_565);
  try{
   image.setPixels(colors,0,dw,0,0,dw,dh);
   FaceDetector.Face[] faces=new FaceDetector.Face[5];int n=new FaceDetector(dw,dh,5).findFaces(image,faces);
   for(int j=0;j<n;j++){FaceDetector.Face face=faces[j];if(face==null||face.confidence()<0.55f)continue;PointF p=new PointF();face.getMidPoint(p);float d=face.eyesDistance();if(d<4)continue;
    if(p.x-d*1.5f<0||p.x+d*1.5f>dw||p.y-d*1.5f<0)return "Leave more space around the face";
    int sum=0,count=0;for(int y=Math.max(0,(int)(p.y-d));y<Math.min(dh,p.y+d);y++)for(int x=Math.max(0,(int)(p.x-d));x<Math.min(dw,p.x+d);x++){sum+=colors[y*dw+x]&255;count++;}
    if(count>0&&sum/(float)count<75)return "Turn the subject towards softer light";
    if(n==1&&p.y>dh*.55f)return "Reduce empty space above the subject";
   }
   return "";
  }finally{image.recycle();}
 }
}
