package community.plexreliability;
import app.morphe.patcher.patch.Patch;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
public final class ModernDecoderDefinitionTest {
 @Test void decoderHintIsOptInAndHasOneBoundedControl()throws Exception{
  Class<?> c=Class.forName("community.plexreliability.ModernTuningPatchesKt");
  Method getter=null;try{getter=c.getMethod("getModernDecoderRatePatch");}catch(NoSuchMethodException ignored){}
  assertNotNull(getter,"Missing separately selectable bounded decoder hint");
  Patch p=(Patch)getter.invoke(null);assertFalse(p.getDefault());
  assertEquals(2,p.getCompatibility().size());assertEquals(1,p.getOptions().size());
  assertTrue(p.getDescription().contains("whole playback"));
 }
}
