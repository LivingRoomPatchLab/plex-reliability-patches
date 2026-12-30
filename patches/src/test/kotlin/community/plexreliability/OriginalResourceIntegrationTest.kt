package community.plexreliability

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.collect
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.io.File
import java.nio.file.Files
import java.security.MessageDigest
import java.util.zip.ZipFile

/** Optional local original-input acceptance. No app input is distributed or uploaded to CI. */
class OriginalResourceIntegrationTest {
 @Test fun `reviewed resource edits compose on a real original without changing the input`() {
  val path=System.getenv("PLEX_ORIGINAL_APK")
  val evidence=System.getenv("PLEX_PRIVATE_EVIDENCE")
  assumeTrue(!path.isNullOrBlank() && !evidence.isNullOrBlank(),"Private original-input acceptance is a separate local gate")
  val apk=File(path!!)
  val before=HbcEdits.sha256(apk.readBytes())
  val temporary=Files.createTempDirectory(File(evidence!!).toPath(),"sdk-resource-").toFile()
  val original=ZipFile(apk).use{z->z.getInputStream(z.getEntry("assets/index.android.bundle")).readBytes()}
  val verification=app.morphe.patcher.patch.patch {
   dependsOn(modernAdsPatch,modernSponsoredPatch,modernPlayerPatch)
   execute {
    val changed=app.morphe.patcher.patch.resourceFile("assets/index.android.bundle").readBytes()
    assertEquals(original.size,changed.size)
    val changedBytes=original.indices.count{original[it]!=changed[it]}
    assertTrue(changedBytes in 21..200,"Expected bounded function-entry/fallback edits and the ordinary format footer")
    assertArrayEquals(MessageDigest.getInstance("SHA-1").digest(changed.copyOf(changed.size-20)),changed.copyOfRange(changed.size-20,changed.size))
    File(temporary,"resource-acceptance.txt").writeText("Three patches applied; changed bytes=$changedBytes; footer valid; input unchanged. Not install/playback acceptance.")
   }
  }
  Patcher(PatcherConfig(apk,temporary,validate=true)).use { patcher ->
   patcher += setOf(verification)
   val results=runBlocking {val r=mutableListOf<app.morphe.patcher.patch.PatchResult>();patcher().collect{r.add(it)};r}
   assertEquals(1,results.size)
   results.forEach{assertNull(it.exception,it.exception?.stackTraceToString())}
  }
  assertEquals(before,HbcEdits.sha256(apk.readBytes()))
 }
}
