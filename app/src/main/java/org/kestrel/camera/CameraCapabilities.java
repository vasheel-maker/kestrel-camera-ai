package org.kestrel.camera;
import android.content.Context;
import android.hardware.camera2.*;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.graphics.ImageFormat;
import android.util.Range;
import android.util.Size;
import java.util.*;
public final class CameraCapabilities {
 public static final class Profile {
 public final String id; public final boolean raw,manualSensor,manualFocus,flash,stabilisation; public final Range<Integer> iso,exposureCompensation; public final Range<Long> exposureTime; public final Size[] jpegSizes; public final Float maxZoom; public final Integer facing;
 Profile(String id,CameraCharacteristics c){this.id=id;int[] caps=c.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES);raw=has(caps,CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_RAW);manualSensor=has(caps,CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_SENSOR);Float focus=c.get(CameraCharacteristics.LENS_INFO_MINIMUM_FOCUS_DISTANCE);manualFocus=focus!=null&&focus>0&&has(c.get(CameraCharacteristics.CONTROL_AF_AVAILABLE_MODES),CameraCharacteristics.CONTROL_AF_MODE_OFF);flash=Boolean.TRUE.equals(c.get(CameraCharacteristics.FLASH_INFO_AVAILABLE));stabilisation=has(c.get(CameraCharacteristics.LENS_INFO_AVAILABLE_OPTICAL_STABILIZATION),CameraCharacteristics.LENS_OPTICAL_STABILIZATION_MODE_ON);iso=manualSensor?c.get(CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE):null;exposureTime=manualSensor?c.get(CameraCharacteristics.SENSOR_INFO_EXPOSURE_TIME_RANGE):null;exposureCompensation=c.get(CameraCharacteristics.CONTROL_AE_COMPENSATION_RANGE);maxZoom=c.get(CameraCharacteristics.SCALER_AVAILABLE_MAX_DIGITAL_ZOOM);facing=c.get(CameraCharacteristics.LENS_FACING);StreamConfigurationMap m=c.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);Size[] sizes=m==null?null:m.getOutputSizes(ImageFormat.JPEG);jpegSizes=sizes==null?new Size[0]:sizes.clone();}
 }
 private static boolean has(int[] values,int target){if(values!=null)for(int v:values)if(v==target)return true;return false;}
 public static List<Profile> discover(Context context){List<Profile> result=new ArrayList<>();CameraManager manager=context.getSystemService(CameraManager.class);if(manager==null)return result;try{for(String id:manager.getCameraIdList()){try{result.add(new Profile(id,manager.getCameraCharacteristics(id)));}catch(CameraAccessException|RuntimeException ignored){}}}catch(CameraAccessException|RuntimeException ignored){}return Collections.unmodifiableList(result);}
}
