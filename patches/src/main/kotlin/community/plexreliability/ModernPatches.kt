package community.plexreliability
import app.morphe.patcher.patch.*

// Modified adaptation: semicoloncolonel/tv-stream-patches v1.3.2 and hartmanfrost/plex-seek-patches v1.0.0.
// GPLv3 and upstream notices: see NOTICE and licenses/.
// Original-version contracts and replacement edits, not original Plex implementations.
internal val modernCompatibilities:List<Compatibility> = listOf(FormFactor.MOBILE,FormFactor.TV).map { form ->
 Compatibility(packageName="com.plexapp.android",name="Plex",formFactor=form,
  signatures=setOf("822cd1246884be960e0f2667eb8afc5f7df08920363c2f16742933bfeb5717c6"),apkFileType=ApkFileType.APKM,
  targets=listOfNotNull(
   AppTarget(version="2026.23.1",versionCodes=mapOf(SupportedAbi.ARM64_V8A to 971050610),isExperimental=true,minSdk=24,description="Reviewed original modern ARM64 code; complete native bundle required. Device acceptance pending."),
   if(form==FormFactor.MOBILE) AppTarget(version="2026.24.1",versionCodes=mapOf(SupportedAbi.ARM64_V8A to 971050679),isExperimental=true,minSdk=32,description="Reviewed modern phone ARM64 code; complete native bundle required. Not Android11.") else null))
}
private val expectedOriginalCode:Map<String,Map<String,String>> = mapOf(
 "2026.23.1" to mapOf("classes.dex" to "11f3ad4c4fe115dacefbb981890c00dc35dadb32012abda5305a54c540b79d73","classes2.dex" to "ddf18f07be8b0efa704e4221ea9e649f9ecc776a4582ca83d1d55134734d9ba2","classes3.dex" to "c58a2e65ab6589e3e620f06c5b264c7aa4de2ee5fd07bd49b4bb446cc0f8f792","classes4.dex" to "b0379bc53c9adea7b00eb32a25a63a6c0c2391d789c48f4a800b05bd6d236644","assets/index.android.bundle" to "6c6fccc4441aee88f9aeab903eb8c82a55bc1cb999dd794a0ba50b187d705521"),
 "2026.24.1" to mapOf("classes.dex" to "a612b91f61dd740452efa8397031c23c42ef1bf5fedf2941d0f2b2f17d0d8659","classes2.dex" to "028c10d41a7cc325df303dc9fe951e4745cab4316d1ca6c2018d63b99840da5a","classes3.dex" to "a57d8672b821e23f03947ea87431b3d183c259d47d3d959584bfed83d588eaff","classes4.dex" to "1ba395c63d9ac9666fb0b1f99e16d4660ab321ab41ae72795c6673f300c1312a","assets/index.android.bundle" to "0ac9e18a26c86e06a9a3c50506ab88e5dd425f784f8b9f4775b63a7d83ef916e"),
 )
