package community.plexreliability;
import app.morphe.patcher.patch.Patch;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
public final class ModernPrivacyDefinitionTest {
 @Test void privacyIsSeparatelySelectableAndOffByDefault()throws Exception {
  Class<?> c=null;try{c=Class.forName("community.plexreliability.ModernNativePatchesKt");}catch(ClassNotFoundException ignored){}
  assertNotNull(c,"Missing separately selectable modern privacy integration");
  Patch p=(Patch)c.getMethod("getModernPrivacyPatch").invoke(null);
  assertFalse(p.getDefault());assertTrue(p.getName().startsWith("Plex modern - "));
  assertEquals(2,p.getCompatibility().size());
 }
}
