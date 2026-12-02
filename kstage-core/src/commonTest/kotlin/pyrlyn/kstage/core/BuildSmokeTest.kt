package pyrlyn.kstage.core

import kotlin.test.Test
import kotlin.test.assertEquals

// Proves that every target compiles and runs tests before the module has code. T1.2 replaces it
// with the model's own tests.
class BuildSmokeTest {
    @Test
    fun runsOnThisTarget() {
        assertEquals(4, listOf(1, 3).sum())
    }
}
