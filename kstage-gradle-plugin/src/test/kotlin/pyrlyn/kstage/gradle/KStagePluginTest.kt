package pyrlyn.kstage.gradle

import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.io.TempDir
import pyrlyn.kstage.core.ArgSpec
import pyrlyn.kstage.core.ArgType
import pyrlyn.kstage.core.StoryEntry
import pyrlyn.kstage.core.StoryIndex
import pyrlyn.kstage.core.TitlePath
import java.io.File
import java.util.zip.ZipFile
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class KStagePluginTest {
    @TempDir
    lateinit var project: File

    private fun file(
        path: String,
        text: String,
    ) {
        project.resolve(path).apply { parentFile.mkdirs() }.writeText(text.trimIndent() + "\n")
    }

    private fun runner(vararg arguments: String): GradleRunner =
        GradleRunner
            .create()
            .withProjectDir(project)
            .withPluginClasspath()
            .withArguments(*arguments, "--configuration-cache", "--stacktrace")

    private fun settings() {
        val repository = File(System.getProperty("kstage.testRepository")).toURI()
        file(
            "settings.gradle.kts",
            """
            dependencyResolutionManagement {
                repositories {
                    maven("$repository")
                    mavenCentral()
                    google()
                }
            }
            rootProject.name = "fixture"
            """,
        )
        file("gradle.properties", "org.gradle.jvmargs=-Xmx2g")
    }

    /** A project as a user writes it: one component, one stories file, and the plugin. */
    private fun projectWithStories() {
        settings()
        file(
            "build.gradle.kts",
            """
            plugins {
                id("org.jetbrains.kotlin.multiplatform")
                id("org.jetbrains.kotlin.plugin.compose")
                id("org.jetbrains.compose")
                id("pyrlyn.kstage")
            }

            kotlin {
                jvm()
                sourceSets {
                    commonMain.dependencies {
                        implementation("org.jetbrains.compose.foundation:foundation:${System.getProperty("kstage.composeVersion")}")
                    }
                }
            }
            """,
        )
        file(
            "src/commonMain/kotlin/acme/Badge.kt",
            """
            package acme

            import androidx.compose.foundation.text.BasicText
            import androidx.compose.runtime.Composable

            @Composable
            fun Badge(label: String, count: Int) {
                BasicText(label + " " + count)
            }

            internal fun onlyForThisModule() = "seen"
            """,
        )
        file(
            "src/commonStories/kotlin/acme/BadgeStories.kt",
            """
            package acme

            import pyrlyn.kstage.annotations.KStageStories
            import pyrlyn.kstage.runtime.Meta

            @KStageStories(title = "Acme/Badge", tags = ["ds"])
            object BadgeStories : Meta() {
                val Default by story {
                    val label by arg(onlyForThisModule())
                    val count by arg(3)
                    Badge(label, count)
                }
            }
            """,
        )
    }

    @Test
    fun theIndexIsWrittenOnceAndTheSecondRunReusesTheConfiguration() {
        projectWithStories()

        val first = runner("kstageIndex").build()

        assertEquals(TaskOutcome.SUCCESS, first.outcome("kstageIndex"))
        assertEquals(
            listOf(
                StoryEntry(
                    TitlePath.parse("Acme/Badge"),
                    "Default",
                    tags = listOf("ds"),
                    args = listOf(ArgSpec("label", ArgType.Text), ArgSpec("count", ArgType.Integer)),
                ),
            ),
            StoryIndex.decode(project.resolve("build/kstage/index.json").readText()).stories,
        )

        val second = runner("kstageIndex").build()

        assertContains(second.output, "Reusing configuration cache.")
        assertEquals(TaskOutcome.UP_TO_DATE, second.outcome("kstageIndex"))
    }

    @Test
    fun theArtifactOfTheProjectHasNoStories() {
        projectWithStories()

        runner("jvmJar").build()

        val jar =
            project
                .resolve("build/libs")
                .listFiles()
                .orEmpty()
                .single { it.name.endsWith(".jar") }
        val entries =
            ZipFile(jar).use { zip ->
                zip
                    .entries()
                    .asSequence()
                    .map { it.name }
                    .toList()
            }
        assertContains(entries, "acme/BadgeKt.class")
        assertTrue(entries.none { "Stories" in it || "kstage" in it.lowercase() }, entries.toString())
    }

    @Test
    fun theRegistryAndTheIndexFileCanBeNamed() {
        projectWithStories()
        project.resolve("build.gradle.kts").appendText(
            """
            kstage {
                registry.set("acme.catalog.AcmeStories")
                indexFile.set(layout.buildDirectory.file("stories.json"))
            }
            """.trimIndent(),
        )

        runner("kstageIndex").build()

        assertEquals(1, StoryIndex.decode(project.resolve("build/stories.json").readText()).stories.size)
        assertTrue(project.resolve("build/generated/ksp/jvm/jvmStories/kotlin/acme/catalog/AcmeStories.kt").isFile)
    }

    @Test
    fun theProjectKeepsTheDefaultHierarchyAndTheStoriesGetOne() {
        projectWithStories()
        file("gradle.properties", "kotlin.native.ignoreDisabledTargets=true")
        project.resolve("build.gradle.kts").appendText(
            """
            kotlin {
                iosArm64()
                iosSimulatorArm64()
            }

            tasks.register("sourceSets") {
                val names = kotlin.sourceSets.names.sorted()
                doLast { println("source sets: " + names) }
            }
            """.trimIndent(),
        )

        val result = runner("sourceSets").build()

        val names =
            result.output
                .lineSequence()
                .single { it.startsWith("source sets: ") }
                .removePrefix("source sets: [")
                .removeSuffix("]")
                .split(", ")
        assertTrue(names.containsAll(listOf("commonMain", "iosMain", "commonStories", "iosStories", "jvmStories")), names.toString())
        assertFalse("Hierarchy Template Not Applied" in result.output, result.output)
    }

    @Test
    fun aProjectWithoutKotlinMultiplatformIsToldSo() {
        settings()
        file("build.gradle.kts", """plugins { id("pyrlyn.kstage") }""")

        val result = runner("help").buildAndFail()

        assertContains(
            result.output,
            "KStage needs the Kotlin Multiplatform plugin: apply org.jetbrains.kotlin.multiplatform in :.",
        )
    }

    private fun BuildResult.outcome(task: String): TaskOutcome? = task(":$task")?.outcome
}
