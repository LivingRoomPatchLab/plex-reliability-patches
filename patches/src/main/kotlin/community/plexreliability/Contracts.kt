package community.plexreliability
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.instruction.formats.ArrayPayload
import java.security.MessageDigest

internal object Contracts {
 fun digest(method: Method): String {
   val impl=requireNotNull(method.implementation)
   require(impl.tryBlocks.isEmpty()) { "Exception-table methods are not reviewed" }
   val out=StringBuilder().append(method.definingClass).append("|").append(method.name).append("|")
       .append(method.parameterTypes.joinToString(",")).append("|").append(method.returnType)
       .append("|").append(method.accessFlags).append("|").append(impl.registerCount)
   for(i in impl.instructions) {
     out.append("\n").append(i.opcode.name)
     when(i) {
       is FiveRegisterInstruction -> out.append(":r=").append(listOf(i.registerCount,i.registerC,i.registerD,i.registerE,i.registerF,i.registerG).joinToString(","))
       is RegisterRangeInstruction -> out.append(":range=").append(i.startRegister).append(",").append(i.registerCount)
       is ThreeRegisterInstruction -> out.append(":r=").append(listOf(i.registerA,i.registerB,i.registerC).joinToString(","))
       is TwoRegisterInstruction -> out.append(":r=").append(i.registerA).append(",").append(i.registerB)
       is OneRegisterInstruction -> out.append(":r=").append(i.registerA)
     }
     if(i is ReferenceInstruction)out.append(":ref=").append(i.reference.toString())
     if(i is WideLiteralInstruction)out.append(":lit=").append(i.wideLiteral)
     if(i is OffsetInstruction)out.append(":off=").append(i.codeOffset)
     require(i !is SwitchPayload && i !is ArrayPayload) { "Payload instructions are not reviewed" }
   }
   return MessageDigest.getInstance("SHA-256").digest(out.toString().toByteArray(Charsets.UTF_8)).joinToString(""){"%02x".format(it)}
 }
 fun check(method: MutableMethod,expected:String) {
   require(expected.matches(Regex("[0-9a-f]{64}")) && digest(method)==expected) {
     "Unreviewed or already modified method;refusing blind application: ${method.definingClass}->${method.name}"
   }
 }
}
