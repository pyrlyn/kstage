// The desktop side of KStage: what the Gradle plugin runs on the JVM against a project's stories.
plugins {
    id("kstage.jvm-library")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

dependencies {
    api(project(":kstage-runtime"))
    implementation(project(":kstage-manager"))
    implementation(libs.compose.foundation)
    // The window and its event loop.
    implementation(libs.compose.desktop)

    testImplementation(libs.compose.ui.test)
}

publishJavaLibrary()
