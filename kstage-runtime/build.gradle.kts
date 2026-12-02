// What a story is made of at run time: the DSL that declares one and the state of its args.
plugins {
    id("kstage.compose-library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":kstage-core"))
            api(libs.compose.runtime)
            // Colour and alignment args are Compose UI types.
            api(libs.compose.ui)
        }
        // Compose UI tests run on the desktop toolkit, headless.
        jvmTest.dependencies {
            implementation(libs.compose.ui.test)
            implementation(libs.compose.foundation)
        }
    }
}
