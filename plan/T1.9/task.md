---
status: todo
priority: P0
complexity: 3
readiness: 0%
agent:
---

# T1.9. Controls panel

Live property editing is the core of the product. This task adds the side panel that edits a story's args.

- One control per kind: text field, switch, select for enums, number field, range slider, colour picker with hex input, alignment picker (start, centre, end and the nine-point grid).
- The panel is generated from the story's arg types; an arg without a known control is shown read-only with its type.
- A change applies to the running story at once, without a rebuild. Reset one arg or all of them.
- Invalid input (a malformed colour, a number out of range) is shown at the control and not applied.

Done when every arg of the sample's stories can be changed from the panel and the story updates as the user types or drags.

Needs T1.8.

Check: UI tests change each control kind and assert the rendered story; invalid input leaves the story unchanged.
