---
status: todo
priority: P1
complexity: 3
readiness: 0%
agent:
---

# T1.11. Hot reload and render-time telemetry

Two promises of the brief are checked here: code changes show without a rebuild where possible, and a property change renders in under 100 ms.

- `kstageRun` starts the desktop app with Compose Hot Reload, so editing a story or a component updates the running app. The run falls back to a normal start, with a warning, when hot reload cannot be used.
- Telemetry: the time from an arg change to the frame that shows it, measured in the app, shown in a status area and available to tests.
- A performance test on the sample that fails when the median time for a property change goes over 100 ms.
- Closes T1: update its readiness and write its closing report.

Done when editing a sample story's code updates the open app without restarting it, and the telemetry reads under 100 ms for every control kind on the sample.

Needs T1.9.

Check: edit a story while `kstageRun` is up and watch it change; the performance test passes locally and in CI.
