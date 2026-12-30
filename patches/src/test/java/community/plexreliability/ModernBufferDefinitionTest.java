package community.plexreliability;
import app.morphe.patcher.patch.Patch;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
public final class ModernBufferDefinitionTest {
 @Test void bufferingIsSeparateOptInWithTwoBoundedTimeControls()throws Exception{
  Class<?> c=null;try{c=Class.forName("community.plexreliability.ModernTuningPatchesKt");}catch(ClassNotFoundException ignored){}
  assertNotNull(c,"Missing separately selectable conservative buffering integration");
  Patch p=(Patch)c.getMethod("getModernBufferingPatch").invoke(null);
  assertFalse(p.getDefault());assertTrue(p.getName().startsWith("Plex modern - "));
  assertEquals(2,p.getCompatibility().size());assertEquals(2,p.getOptions().size());
 }
}
