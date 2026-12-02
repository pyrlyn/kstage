package pyrlyn.kstage.gradle

import org.gradle.testkit.runner.TaskOutcome
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class KStageRunTest : FixtureTest() {
    /**
     * Puts a program that prints its first argument in place of the catalog, so that a test can
     * let the plain run go through: the catalog would open a window and wait for it to close.
     */
    private fun aPlainRunThatOnlyPrints() {
        file(
            "src/jvmStories/kotlin/acme/Opened.kt",
            """
            package acme

            fun main(arguments: Array<String>) {
                println("opened " + arguments.first())
            }
            """,
        )
        project.resolve("build.gradle.kts").appendText(
            """
            tasks.named<JavaExec>("kstageRunPlain") { mainClass.set("acme.OpenedKt") }
            """.trimIndent(),
        )
    }

    /** A directory that reads as a JetBrains Runtime. Nothing here starts it. */
    private fun aJetBrainsRuntime(): String {
        file("jbr/release", "JAVA_VERSION=\"21.0.10\"\nIMPLEMENTOR=\"JetBrains s.r.o.\"")
        file("jbr/bin/java", "")
        return "-Pcompose.reload.jbr.binary=" + project.resolve("jbr/bin/java").path
    }

    @Test
    fun withAJetBrainsRuntimeTheStoriesRunUnderHotReload() {
        projectWithStories()

        val result = runner("kstageRun", "--dry-run", aJetBrainsRuntime()).build()

        assertContains(result.output, ":kstageRunHot SKIPPED")
        // The tasks of Compose Hot Reload that follow the classes of the stories.
        assertContains(result.output, ":hotSnapshotJvmStories SKIPPED")
        assertFalse(":kstageRunPlain" in result.output, result.output)
    }

    @Test
    fun withoutAJetBrainsRuntimeTheStoriesRunPlainAndTheRunSaysWhy() {
        projectWithStories()
        aPlainRunThatOnlyPrints()

        repeat(2) { run ->
            val result = runner("kstageRun", *NO_RUNTIME).build()

            // The second run takes the choice from the configuration cache and must still say it.
            if (run == 1) assertContains(result.output, "Reusing configuration cache.")
            assertEquals(TaskOutcome.SUCCESS, result.outcome("kstageRunPlain"))
            assertNull(result.task(":kstageRunHot"))
            assertContains(result.output, "KStage: no hot reload in this run: no JetBrains Runtime to run on")
            assertContains(result.output, "opened kstage.generated.KStageRegistry")
        }
    }

    @Test
    fun hotReloadTurnedOffRunsTheStoriesPlainWithoutAWord() {
        projectWithStories()
        aPlainRunThatOnlyPrints()

        val result = runner("kstageRun", "-Pkstage.hotReload=false", aJetBrainsRuntime()).build()

        assertEquals(TaskOutcome.SUCCESS, result.outcome("kstageRunPlain"))
        assertContains(result.output, "opened kstage.generated.KStageRegistry")
        assertFalse("no hot reload" in result.output, result.output)
    }

    @Test
    fun aProjectWithoutTheComposePluginRunsItsStoriesPlain() {
        projectWithStories(composePlugin = false)
        aPlainRunThatOnlyPrints()

        val result = runner("kstageRun").build()

        assertEquals(TaskOutcome.SUCCESS, result.outcome("kstageRunPlain"))
        assertContains(result.output, "KStage: no hot reload in this run: the Compose Hot Reload plugin is not applied")
    }

    private companion object {
        // Neither a download by Gradle nor one by the plugin: the machine has what it has.
        val NO_RUNTIME =
            arrayOf(
                "-Pcompose.reload.jbr.gradleProvisioningEnabled=false",
                "-Pcompose.reload.jbr.autoProvisioningEnabled=false",
            )
    }
}
