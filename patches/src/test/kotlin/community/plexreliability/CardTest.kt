package community.plexreliability
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.immutable.*
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
class CardTest {
 @Test fun `fallback cancellation runs before the image early return`() {
   val m=fixtureBind();Transforms.cardBind(m)
   assertTrue((m.implementation!!.instructions[0] as? ReferenceInstruction)?.reference.toString().contains("->v:Landroid/os/Handler;"))
   assertEquals(1,m.implementation!!.instructions.count{(it as? ReferenceInstruction)?.reference.toString().contains("removeCallbacksAndMessages")})
 }
 @Test fun `clear item branch cancels its own pending fallback`() {
  val m=MutableMethod(ImmutableMethod("Lfixture/Card;","setPlexItem",listOf(ImmutableMethodParameter("Ljava/lang/Object;",emptySet(),null)),"V",1,emptySet(),emptySet(),ImmutableMethodImplementation(5,emptyList(),emptyList(),emptyList())))
  m.addInstructions(0,"""
   if-eqz p1, :clear
   return-void
   :clear
   const-string p1, ""
   return-void
  """.trimIndent())
  Transforms.cardClear(m)
  val branch=m.implementation!!.instructions[0] as com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
  val target=m.implementation!!.instructions[branch.target.location.index]
  assertTrue((target as? ReferenceInstruction)?.reference.toString().contains("->v:Landroid/os/Handler;"))
 }
 companion object {
  fun fixtureBind():MutableMethod {
   val params=listOf("Ljava/lang/Object;","Landroid/view/View;","Landroid/widget/TextView;").map{ImmutableMethodParameter(it,emptySet(),null)}
   val m=MutableMethod(ImmutableMethod("Lfixture/Card;","m",params,"V",1,emptySet(),emptySet(),ImmutableMethodImplementation(8,emptyList(),emptyList(),emptyList())))
   m.addInstructions(0,"""
    if-nez p2, :present
    return-void
    :present
    const/4 v1, 0x0
    iget-object v0, p0, Lfixture/Card;->v:Landroid/os/Handler;
    invoke-virtual {v0, v1}, Landroid/os/Handler;->removeCallbacksAndMessages(Ljava/lang/Object;)V
    return-void
   """.trimIndent());return m
  }
 }
}
