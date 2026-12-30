package community.plexreliability;
import app.morphe.patcher.extensions.InstructionExtensions;
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import com.android.tools.smali.dexlib2.iface.Method;
import org.junit.jupiter.api.Test;
import java.lang.reflect.InvocationTargetException;
import static org.junit.jupiter.api.Assertions.*;
public final class ModernContractTest {
 private static void check(Method changed,Method original)throws Throwable {
  Class<?> c=null;
  try{c=Class.forName("community.plexreliability.ModernContracts");}catch(ClassNotFoundException ignored){}
  assertNotNull(c,"Missing typed modern method guard");
  try{c.getMethod("check",Method.class,Method.class).invoke(null,changed,original);}catch(InvocationTargetException e){throw e.getCause();}
 }
 @Test void acceptsEquivalentDistinctMethodImplementations()throws Throwable {
  check(ListenerTest.Companion.fixtureListener(),ListenerTest.Companion.fixtureListener());
 }
 @Test void refusesChangedInstructionsBeforeMutation() {
  MutableMethod changed=ListenerTest.Companion.fixtureListener();
  InstructionExtensions.INSTANCE.addInstructions(changed,0,"nop");
  assertThrows(IllegalArgumentException.class,()->check(changed,ListenerTest.Companion.fixtureListener()));
 }
}
