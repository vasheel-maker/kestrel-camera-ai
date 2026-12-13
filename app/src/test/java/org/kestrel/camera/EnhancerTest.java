package org.kestrel.camera;
import org.junit.Test;
import static org.junit.Assert.*;
public class EnhancerTest {
 @Test public void clampsOutOfRange(){assertEquals(0,Enhancer.clamp(-100));assertEquals(255,Enhancer.clamp(400));}
 @Test public void preservesValidValues(){for(int i=0;i<256;i++)assertEquals(i,Enhancer.clamp(i));}
 @Test public void roundsConsistently(){assertEquals(128,Enhancer.clamp(127.6));assertEquals(127,Enhancer.clamp(127.4));}
}
