package community.plexreliability
import app.morphe.patcher.patch.*

/** Exact original 2026.24.1 code only. Shared dependency runs once before component edits. */
internal val modernCompatibility=Compatibility(
 packageName="com.plexapp.android",name="Plex",formFactor=FormFactor.MOBILE,
 signatures=setOf("822cd1246884be960e0f2667eb8afc5f7df08920363c2f16742933bfeb5717c6"),apkFileType=ApkFileType.APKM,
 targets=listOf(AppTarget(version="2026.24.1",versionCodes=mapOf(SupportedAbi.ARM64_V8A to 971050679),
 isExperimental=true,minSdk=32,description="Exact reviewed modern ARM64 base code. Complete original bundle/native splits required; not legacy Shield Android11."))
)
private val modernInputGuard=patch {
 execute {
  require(packageMetadata.packageName=="com.plexapp.android" && packageMetadata.versionName=="2026.24.1" && packageMetadata.versionCode=="971050679") { "Only reviewed original modern Plex 2026.24.1/971050679 is supported" }
  val expected=mapOf(
        "classes.dex" to "a612b91f61dd740452efa8397031c23c42ef1bf5fedf2941d0f2b2f17d0d8659",
        "classes2.dex" to "028c10d41a7cc325df303dc9fe951e4745cab4316d1ca6c2018d63b99840da5a",
        "classes3.dex" to "a57d8672b821e23f03947ea87431b3d183c259d47d3d959584bfed83d588eaff",
        "classes4.dex" to "1ba395c63d9ac9666fb0b1f99e16d4660ab321ab41ae72795c6673f300c1312a",
   "assets/index.android.bundle" to "0ac9e18a26c86e06a9a3c50506ab88e5dd425f784f8b9f4775b63a7d83ef916e"
  )
  expected.forEach { (path,digest) -> require(HbcEdits.sha256(resourceFile(path).readBytes())==digest) { "Unreviewed or already modified original code: $path" } }
 }
}
val modernAdsPatch=patch(name="Plex modern - client ad-request suppression",description="Suppresses reviewed client ad-request and pause-ad functions. Does not remove server-inserted live ads; live startup/free-service behavior needs acceptance. Off by default.",default=false) {
 compatibleWith(modernCompatibility);dependsOn(modernInputGuard)
 execute {
  val file=resourceFile("assets/index.android.bundle");val input=file.readBytes()
  val output=HbcEdits.edit(input, intArrayOf(7893772,8158336,8402905), intArrayOf(152,69,152), arrayOf("2ee0b16ec022d42f8b60a945ab23d501f7ccaba5979c1f88155dd430ef206879","03b9d668ffb4562e5e8c9553ee34502f90297430f7f2697cffc45cce0b02c085","30e43ed25ce3e983459ce7ab418826e25e4eef976fd74541b5a70b55ffd558c9"), arrayOf(byteArrayOf(0x93.toByte(),0,118,0),byteArrayOf(0x96.toByte(),0,118,0),byteArrayOf(0x93.toByte(),0,118,0)))
  file.writeBytes(output)
 }
}
val modernSponsoredPatch=patch(name="Plex modern - promoted-card cleanup",description="Hides two reviewed promoted availability-card components without changing ordinary watch availability. Bounded sponsored-feed filtering is separately verified before inclusion. Off by default.",default=false) {
 compatibleWith(modernCompatibility);dependsOn(modernInputGuard)
 execute {
  val file=resourceFile("assets/index.android.bundle");val input=file.readBytes()
  val output=HbcEdits.edit(input, intArrayOf(11508404,11511542), intArrayOf(2040,1699), arrayOf("db80a8e0aa8eee94b0326598c431d169758d88c8a31f73823b05974b5cff7fdf","a3650ab03dc4283599573d713d4d7ddca276f03556bb719a7bb18807e04a7402"), arrayOf(byteArrayOf(0x94.toByte(),0,118,0),byteArrayOf(0x94.toByte(),0,118,0)))
  file.writeBytes(output)
 }
}
val modernPlayerPatch=patch(name="Plex modern - prefer new player on Automatic",description="Changes only three reviewed Automatic-player fallback sites. Explicit Off/prior kill decisions remain; remote feature configuration is not blocked. Codec/HDR/audio/live acceptance required. Off by default.",default=false) {
 compatibleWith(modernCompatibility);dependsOn(modernInputGuard)
 execute {
  val file=resourceFile("assets/index.android.bundle");val input=file.readBytes()
  val output=HbcEdits.edit(input, intArrayOf(8198542,8198799,8199100), intArrayOf(6,6,6), arrayOf("f2b9c47dd4825f4ce62ab2d23456d832feb07a7a13c41adb59b6b10fb715b4c5","016a7a9f14f34f8100613aa7fd1f55710eeea80851c0bd10fe2e5f7745381bff","016a7a9f14f34f8100613aa7fd1f55710eeea80851c0bd10fe2e5f7745381bff"), arrayOf(byteArrayOf(0x95.toByte(),2,0x95.toByte(),2,0x95.toByte(),2),byteArrayOf(0x95.toByte(),3,0x95.toByte(),3,0x95.toByte(),3),byteArrayOf(0x95.toByte(),3,0x95.toByte(),3,0x95.toByte(),3)))
  file.writeBytes(output)
 }
}
