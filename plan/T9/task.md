---
status: in progress
priority: P1
complexity: 3
readiness: 100%
agent: OpenAI / GPT-6
---

# T9. Check the repository for functional regressions

1. Record the root and sample Gradle build results on the unchanged sources.
2. Check the story model, runtime, discovery, catalog, plugin, tests, CI and documentation against their contracts.
3. Reproduce each confirmed bug in the owning module, fix it separately and run the module tests.
4. Repeat the baseline checks and report the evidence and outstanding decisions in one pull request.
