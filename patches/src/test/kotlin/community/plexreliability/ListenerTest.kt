package community.plexreliability
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import org.junit.jupiter.api.Assertions.*
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.jupiter.api.Test

class ListenerTest {
    @Test fun `single snapshot eliminates the disappearing-listener second lookup`() {
        val m = fixtureListener()
        assertEquals(2, gets(m))
        Transforms.singleSnapshot(m)
        assertEquals(1, gets(m))
    }
    companion object {
        fun gets(m: MutableMethod) = m.implementation!!.instructions.count {
            (it as? ReferenceInstruction)?.reference.toString().contains("WeakReference;->get()")
        }
        fun fixtureListener(): MutableMethod {
            val m = MutableMethod(ImmutableMethod("Lfixture/Listener;", "dispatch", emptyList(), "Z", 1, emptySet(), emptySet(), ImmutableMethodImplementation(3, emptyList(), emptyList(), emptyList())))
            m.addInstructions(0, """
                iget-object v0, p0, Lfixture/Listener;->listener:Ljava/lang/ref/WeakReference;
                invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :none
                iget-object v0, p0, Lfixture/Listener;->listener:Ljava/lang/ref/WeakReference;
                invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;
                move-result-object v0
                const/4 v0, 0x1
                return v0
                :none
                const/4 v0, 0x0
                return v0
            """.trimIndent())
            return m
        }
    }
}
