# KStage

A UI component explorer and testbed for Kotlin Multiplatform, in the spirit of Storybook (JS) and Widgetbook (Flutter).

KStage shows UI components and whole pages in isolation from business logic, with mocked data. You change their properties live in a side panel and run pure UI tests against them, on desktop, web and mobile.

## Status

Early stage. The Gradle build is in place and `kstage-core` defines the story model and the index, `kstage-runtime` the Kotlin DSL that declares stories and the host that renders one, and `kstage-ksp` finds the stories at build time; there is no app to browse them yet. [research.md](research.md) is the technical report: how Storybook, Widgetbook and JetBrains Storytale are built, a proposed architecture, stack options, risks and an MVP plan. The plan is tracked as tasks in [plan/](plan/README.md).

## Build

```sh
./gradlew build
```

This compiles, tests and lints every module for jvm, wasmJs and android, and for iOS on macOS. It needs:

- a JDK, which `mise install` provides;
- the Android SDK, found through `ANDROID_HOME`;
- Xcode, for the iOS targets;
- a checkout of [pyrlyn/packages](https://github.com/pyrlyn/packages) for the shared Gradle settings, either in a `packages/` directory above this repository or wherever `SHARED_SETTINGS_DIR` points.

## What it will do

- **Catalog.** Browse pages and UI-kit components, with navigation, search, groups and state variants such as loading, empty and error.
- **Controls panel.** Change colour, size, alignment, text, boolean and enum properties, theme, locale and font scale without a rebuild where possible.
- **Pure UI tests.** Screenshot tests against goldens and interaction tests. A component renders in a test the way it renders in the real app.
- **Two clients.** A native desktop app and a web app.

## Display modes

| Mode | Shows |
| --- | --- |
| Canvas | The component alone, on a background with a grid |
| Web | A browser container with viewport size, DPR, storage, cookies, user agent, network and media preferences |
| Desktop | An OS window with its title bar, buttons, menus and tray, for macOS, Windows or Linux |
| Mobile | A device frame with safe areas, cutouts, orientation and system bars, or the component inside a real Android Emulator or iOS Simulator |

## Agents

An agent is installed on a desktop or a mobile device, physical or emulated, from the main app. It builds or loads the component, renders it, takes input and runs tests on its own machine. Only the window image is streamed to the main app. Connections are discovered on the local network or made over the internet, and are paired, authenticated and encrypted.

## Documents

| File | Holds |
| --- | --- |
| [research.md](research.md) | The research report and its sources |
| [research/](research/) | Research notes per topic |
| [plan/](plan/README.md) | Tasks |
| [roadmap.md](roadmap.md) | Approved work not yet planned |
| [ideas.md](ideas.md) | Ideas not yet approved |
| [toolchain.md](toolchain.md) | Programs and packages used |

## License

Apache License 2.0 — see [LICENSE](LICENSE).
