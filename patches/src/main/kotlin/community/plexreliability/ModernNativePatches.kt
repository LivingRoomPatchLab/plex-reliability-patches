package community.plexreliability

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val privacyHelper="Lcommunity/plexreliability/extension/NetworkPrivacy;->filterUrl(Ljava/lang/String;)Ljava/lang/String;"
private val nativePrivacyContracts=mapOf(
 "2026.23.1" to listOf("69fec1f602aa06d966568e1be93c72b8f7071a29b3526274644e4dc5a1e0a222","c53a192b2e71164a489f855708581b3b9be9fcedafa9745ef241b028dfc63ae8","2628c2cc1e77e4cd9f8d32398485569c2c32caf2c854f7bd3d177cf0ba80f3e6"),
 "2026.24.1" to listOf("485824a57ef2bf01f372cb695af348f551826bc3571a6f7875ba3dbe52c8fdfe","7ee6cbc002219428c17fe50c3004491522ed0d979bdc75523cf5d9852b12fd2e","fe1bfc518e04c5e16fbcae36dbe023523280c2faa00fa2c8b7e86787c319d38c")
)

// Shared injection executes once if both privacy and decoder options are selected.
internal val modernAppExtension=patch { extendWith("extensions/privacy.mpe") }

/** Adapted route locations credited in NOTICE; intentionally no global DNS, URLConnection or push hooks. */
val modernPrivacyPatch=patch(
 name="Plex modern - narrow network privacy",
 description="Filters reviewed Plex analytics/measurement and Kochava hosts only on React Native and Nitro request routes. Does not disable SDK initialization or cover every native SDK route. Preserves feature flags, push, authentication and playback endpoints. Failed requests may still trigger app retries; not a proven CPU fix. Off by default.",
 default=false
) {
 compatibleWith(*modernCompatibilities.toTypedArray())
 dependsOn(modernInputGuard,modernAppExtension)
 execute {
  val rn=Fingerprint(definingClass="Lcom/facebook/react/modules/network/NetworkingModule;",name="sendRequest",returnType="V",parameters=listOf("Ljava/lang/String;","Ljava/lang/String;","D","Lcom/facebook/react/bridge/ReadableArray;","Lcom/facebook/react/bridge/ReadableMap;","Ljava/lang/String;","Z","D","Z")).match().method
  val request=Fingerprint(definingClass="Lcom/margelo/nitro/nitrofetch/NitroRequest;",name="<init>").match().method
  val cronet=Fingerprint(definingClass="Lcom/margelo/nitro/nitrofetch/HybridNitroCronet;",name="newUrlRequestBuilder",parameters=listOf("Ljava/lang/String;")).match().method
  val targets=listOf(rn,request,cronet)
  val expected=nativePrivacyContracts.getValue(packageMetadata.versionName)
  // Fixed original digests, not Match.originalMethod (which the SDK re-resolves after mutation).
  targets.zip(expected).forEach{(method,digest)->require(ModernContracts.digest(method)==digest){"Unreviewed or previously modified privacy target: ${method.definingClass}->${method.name}"}}
  val stores=request.implementation!!.instructions.withIndex().filter{(_,i)->
   val f=(i as? ReferenceInstruction)?.reference as? FieldReference
   i.opcode==Opcode.IPUT_OBJECT && f?.definingClass==request.definingClass && f.name=="url" && f.type=="Ljava/lang/String;"
  }
  require(stores.size==1){"Unreviewed Nitro URL store count"}
  val (at,store)=stores.single()
  val register=(store as TwoRegisterInstruction).registerA
  // All targets and the exact insertion site have been checked before any mutation.
  rn.addInstructions(0,"invoke-static/range {p2 .. p2}, $privacyHelper\nmove-result-object p2")
  request.addInstructions(at,"invoke-static/range {v$register .. v$register}, $privacyHelper\nmove-result-object v$register")
  cronet.addInstructions(0,"invoke-static/range {p1 .. p1}, $privacyHelper\nmove-result-object p1")
 }
}
