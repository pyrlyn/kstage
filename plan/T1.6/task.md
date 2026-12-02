---
status: todo
priority: P0
complexity: 3
readiness: 0%
agent:
---

# T1.6. kstage-gradle-plugin: stories source set and tasks

Adopting KStage should take one plugin line. This task writes the Gradle plugin that wires everything from T1.2–T1.5 into a user's project.

- Plugin id `pyrlyn.kstage` with a `kstage { }` extension.
- Creates the stories source set (`commonStories` by default) that depends on the project's common code and on `kstage-runtime`, and keeps it out of the project's release artifacts.
- Applies KSP with the KStage processor to that source set.
- Tasks: `kstageIndex` writes the index; `kstageRun` starts the desktop app against the project (the app itself is T1.8; until then the task runs a minimal host window).
- Works with the Gradle configuration cache.

Done when a project that applies only the plugin and adds one stories file gets an index from `kstageIndex`, and its release artifacts contain no story classes.

Needs T1.5.

Check: Gradle TestKit tests apply the plugin to a fixture project, run `kstageIndex` twice with the configuration cache, and inspect the release jar.
