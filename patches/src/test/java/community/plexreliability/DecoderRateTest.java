package community.plexreliability;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
public final class DecoderRateTest {
 private static float hint(float rate,int desired)throws Exception{
  Class<?> c=null;try{c=Class.forName("community.plexreliability.extension.DecoderRate");}catch(ClassNotFoundException ignored){}
  assertNotNull(c,"Missing bounded decoder operating-rate helper");
  return (Float)c.getMethod("hint",float.class,int.class).invoke(null,rate,desired);
 }
 @Test void raisesOnlyPositiveKnownRatesBelowTheSelectedBound()throws Exception{
  assertEquals(60f,hint(24f,60));assertEquals(60f,hint(60f,60));assertEquals(144f,hint(144f,60));
  assertEquals(24f,hint(24f,0));assertEquals(24f,hint(24f,121));assertEquals(24f,hint(24f,-1));
 }
 @Test void preservesUnknownZeroNegativeAndNonFiniteRates()throws Exception{
  assertEquals(0f,hint(0f,60));assertEquals(-1f,hint(-1f,60));
  assertTrue(Float.isNaN(hint(Float.NaN,60)));assertEquals(Float.POSITIVE_INFINITY,hint(Float.POSITIVE_INFINITY,60));
 }
}
