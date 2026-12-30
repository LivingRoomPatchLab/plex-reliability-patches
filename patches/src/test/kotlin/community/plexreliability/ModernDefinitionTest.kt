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
            assertEquals(2,patch.compatibility!!.size)
            val mobile=patch.compatibility!!.single{it.formFactor==FormFactor.MOBILE}
            val tv=patch.compatibility!!.single{it.formFactor==FormFactor.TV}
            assertEquals("com.plexapp.android",mobile.packageName)
            assertEquals(setOf("2026.23.1","2026.24.1"),mobile.targets.map{it.version}.toSet())
            assertEquals(setOf("2026.23.1"),tv.targets.map{it.version}.toSet())
            assertTrue(tv.targets.all{it.minSdk==24 && it.isExperimental})
            assertTrue(mobile.targets.all{it.minSdk==(if(it.version=="2026.23.1")24 else 32) && it.isExperimental})
        }
    }
}
