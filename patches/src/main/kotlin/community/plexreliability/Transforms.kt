package community.plexreliability
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

internal object Transforms {
    fun lazyId(method: MutableMethod) {
        val i=method.implementation!!.instructions
        val start=i.indices.single { val r=(i[it] as? ReferenceInstruction)?.reference as? MethodReference
            r!=null && r.definingClass=="Lcom/kochava/tracker/Tracker;" && r.name=="getInstance" && r.parameterTypes.isEmpty() }
        require(start>0 && i.last().opcode==Opcode.RETURN_OBJECT)
        // Keep the already constructed metrics result and its original return.
        method.removeInstructions(start,i.size-start-1)
    }
    fun startup(method: MutableMethod) {
        val i=method.implementation!!.instructions
        require(method.returnType=="V" && i.size>2 && i[0].opcode==Opcode.CONST_STRING && i[1].opcode==Opcode.INVOKE_STATIC)
        // Retain the original Context validation; create()/Kotlin Unit bridge stays unchanged.
        require(i.last().opcode==Opcode.RETURN_VOID)
        method.removeInstructions(2,i.size-3)
        method.addInstruction(2,"return-void")
    }
    fun cardClear(method: MutableMethod) {
        val first=method.implementation!!.instructions[0] as BuilderInstruction21t
        require(first.opcode==Opcode.IF_EQZ)
        val clear=first.target.location.index
        val owner=method.definingClass
        val original=method.implementation!!.instructions[clear]
        require(original.opcode==Opcode.CONST_STRING && ((original as ReferenceInstruction).reference as StringReference).string.isEmpty())
        method.replaceInstruction(clear,"iget-object v0, p0, $owner->v:Landroid/os/Handler;")
        method.addInstructions(clear+1,"""
            const/4 v1, 0x0
            invoke-virtual {v0, v1}, Landroid/os/Handler;->removeCallbacksAndMessages(Ljava/lang/Object;)V
            const-string p1, ""
        """.trimIndent())
    }
    fun cardBind(method: MutableMethod) {
        val owner=method.definingClass
        val initial=method.implementation!!.instructions
        require(initial[0].opcode==Opcode.IF_NEZ)
        val first=initial[0] as BuilderInstruction21t
        val reg=first.registerA;val target=first.target
        val nil=initial.indices.first { val i=initial[it];i.opcode==Opcode.CONST_4 && (i as OneRegisterInstruction).registerA==1 && (i as NarrowLiteralInstruction).narrowLiteral==0 }
        method.removeInstruction(nil)
        val call=method.implementation!!.instructions.indices.single {
            (method.implementation!!.instructions[it] as? ReferenceInstruction)?.reference.toString()=="Landroid/os/Handler;->removeCallbacksAndMessages(Ljava/lang/Object;)V"
        }
        require(call>0 && method.implementation!!.instructions[call-1].opcode==Opcode.IGET_OBJECT)
        method.removeInstructions(call-1,2)
        method.replaceInstruction(0,"iget-object v0, p0, $owner->v:Landroid/os/Handler;")
        method.addInstructions(1,"""
            const/4 v1, 0x0
            invoke-virtual {v0, v1}, Landroid/os/Handler;->removeCallbacksAndMessages(Ljava/lang/Object;)V
        """.trimIndent())
        method.addInstruction(3,BuilderInstruction21t(Opcode.IF_NEZ,reg,target))
    }
    fun animation(method: MutableMethod) {
        val owner=method.definingClass
        fun ref(i: Int)=(method.implementation!!.instructions[i] as? ReferenceInstruction)?.reference.toString()
        val cancel=method.implementation!!.instructions.indices.single {ref(it)=="Landroid/animation/ValueAnimator;->cancel()V"}
        require(cancel>=2 && method.implementation!!.instructions[cancel-2].opcode==Opcode.IGET_OBJECT)
        method.removeInstructions(cancel-2,3)
        val targetWrite=method.implementation!!.instructions.indices.single { method.implementation!!.instructions[it].opcode==Opcode.IPUT && ref(it)=="$owner->u:I" }
        method.removeInstruction(targetWrite)
        val current=method.implementation!!.instructions.indices.first {method.implementation!!.instructions[it].opcode==Opcode.IGET && ref(it)=="$owner->t:I"}
        // Replace the anchor itself so every existing incoming label enters the new guard.
        method.replaceInstruction(current,"iget-boolean v1, p0, $owner->q:Z")
        method.addInstructions(current+1,"""
            if-eqz v1, :prepare
            iget-object v1, p0, $owner->v:Landroid/animation/ValueAnimator;
            if-eqz v1, :prepare
            iget v1, p0, $owner->u:I
            if-ne v0, v1, :prepare
            return-void
            :prepare
            iget-object v1, p0, $owner->v:Landroid/animation/ValueAnimator;
            if-eqz v1, :cancelled
            invoke-virtual {v1}, Landroid/animation/ValueAnimator;->cancel()V
            :cancelled
            iput v0, p0, $owner->u:I
            iget v1, p0, $owner->t:I
        """.trimIndent())
    }
    fun singleSnapshot(method: MutableMethod) {
        val instructions = method.implementation!!.instructions
        val gets = instructions.indices.filter {
            val r=(instructions[it] as? ReferenceInstruction)?.reference as? MethodReference
            r!=null && r.name=="get" && r.parameterTypes.isEmpty() && r.returnType=="Ljava/lang/Object;" && r.definingClass in setOf("Ljava/lang/ref/Reference;","Ljava/lang/ref/WeakReference;")
        }
        require(gets.size == 2) { "Expected exactly two original listener lookups" }
        val first=gets[0]; val second=gets[1]
        require(first>0 && second>0 && second+1<instructions.size)
        require(instructions[first-1].opcode==Opcode.IGET_OBJECT && instructions[second-1].opcode==Opcode.IGET_OBJECT)
        require((instructions[first-1] as ReferenceInstruction).reference == (instructions[second-1] as ReferenceInstruction).reference)
        require(instructions[second+1].opcode==Opcode.MOVE_RESULT_OBJECT)
        method.removeInstructions(second-1,3)
    }
}
