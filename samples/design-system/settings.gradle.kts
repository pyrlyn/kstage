// A build of its own that uses KStage the way a project outside this repository would. The only
// difference is where KStage comes from: the repository is included as a build, so the plugin
// and the libraries are built from source instead of downloaded.
pluginManagement {
    includeBuild("../..")
    repositories {
        gradlePluginPortal()
        mavenCentral()
        google()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        google()
    }
    // The sample builds with the versions KStage itself is built with.
    versionCatalogs {
        create("libs") {
            from(files("../../gradle/libs.versions.toml"))
        }
    }
}

// Once more, outside pluginManagement: the first one resolves the plugin, this one the libraries
// the plugin adds (pyrlyn.kstage:kstage-runtime and the others).
includeBuild("../..")

rootProject.name = "design-system"
