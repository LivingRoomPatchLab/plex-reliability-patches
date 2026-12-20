package community.plexreliability;
import app.morphe.patcher.extensions.InstructionExtensions;
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public final class InteropRegressionTest {
 @Test void acceptsAnExactlyReviewedImplementation() {
  MutableMethod m=ListenerTest.Companion.fixtureListener();
  Contracts.INSTANCE.check(m,Contracts.INSTANCE.digest(m));
 }
 @Test void refusesAWrongWellFormedFingerprint() {
  MutableMethod m=ListenerTest.Companion.fixtureListener();
  assertThrows(IllegalArgumentException.class,()->Contracts.INSTANCE.check(m,"0".repeat(64)));
 }
 @Test void dispatchThroughReferenceSuperclassUsesOneSnapshot() {
  MutableMethod m=ListenerTest.Companion.fixtureListener();
  for(int index:new int[]{1,5}) InstructionExtensions.INSTANCE.replaceInstruction(m,index,"invoke-virtual {v0}, Ljava/lang/ref/Reference;->get()Ljava/lang/Object;");
  Transforms.INSTANCE.singleSnapshot(m);
  long count=m.getImplementation().getInstructions().stream().filter(i-> i instanceof ReferenceInstruction && ((ReferenceInstruction)i).getReference() instanceof MethodReference && ((MethodReference)((ReferenceInstruction)i).getReference()).getName().equals("get")).count();
  assertEquals(1,count);
 }
}
