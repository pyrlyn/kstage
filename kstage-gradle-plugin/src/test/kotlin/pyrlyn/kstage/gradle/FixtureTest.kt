package pyrlyn.kstage.gradle

import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.io.TempDir
import java.io.File

/** A project that applies the plugin, in a directory of its own, and what the tests do with it. */
abstract class FixtureTest {
    @TempDir
    lateinit var project: File

    protected fun file(
        path: String,
        text: String,
    ) {
        project.resolve(path).apply { parentFile.mkdirs() }.writeText(text.trimIndent() + "\n")
    }

    protected fun runner(vararg arguments: String): GradleRunner =
        GradleRunner
            .create()
            .withProjectDir(project)
            .withPluginClasspath()
            .withArguments(*arguments, "--configuration-cache", "--stacktrace")

    protected fun settings() {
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

    /**
     * A project as a user writes it: one component, one stories file, and the plugin.
     *
     * @param composePlugin false for a project that takes Compose as libraries alone.
     */
    protected fun projectWithStories(composePlugin: Boolean = true) {
        settings()
        file(
            "build.gradle.kts",
            """
            plugins {
                id("org.jetbrains.kotlin.multiplatform")
                id("org.jetbrains.kotlin.plugin.compose")
                ${if (composePlugin) """id("org.jetbrains.compose")""" else ""}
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

    protected fun BuildResult.outcome(task: String): TaskOutcome? = task(":$task")?.outcome
}
