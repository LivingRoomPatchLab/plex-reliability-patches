package community.plexreliability
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
class GuardTest {
 @Test fun `unknown implementation is refused before mutation`() {
   val m=ListenerTest.fixtureListener()
   assertThrows(IllegalArgumentException::class.java) { Contracts.check(m, "unreviewed") }
   assertEquals(2,ListenerTest.gets(m))
 }
}
