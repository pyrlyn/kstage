# Design

The catalog window of KStage is designed in Figma. This folder describes that design for an agent that has no Figma at hand, and links every screen for one that has.

- File: [KStage](https://www.figma.com/design/6kv8BFiELyQpeqB5UZDx2S/KStage), page "Catalog window". File key `6kv8BFiELyQpeqB5UZDx2S`.
- Built on the Pyrlyn UIkit: its colour variables, its type styles and its components.
- Two themes, light and dark. Every screen exists in both.
- Drawn at 1320×860, the size the desktop app opens its window at.

| File | Holds |
| --- | --- |
| [`tokens.md`](tokens.md) | Colours in both themes, type, the sizes used more than once, and the name each has in the code |
| [`components.md`](components.md) | Every part of the window: what it is made of, its sizes and states, and the file that draws it |
| [`screens.md`](screens.md) | The sixteen screens, each with a link to its light and its dark frame, and how to get the same screen in the running catalog |

## How to use it

- Changing how the catalog looks: read `components.md` for the part, take colours and type from `tokens.md`, and open the frame from `screens.md` that shows the part in use. In the code the colours are `ManagerColors` and the type is `ManagerType`, both in `kstage-manager/src/commonMain/kotlin/pyrlyn/kstage/manager/Theme.kt`. A part does not name a colour of its own: it takes one from the theme.
- A link to a frame is `https://www.figma.com/design/6kv8BFiELyQpeqB5UZDx2S/KStage?node-id=<id>` with the `:` of the node id written as `-`. With the Figma MCP server, pass the file key and the node id as they are in `screens.md`.
- The design and the code show the same catalog: the stories of `samples/design-system`. A change to those stories that the tree shows (a story added, renamed or removed) is made in the frames too.
- When the design changes, change these files in the same pull request as the code. When the code has to differ from the design, add the difference to the list below and say why.
- To look at the code next to a frame, run `./gradlew -p samples/design-system kstageRun` and follow the steps `screens.md` gives for the frame.

## Where the code differs from the design

| What | Design | Code | Why |
| --- | --- | --- | --- |
| Typefaces | Inter, and Roboto Mono for code | The platform's own sans-serif and monospace faces, at the design's sizes, weights and line heights | The manager ships no font files |
| Window frame | A window with round corners (26) and the three window buttons at the top of the sidebar | On macOS the content is drawn under a transparent title bar and the sidebar leaves 20 free at its top; the buttons and the corners are the system's. On other systems the window keeps the system's title bar and the sidebar starts with the heading | A window draws its own buttons only by giving up the system's behaviour |
| Keyboard's place in the tree | Not drawn | The row the arrow keys are on has a 1 outline in `accent` while it is not the selected row | The tree is used from the keyboard, and the place has to be seen |
| Row under the pointer | Not drawn | A tree row under the pointer is filled with `fill` | The same |
| Shadow of the options of a select | Two shadows: 0/16 blur 40 black 40 %, 0/1 blur 3 black 24 % | One elevation shadow of 16 | Foundation draws one shadow for an elevation |
| Colour wheel and its two bars | Drawn in the kit's look | Drawn by `colorpicker-compose`, with the design's sizes, a hairline in `border` round the bars and ring thumbs | The wheel is a library's; only what it lets be set is set |
| Faces of the sample's stories | Inter | The platform's face | The same as for the manager |

## What the design does not say

Nothing here is drawn in a frame. The code decides, and a later design may replace it.

- Scrolling: the tree, the controls and the actions scroll without a visible bar.
- Focus in a text field: the caret alone.
- Windows narrower than the design: the toolbar and the panels scroll; nothing reflows.
