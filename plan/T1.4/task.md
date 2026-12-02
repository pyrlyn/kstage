---
status: todo
priority: P0
complexity: 3
readiness: 0%
agent:
---

# T1.4. kstage-runtime: story host, decorators and action log

Something has to put a story on screen the same way in the desktop app, in tests and later on agents. This task delivers that host.

- `StoryHost`: a composable that renders one story from a registry by id with its current args.
- The decorator chain: decorators from the meta and the story wrap the story, outermost first, in a fixed order.
- The action log: calls reported by `action(…)` are collected with their name and arguments, capped in size, and observable by a UI.
- A story that throws while composing shows an error in its place and does not take the host down.
- The registry interface that generated code implements (T1.5).

Done when a hand-written registry of two stories renders through `StoryHost` with decorators applied in order, and a failing story leaves the other one usable.

Needs T1.3.

Check: Compose UI tests assert the decorator order, the logged actions and the error placeholder.
