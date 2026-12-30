package community.plexreliability;
import app.morphe.patcher.extensions.InstructionExtensions;
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;
import org.junit.jupiter.api.Test;
import java.lang.reflect.InvocationTargetException;
import static org.junit.jupiter.api.Assertions.*;
public final class ModernBufferTest {
 private static MutableMethod fixture(){
  MutableMethod m=ListenerTest.Companion.fixtureListener();
  InstructionExtensions.INSTANCE.removeInstructions(m,0,m.getImplementation().getInstructions().size());
  InstructionExtensions.INSTANCE.addInstructions(m,0,"const-wide/16 v0, 2500\nconst/16 v2, 5000\nreturn-void");return m;
 }
 private static void apply(MutableMethod m,String expected,int start,int resume)throws Throwable{
  Class<?> c=null;try{c=Class.forName("community.plexreliability.ModernBufferTransforms");}catch(ClassNotFoundException ignored){}
  assertNotNull(c,"Missing bounded buffering-time transform");
  try{c.getMethod("apply",MutableMethod.class,String.class,int.class,int.class).invoke(null,m,expected,start,resume);}catch(InvocationTargetException e){throw e.getCause();}
 }
 @Test void changesOnlyReviewedIntegerAndWideTimeThresholds()throws Throwable{
  MutableMethod m=fixture();String before=ModernContracts.digest(m);apply(m,before,2000,4000);
  assertEquals(3,m.getImplementation().getInstructions().size());
  assertEquals(2000,((WideLiteralInstruction)m.getImplementation().getInstructions().get(0)).getWideLiteral());
  assertEquals(4000,((WideLiteralInstruction)m.getImplementation().getInstructions().get(1)).getWideLiteral());
  assertThrows(IllegalArgumentException.class,()->apply(m,before,2000,4000));
 }
 @Test void rejectsInvalidThresholdsWithoutChangingInput(){
  MutableMethod m=fixture();String before=ModernContracts.digest(m);
  assertThrows(IllegalArgumentException.class,()->apply(m,before,2500,1000));
  assertEquals(before,ModernContracts.digest(m));
 }
}
