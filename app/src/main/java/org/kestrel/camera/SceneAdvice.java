package org.kestrel.camera;
public final class SceneAdvice {
 private SceneAdvice(){}
 public static String evaluate(int[] histogram){
 if(histogram==null||histogram.length!=256)return "";
 long total=0,dark=0,bright=0,sum=0;
 for(int i=0;i<256;i++){int n=histogram[i];if(n<0)return "";total+=n;sum+=(long)i*n;if(i<32)dark+=n;if(i>245)bright+=n;}
 if(total==0)return "";
 if(dark>total*.30&&bright>total*.08)return "Turn away from the bright background; tap your subject";
 if(bright>total*.15)return "Reduce exposure to preserve highlights";
 if(sum/(double)total<65)return "Face a light source and hold the phone steady";
 return "Tap your subject to focus; check the framing";
 }
}
