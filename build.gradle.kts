// Declared here once, so every module shares one copy of the Kotlin and Android plugins.
plugins {
    id("kstage.kmp-library") apply false
    id("shared.settings.ktlint") apply false
    id("shared.settings.detekt") apply false
}
