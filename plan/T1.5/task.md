---
status: todo
priority: P0
complexity: 4
readiness: 0%
agent:
---

# T1.5. kstage-ksp: story discovery, index and registry

Stories must be found at build time, so the catalog can list them before any story runs. This task writes the KSP2 processor.

- `kstage-annotations`: `@KStageStories(title, tags)` and `@KStageIgnore`.
- `kstage-ksp`: finds annotated stories objects and their `story` properties, and generates a registry per target that implements the interface from T1.4, plus the index file in the schema from T1.2.
- Works with a stories source set that several targets share, without generating a symbol twice. `research/kmp_compose_tooling.md` records this as a known rough edge of KSP2 in multiplatform builds.
- Clear compile errors for a duplicate story id, an annotated declaration that is not an object, and a story outside an annotated object.

Done when a multiplatform test project with stories in a shared source set builds for jvm and wasmJs, and the generated index lists every story with its title path, tags, state and arg types.

Needs T1.3.

Check: processor tests compile sample sources and compare the generated index and registry; each error case fails the build with its message.
