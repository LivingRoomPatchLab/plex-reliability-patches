package community.plexreliability
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.immutable.*
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
class LazyIdTest {
 @Test fun `optional tracking id read does not restart tracker and result return survives`() {
  val m=MutableMethod(ImmutableMethod("Lfixture/Metrics;","t",emptyList(),"Ljava/lang/Object;",1,emptySet(),emptySet(),ImmutableMethodImplementation(5,emptyList(),emptyList(),emptyList())))
  m.addInstructions(0,"""
   const/4 v0, 0x0
   invoke-static {}, Lcom/kochava/tracker/Tracker;->getInstance()Lcom/kochava/tracker/Tracker;
   move-result-object v2
   invoke-virtual {v2}, Lcom/kochava/tracker/Tracker;->getDeviceId()Ljava/lang/String;
   move-result-object v2
   return-object v0
  """.trimIndent())
  Transforms.lazyId(m)
  assertEquals(0,m.implementation!!.instructions.count{(it as? ReferenceInstruction)?.reference.toString().contains("Tracker;")})
  assertEquals(Opcode.RETURN_OBJECT,m.implementation!!.instructions.last().opcode)
 }
}
