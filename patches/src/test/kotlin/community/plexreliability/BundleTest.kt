package community.plexreliability
import app.morphe.patcher.patch.FormFactor
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
class BundleTest {
 @Test fun `bundle exposes exactly four independent opt in patches`() {
  assertEquals(4,allPatches.size)
  assertTrue(allPatches.all{!it.default})
  assertTrue(allPatches.all{p->p.compatibility!!.all{it.formFactor==FormFactor.TV}})
  assertTrue(allPatches.all{p->p.compatibility!!.all{it.packageName=="com.plexapp.android" && it.targets.all{t->t.version=="10.30.8.4222"}}})
 }
}
