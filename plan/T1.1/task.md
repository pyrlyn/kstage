---
status: todo
priority: P0
complexity: 2
readiness: 0%
agent:
---

# T1.1. Gradle build, version catalog and CI

Nothing can be built yet. This task sets up the Gradle build that every later subtask adds a module to.

- Gradle wrapper, `settings.gradle.kts` and a version catalog with the latest stable Kotlin, Compose Multiplatform, KSP and Gradle, checked against their release pages on the day of the change.
- Reuse the workspace's shared Gradle settings package (`shared-settings`) instead of writing new settings logic; say in the report what it covers and what it does not.
- A convention plugin in `build-logic/` for KStage's multiplatform libraries: targets jvm, wasmJs, android, iosArm64 and iosSimulatorArm64 from the start, so JVM-only APIs cannot creep into common code; warnings as errors; a Kotlin linter.
- Group `pyrlyn.kstage`. Empty `kstage-core` module to prove the plugin works.
- `.gitignore`, and a CI workflow that builds and tests on Linux for jvm, wasmJs and android, and on macOS arm64 for iOS.
- Rows in `toolchain.md` for every program and package added.

Done when a clean checkout builds with one command, locally and in CI.

Check: `./gradlew build` passes locally; the CI run for the pull request is green on both runners.
