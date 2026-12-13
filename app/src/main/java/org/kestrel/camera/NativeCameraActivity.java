package org.kestrel.camera;
import android.Manifest;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.*;
import android.widget.*;
import androidx.activity.ComponentActivity;
import androidx.camera.core.*;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import com.google.common.util.concurrent.ListenableFuture;
import java.nio.ByteBuffer;
import java.util.concurrent.*;
public class NativeCameraActivity extends ComponentActivity {
 private PreviewView view; private TextView advice; private Button shutter,flip,flash; private ProcessCameraProvider provider; private Camera camera; private ImageCapture capture; private int facing=CameraSelector.LENS_FACING_BACK; private boolean busy=false,torch=false; private final ExecutorService analysis=Executors.newSingleThreadExecutor(); private long last;
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private Button control(String text,String description){Button b=new Button(this);b.setText(text);b.setTextColor(Color.WHITE);b.setTextSize(22);b.setContentDescription(description);b.setBackgroundColor(Color.TRANSPARENT);return b;}
 @Override public void onCreate(Bundle b){super.onCreate(b);LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(Color.BLACK);root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;});
 LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);flash=control("ϟ","Toggle torch");flash.setEnabled(false);top.addView(flash,new LinearLayout.LayoutParams(dp(56),dp(52)));TextView title=new TextView(this);title.setText("✦  SMART ASSIST");title.setTextColor(0xffe7c985);title.setGravity(Gravity.CENTER);top.addView(title,new LinearLayout.LayoutParams(0,dp(52),1));Button close=control("×","Close camera");close.setOnClickListener(v->finish());top.addView(close,new LinearLayout.LayoutParams(dp(56),dp(52)));root.addView(top);
 FrameLayout stage=new FrameLayout(this);view=new PreviewView(this);view.setScaleType(PreviewView.ScaleType.FIT_CENTER);stage.addView(view,new FrameLayout.LayoutParams(-1,-1));advice=new TextView(this);advice.setTextColor(Color.WHITE);advice.setGravity(Gravity.CENTER);advice.setPadding(dp(12),dp(8),dp(12),dp(8));advice.setBackgroundColor(0xaa000000);advice.setText("Starting camera…");stage.addView(advice,new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM));root.addView(stage,new LinearLayout.LayoutParams(-1,0,1));
 LinearLayout bottom=new LinearLayout(this);bottom.setGravity(Gravity.CENTER);Button back=control("‹","Return to editor");back.setOnClickListener(v->finish());bottom.addView(back,new LinearLayout.LayoutParams(0,dp(80),1));shutter=control("","Capture photograph");GradientDrawable circle=new GradientDrawable();circle.setShape(GradientDrawable.OVAL);circle.setColor(Color.WHITE);circle.setStroke(dp(4),0xffb6b6b6);shutter.setBackground(circle);shutter.setEnabled(false);bottom.addView(shutter,new LinearLayout.LayoutParams(dp(70),dp(70)));flip=control("⇄","Switch camera");flip.setEnabled(false);bottom.addView(flip,new LinearLayout.LayoutParams(0,dp(80),1));root.addView(bottom,new LinearLayout.LayoutParams(-1,dp(100)));setContentView(root);
 shutter.setOnClickListener(v->shoot());flip.setOnClickListener(v->{if(busy)return;facing=facing==CameraSelector.LENS_FACING_BACK?CameraSelector.LENS_FACING_FRONT:CameraSelector.LENS_FACING_BACK;bind();});flash.setOnClickListener(v->{if(camera!=null&&camera.getCameraInfo().hasFlashUnit()){torch=!torch;camera.getCameraControl().enableTorch(torch);flash.setTextColor(torch?0xffe7c985:Color.WHITE);}});
 if(ContextCompat.checkSelfPermission(this,Manifest.permission.CAMERA)==PackageManager.PERMISSION_GRANTED)start();else requestPermissions(new String[]{Manifest.permission.CAMERA},7);}
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==7&&g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)start();else advice.setText("Camera permission required");}
 private void start(){ListenableFuture<ProcessCameraProvider> f=ProcessCameraProvider.getInstance(this);f.addListener(()->{try{if(isDestroyed())return;provider=f.get();bind();}catch(Exception e){advice.setText("Camera unavailable");}},ContextCompat.getMainExecutor(this));}
 private void bind(){shutter.setEnabled(false);flip.setEnabled(false);flash.setEnabled(false);capture=null;camera=null;torch=false;flash.setTextColor(Color.WHITE);try{provider.unbindAll();CameraSelector selector=new CameraSelector.Builder().requireLensFacing(facing).build();if(!provider.hasCamera(selector)){facing=facing==CameraSelector.LENS_FACING_BACK?CameraSelector.LENS_FACING_FRONT:CameraSelector.LENS_FACING_BACK;selector=new CameraSelector.Builder().requireLensFacing(facing).build();}
 Preview preview=new Preview.Builder().build();preview.setSurfaceProvider(view.getSurfaceProvider());capture=new ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY).build();ImageAnalysis analyzer=new ImageAnalysis.Builder().setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build();analyzer.setAnalyzer(analysis,this::analyze);
 try{camera=provider.bindToLifecycle(this,selector,preview,capture,analyzer);}catch(IllegalArgumentException e){provider.unbindAll();camera=provider.bindToLifecycle(this,selector,preview,capture);}
 shutter.setEnabled(true);flash.setEnabled(camera.getCameraInfo().hasFlashUnit());flip.setEnabled(provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)&&provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA));advice.setText("");}catch(Exception e){capture=null;advice.setText("Camera unavailable. Return and retry.");}}
 private void analyze(ImageProxy frame){try{long now=android.os.SystemClock.elapsedRealtime();if(now-last<800)return;last=now;ByteBuffer b=frame.getPlanes()[0].getBuffer();int[] hist=new int[256];for(int i=b.position();i<b.limit();i+=32)hist[b.get(i)&255]++;String tip=SceneAdvice.evaluate(hist);runOnUiThread(()->{if(!isDestroyed()&&!busy)advice.setText(tip);});}catch(RuntimeException ignored){}finally{frame.close();}}
 private void shoot(){if(busy||capture==null)return;busy=true;shutter.setEnabled(false);flip.setEnabled(false);ContentValues v=new ContentValues();v.put(MediaStore.Images.Media.DISPLAY_NAME,"Kestrel_original_"+System.currentTimeMillis()+".jpg");v.put(MediaStore.Images.Media.MIME_TYPE,"image/jpeg");v.put(MediaStore.Images.Media.RELATIVE_PATH,"Pictures/Kestrel");try{capture.takePicture(new ImageCapture.OutputFileOptions.Builder(getContentResolver(),MediaStore.Images.Media.EXTERNAL_CONTENT_URI,v).build(),ContextCompat.getMainExecutor(this),new ImageCapture.OnImageSavedCallback(){public void onImageSaved(ImageCapture.OutputFileResults r){if(r.getSavedUri()!=null){setResult(RESULT_OK,new Intent().setData(r.getSavedUri()));finish();}else recover();}public void onError(ImageCaptureException e){recover();}});}catch(RuntimeException e){recover();}}
 private void recover(){busy=false;advice.setText("Capture failed. Please retry.");shutter.setEnabled(capture!=null);try{flip.setEnabled(provider!=null&&provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)&&provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA));}catch(Exception ignored){}}
 @Override protected void onDestroy(){if(provider!=null)provider.unbindAll();analysis.shutdown();super.onDestroy();}
}
