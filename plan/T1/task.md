---
status: todo
priority: P0
complexity: 4
readiness: 0%
agent:
---

# T1. Core and desktop catalog

Every other task builds on the story model, the runtime that hosts a story, and a client to look at it. This task delivers those, so a project can declare stories and browse them on the desktop.

Scope (`research.md` §3.2, §3.3 and §7, phase 0):

- `kstage-core`: the story model (story, meta, args, arg types, tags) and the index schema.
- `kstage-runtime`: the story host, the decorator chain and the action logger.
- `kstage-ksp` and `kstage-gradle-plugin`: discover stories, generate the index and the per-target registry, add the stories source set and a run task.
- `kstage-desktop`: sidebar with navigation, search, groups and tags; state variants such as loading, empty and error; a controls panel for text, boolean, enum, number or range, colour and alignment.
- Canvas mode with a background and a grid.
- Code hot reload on the desktop.
- Render-time telemetry for a property change.

Done when a sample design system can be browsed and its properties edited live in the desktop app, and the telemetry shows a property change rendering in under 100 ms.

Needs a GitHub home before its first pull request; that is an open decision in `plan/README.md`.

Check: run the desktop app against the sample project, change each kind of control, and read the render time from the telemetry.
