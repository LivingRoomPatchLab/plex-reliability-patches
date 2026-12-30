package community.plexreliability

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.FormFactor
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class ModernDefinitionTest {
    @Test fun `three modern resource patches are explicit gated and opt in`() {
        val holder=runCatching { Class.forName("community.plexreliability.ModernPatchesKt") }.getOrNull()
        assertNotNull(holder,"Missing separately gated modern patch definitions")
        for (getter in listOf("getModernAdsPatch","getModernSponsoredPatch","getModernPlayerPatch")) {
            val patch=holder!!.getMethod(getter).invoke(null) as Patch
            assertFalse(patch.default)
            assertTrue(patch.name!!.startsWith("Plex modern - "))
            assertEquals(1,patch.compatibility!!.size)
            val c=patch.compatibility!!.single()
            assertEquals(FormFactor.MOBILE,c.formFactor)
            assertEquals("com.plexapp.android",c.packageName)
            assertEquals(setOf("2026.24.1"),c.targets.map{it.version}.toSet())
            assertTrue(c.targets.all{it.minSdk==32 && it.isExperimental})
        }
    }
}
