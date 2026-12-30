package community.plexreliability

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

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

private data class DecoderTarget(val owner:String,val parameters:List<String>,val digest:String)
private val decoderTargets=mapOf(
 "2026.23.1" to DecoderTarget("LX2/q;",listOf("F","Lt2/w;","[Lt2/w;"),"fdf1a73bea8814fde4ef0690c637f7469e04a0e88d7a282702580cac28407dba"),
 "2026.24.1" to DecoderTarget("Lvv3;",listOf("F","Lk72;","[Lk72;"),"1c24705c54cfd40e1128f8bfccfc0c5b59bd7bf84ec9ece437f2d03e6ba4af19")
)

val modernDecoderRatePatch=patch(
 name="Plex modern - decoder operating-rate hint",
 description="Optional codec hint affecting whole playback, not only seeking. Raises only positive known rates below the selected hint; preserves unknown and already-higher rates. No frame skipping or bitstream rewriting. May increase power/heat and may not improve seeking. Experimental and off by default.",
 default=false
) {
 compatibleWith(*modernCompatibilities.toTypedArray())
 dependsOn(modernInputGuard,modernAppExtension)
 val decoderRateHint by intSliderOption(key="decoderRateHint",min=0,max=120,step=30,default=60,
  title="Codec operating-rate hint (fps)",description="Zero preserves the original. Default60 is deliberately below upstream240; this affects whole playback and needs device/thermal acceptance.")
 execute {
  val desired=decoderRateHint!!
  require(desired in 0..120 && desired%30==0){"Unreviewed decoder operating-rate option"}
  val contract=decoderTargets.getValue(packageMetadata.versionName)
  val method=Fingerprint(definingClass=contract.owner,name="V",returnType="F",parameters=contract.parameters).match().method
  require(ModernContracts.digest(method)==contract.digest){"Unreviewed or already modified decoder-rate method"}
  val returns=method.implementation!!.instructions.withIndex().filter{it.value.opcode==Opcode.RETURN}
  require(returns.size==3){"Unreviewed renderer return count"}
  val option=Fingerprint(definingClass="Lcommunity/plexreliability/extension/DecoderRate;",name="desiredRate",returnType="I",parameters=emptyList()).match().method
  option.returnEarly(desired)
  returns.reversed().forEach{(index,instruction)->
   val register=(instruction as OneRegisterInstruction).registerA
   method.addInstructionsAtControlFlowLabel(index,"invoke-static/range {v$register .. v$register}, Lcommunity/plexreliability/extension/DecoderRate;->operatingRate(F)F\nmove-result v$register")
  }
 }
}
