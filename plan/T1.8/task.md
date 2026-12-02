---
status: todo
priority: P0
complexity: 4
readiness: 0%
agent:
---

# T1.8. kstage-desktop: window, sidebar, search and story view

This is the first client a user sees. This task builds the desktop app's shell and shows a story in it.

- Before writing UI components, look at the workspace's Compose packages (`kotlin-glass`, `kotlin-fluent`, `kotlin-adwaita`) and reuse what fits; say in the report what was reused.
- `kstage-manager`: the manager UI in common Compose code, so the web client (T4) can share it. `kstage-desktop`: the JVM app that hosts it.
- Sidebar built from the index: groups as a tree, stories under their component, state variants marked, tag filter.
- Search over titles and tags, with keyboard navigation.
- The selected story renders in-process in the main area through `StoryHost`. The selection survives a restart.
- `kstageRun` starts this app.

Done when the sample's stories can be browsed, filtered and searched, and selecting one shows it.

Needs T1.7.

Check: UI tests on the manager drive the sidebar and the search against the sample index; `kstageRun` on the sample opens the app with the last story selected.
