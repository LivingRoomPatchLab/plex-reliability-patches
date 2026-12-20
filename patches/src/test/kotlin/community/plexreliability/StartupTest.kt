package community.plexreliability
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.immutable.*
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
class StartupTest {
 @Test fun `tracker startup is removed while argument validation remains`() {
  val m=MutableMethod(ImmutableMethod("Lfixture/Startup;","a",listOf(ImmutableMethodParameter("Landroid/content/Context;",emptySet(),null)),"V",1,emptySet(),emptySet(),ImmutableMethodImplementation(4,emptyList(),emptyList(),emptyList())))
  m.addInstructions(0,"""
   const-string v0, "context"
   invoke-static {p1, v0}, Lfixture/Checks;->notNull(Ljava/lang/Object;Ljava/lang/String;)V
   invoke-static {}, Lcom/kochava/tracker/Tracker;->getInstance()Lcom/kochava/tracker/Tracker;
   move-result-object v0
   return-void
  """.trimIndent())
  Transforms.startup(m)
  val refs=m.implementation!!.instructions.map{(it as? ReferenceInstruction)?.reference.toString()}
  assertEquals(0,refs.count{it.contains("Tracker;")})
  assertEquals(1,refs.count{it.contains("notNull")})
 }
}
