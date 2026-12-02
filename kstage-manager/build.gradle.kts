// The catalog's own UI, in common Compose code: the desktop app hosts it, and the web client will.
plugins {
    id("kstage.compose-library")
    id("org.jetbrains.kotlin.plugin.serialization")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":kstage-runtime"))
            implementation(libs.compose.foundation)
        }
        // Compose UI tests run on the desktop toolkit, headless.
        jvmTest.dependencies {
            implementation(libs.compose.ui.test)
        }
    }
}
