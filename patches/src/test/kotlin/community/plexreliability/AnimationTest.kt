package community.plexreliability
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.immutable.*
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
class AnimationTest {
 @Test fun `in flight target is checked before current position`() {
  val m=fixture();Transforms.animation(m)
  val refs=m.implementation!!.instructions.map{(it as? ReferenceInstruction)?.reference.toString()}
  assertTrue(refs.indexOf("Lfixture/Collapse;->u:I") < refs.indexOf("Lfixture/Collapse;->t:I"))
  assertEquals(1,refs.count{it=="Landroid/animation/ValueAnimator;->cancel()V"})
 }
 companion object {fun fixture():MutableMethod {
  val m=MutableMethod(ImmutableMethod("Lfixture/Collapse;","f",listOf(ImmutableMethodParameter("Z",emptySet(),null)),"V",1,emptySet(),emptySet(),ImmutableMethodImplementation(5,emptyList(),emptyList(),emptyList())))
  m.addInstructions(0,"""
   const/4 v0, 0x0
   iget v1, p0, Lfixture/Collapse;->t:I
   if-ne v0, v1, :change
   return-void
   :change
   iput v0, p0, Lfixture/Collapse;->u:I
   iget-boolean v1, p0, Lfixture/Collapse;->q:Z
   if-nez v1, :animate
   iput v0, p0, Lfixture/Collapse;->t:I
   return-void
   :animate
   iget-object v1, p0, Lfixture/Collapse;->v:Landroid/animation/ValueAnimator;
   if-eqz v1, :done
   invoke-virtual {v1}, Landroid/animation/ValueAnimator;->cancel()V
   :done
   return-void
  """.trimIndent());return m
 }}
}