internal val modernInputGuard=patch {
 execute {
  val code=when(packageMetadata.versionName){"2026.23.1"->"971050610";"2026.24.1"->"971050679";else->error("Unreviewed modern Plex version")}
  require(packageMetadata.packageName=="com.plexapp.android" && packageMetadata.versionCode==code){"Unsupported original package/build"}
  expectedOriginalCode.getValue(packageMetadata.versionName).forEach{(path,digest)->
   require(HbcEdits.sha256(resourceFile(path).readBytes())==digest){"Unreviewed or already modified original code: $path"}
  }
 }
}
private data class ResourceEdit(val at:Int,val length:Int,val digest:String,val replacement:ByteArray)
private val resourceProfiles:Map<String,Map<String,List<ResourceEdit>>> = mapOf(
 "2026.23.1" to mapOf(
  "ads" to listOf(ResourceEdit(8339087,155,"1d2654a98b4f9fc32c231810e3fd936fe5ca30e3de60bb56af2923066453c0a8",byteArrayOf(118,0,92,0)),ResourceEdit(8467481,155,"27634613a7d02f8042ec418622965a323de5bf5db3f0a2d15753446976085c6d",byteArrayOf(118,0,92,0)),ResourceEdit(8542240,71,"6ec84926928be8d9684e019ce84b6086c55cebce8c3d13015938a295c50d63b1",byteArrayOf(121,0,92,0))),
  "sponsored" to listOf(ResourceEdit(13382782,2025,"24838fc2e25fe45b9f488815cbd64e32052647d85bb4be42d56630c8c3f06999",byteArrayOf(119,0,92,0)),ResourceEdit(13385545,1628,"1e3ebc1d19525ea782b68ee6807398b974584aac077c62dd43a4854bef575e8e",byteArrayOf(119,0,92,0))),
  "player" to listOf(ResourceEdit(7526940,6,"b9defa5bcdbaed5b6c90aa58727aa313111481a6b36698d8de583c07f4c3f348",byteArrayOf(120,0,120,0,120,0))),
 ),
 "2026.24.1" to mapOf(
  "ads" to listOf(ResourceEdit(7893772,152,"2ee0b16ec022d42f8b60a945ab23d501f7ccaba5979c1f88155dd430ef206879",byteArrayOf(0x93.toByte(),0,118,0)),ResourceEdit(8158336,69,"03b9d668ffb4562e5e8c9553ee34502f90297430f7f2697cffc45cce0b02c085",byteArrayOf(0x96.toByte(),0,118,0)),ResourceEdit(8402905,152,"30e43ed25ce3e983459ce7ab418826e25e4eef976fd74541b5a70b55ffd558c9",byteArrayOf(0x93.toByte(),0,118,0))),
  "sponsored" to listOf(ResourceEdit(11508404,2040,"db80a8e0aa8eee94b0326598c431d169758d88c8a31f73823b05974b5cff7fdf",byteArrayOf(0x94.toByte(),0,118,0)),ResourceEdit(11511542,1699,"a3650ab03dc4283599573d713d4d7ddca276f03556bb719a7bb18807e04a7402",byteArrayOf(0x94.toByte(),0,118,0))),
  "player" to listOf(ResourceEdit(8198542,6,"f2b9c47dd4825f4ce62ab2d23456d832feb07a7a13c41adb59b6b10fb715b4c5",byteArrayOf(0x95.toByte(),2,0x95.toByte(),2,0x95.toByte(),2)),ResourceEdit(8198799,6,"016a7a9f14f34f8100613aa7fd1f55710eeea80851c0bd10fe2e5f7745381bff",byteArrayOf(0x95.toByte(),3,0x95.toByte(),3,0x95.toByte(),3)),ResourceEdit(8199100,6,"016a7a9f14f34f8100613aa7fd1f55710eeea80851c0bd10fe2e5f7745381bff",byteArrayOf(0x95.toByte(),3,0x95.toByte(),3,0x95.toByte(),3))),
 ),
 )
internal fun applyResourceEdits(kind:String) {
 val edits=resourceProfiles.getValue(packageMetadata.versionName).getValue(kind)
 val file=resourceFile("assets/index.android.bundle")
 file.writeBytes(HbcEdits.edit(file.readBytes(),edits.map{it.at}.toIntArray(),edits.map{it.length}.toIntArray(),edits.map{it.digest}.toTypedArray(),edits.map{it.replacement}.toTypedArray()))
}
val modernAdsPatch=patch(name="Plex modern - client ad-request suppression",description="Suppresses reviewed client ad-request and pause-ad functions. Does not remove server-inserted live ads; live startup/free-service behavior needs acceptance. Off by default.",default=false) {
 compatibleWith(*modernCompatibilities.toTypedArray());dependsOn(modernInputGuard)
 execute {applyResourceEdits("ads")}
}
val modernSponsoredPatch=patch(name="Plex modern - promoted-card cleanup",description="Hides two reviewed promoted availability-card components without changing ordinary watch availability. Component-only cleanup; does not rewrite network response bodies. Off by default.",default=false) {
 compatibleWith(*modernCompatibilities.toTypedArray());dependsOn(modernInputGuard)
 execute {applyResourceEdits("sponsored")}
}
val modernPlayerPatch=patch(name="Plex modern - prefer new player on Automatic",description="Changes reviewed Automatic-player fallback sites. Explicit Off/prior kill decisions remain; remote feature configuration is not blocked. Codec/HDR/audio/live acceptance required. Off by default.",default=false) {
 compatibleWith(*modernCompatibilities.toTypedArray());dependsOn(modernInputGuard)
 execute {applyResourceEdits("player")}
}
