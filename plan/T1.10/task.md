---
status: todo
priority: P1
complexity: 2
readiness: 0%
agent:
---

# T1.10. Canvas mode and actions panel

The canvas is the first of the display modes: the component alone, with no platform around it. This task adds it together with the panel that shows what the component reported.

- Canvas settings in a toolbar: background (light, dark, transparent checkerboard, custom colour), a grid with a chosen step, the component's position on the canvas (centre, left, right, top, bottom), and zoom.
- The settings are view state of the manager, not args of the story, and are remembered per story.
- Actions panel: the log from T1.4 with name, arguments and order, and a clear button.

Done when a story can be placed on any background with the grid on, and clicking a component in it adds a row to the actions panel.

Needs T1.8.

Check: UI tests switch each canvas setting and assert it; a click on the sample button appears in the actions panel.
