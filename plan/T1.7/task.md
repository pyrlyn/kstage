---
status: todo
priority: P0
complexity: 2
readiness: 0%
agent:
---

# T1.7. Sample design system with stories

Every check from here on needs real components to look at. This task adds a sample project that uses KStage the way a user would.

- `samples/design-system`: a small Compose Multiplatform UI kit with a theme, a button, a text field, a card, and a list screen with loading, empty and error states driven by fake data.
- Stories for each of them, written against the public DSL only, covering every control kind and every state variant.
- The sample applies the Gradle plugin from the build, not a published version.

Done when `kstageIndex` on the sample lists all stories and the minimal host renders each one.

Needs T1.4 and T1.6.

Check: a test renders every story of the sample through `StoryHost` and fails on the first one that throws.
