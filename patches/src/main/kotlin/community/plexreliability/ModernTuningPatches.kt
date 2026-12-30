package community.plexreliability

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.*

// Modified time-only adaptation of hartmanfrost/plex-seek-patches v1.0.0. See NOTICE/licenses/.
private data class BufferTarget(val owner:String,val name:String,val parameter:String,val digest:String)
private val bufferTargets=mapOf(
 "2026.23.1" to listOf(
  BufferTarget("LAh/Y;","a","LD2/a0;","b2776cd269c754388fa271790f4e418c8a3532d1a6eae86917790531056966be"),
  BufferTarget("Leh/n;","a","LD2/a0;","5abd6d304345521a0454f4782dd4646ce1b43cbadb110d643b50b74a6480600a")),
 "2026.24.1" to listOf(
  BufferTarget("Lm15;","j","Llj3;","f446fdd1c90bf93d03d7402c4b50adcafbe1ab4ae42ffd4e22bf96a7014402a0"),
  BufferTarget("Ln15;","j","Llj3;","cb66721e709d875383945368216f1a329ea33177ca17120ff705e61c97b70e77"))
)

val modernBufferingPatch=patch(
 name="Plex modern - buffering time thresholds",
 description="Separately controls reviewed startup and rebuffer time thresholds in both player load controls. No RAM target, demux-cache, transfer-buffer, back-buffer or native-library changes. Shorter thresholds may increase stalls, especially over Wi-Fi; not a proven speed gain. Experimental and off by default.",
 default=false
) {
 compatibleWith(*modernCompatibilities.toTypedArray())
 dependsOn(modernInputGuard)
 val startBufferMs by intSliderOption(key="startBufferMs",min=500,max=2500,step=500,default=2000,
  title="Startup buffer time (milliseconds)",description="Stock2500; lower time can start sooner but tolerate less network variation.")
 val rebufferMs by intSliderOption(key="rebufferMs",min=1000,max=5000,step=500,default=4000,
  title="Rebuffer recovery time (milliseconds)",description="Stock5000; must be at least startup time. Lower values can stall more frequently.")
 execute {
  val start=startBufferMs!!;val resume=rebufferMs!!
  require(resume>=start){"Rebuffer time must be at least startup time"}
  val contracts=bufferTargets.getValue(packageMetadata.versionName)
  val methods=contracts.map{Fingerprint(definingClass=it.owner,name=it.name,returnType="Z",parameters=listOf(it.parameter)).match().method}
  // Check both original methods before either is edited.
  methods.zip(contracts).forEach{(method,contract)->require(ModernContracts.digest(method)==contract.digest){"Unreviewed or already modified buffering target: ${method.definingClass}->${method.name}"}}
  methods.zip(contracts).forEach{(method,contract)->ModernBufferTransforms.apply(method,contract.digest,start,resume)}
 }
}
