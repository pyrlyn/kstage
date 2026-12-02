pluginManagement {
    includeBuild("build-logic")
    repositories {
        gradlePluginPortal()
        mavenCentral()
        google()
    }
    // Shared builds live in the workspace's packages/. Every ancestor is searched, so the build works
    // from the main checkout and from a worktree nested deeper (e.g. .rtok/worktrees/); an env variable
    // points elsewhere (CI checks out pyrlyn/packages and sets it). Defined here because
    // pluginManagement cannot see the rest of the script.
    fun sharedBuild(name: String, env: String): String =
        System.getenv(env)?.let { settingsDir.resolve(it).path }
            ?: generateSequence(settingsDir.parentFile) { it.parentFile }
                .map { it.resolve("packages/$name") }
                .firstOrNull { it.isDirectory }
                ?.path
            ?: error("packages/$name not found above $settingsDir; set $env")

    // Shared build settings (repositories, ktlint, detekt).
    val sharedSettings = sharedBuild("shared-settings", "SHARED_SETTINGS_DIR")
    includeBuild(sharedSettings)
    includeBuild("$sharedSettings/settings-plugin")
}

plugins {
    id("shared.settings")
}

rootProject.name = "kstage"

// Modules are named kstage-<role>.
include(":kstage-annotations")
include(":kstage-core")
include(":kstage-desktop")
include(":kstage-gradle-plugin")
include(":kstage-ksp")
include(":kstage-ksp:fixture")
include(":kstage-manager")
include(":kstage-runtime")
