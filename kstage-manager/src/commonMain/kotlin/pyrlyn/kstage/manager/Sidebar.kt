package pyrlyn.kstage.manager

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.drop

internal const val SEARCH_TAG = "search"
internal const val TREE_TAG = "tree"

/** Where the user looks for a story: the search field, the tags to narrow by, and the tree. */
@Composable
internal fun Sidebar(
    state: ManagerState,
    searchFocus: FocusRequester,
    modifier: Modifier = Modifier,
) {
    val treeFocus = remember { FocusRequester() }
    Column(modifier.background(ManagerTheme.colors.sidebar)) {
        Column(Modifier.padding(Inset), verticalArrangement = Arrangement.spacedBy(Inset)) {
            Label("KStage", style = ManagerType.heading)
            SearchField(state, searchFocus)
            if (state.allTags.isNotEmpty()) TagFilter(state)
        }
        Tree(state, treeFocus, Modifier.fillMaxSize())
    }
    // The arrow keys work as soon as the window is up, without a click first.
    LaunchedEffect(treeFocus) { treeFocus.requestFocus() }
}

@Composable
private fun SearchField(
    state: ManagerState,
    focus: FocusRequester,
) {
    val colors = ManagerTheme.colors
    BasicTextField(
        state = state.search,
        modifier =
            Modifier
                .fillMaxWidth()
                .focusRequester(focus)
                // The tree is driven from here too: the user types, then walks the matches.
                .onPreviewKeyEvent { state.navigate(it) }
                .testTag(SEARCH_TAG),
        textStyle = ManagerType.body.copy(color = colors.text),
        lineLimits = TextFieldLineLimits.SingleLine,
        cursorBrush = SolidColor(colors.accent),
        decorator = { field ->
            Box(
                Modifier
                    .clip(FieldShape)
                    .background(colors.field)
                    .border(Hairline, colors.border, FieldShape)
                    .padding(FieldPadding),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (state.search.text.isEmpty()) Label("Search stories and tags", color = colors.muted)
                field()
            }
        },
    )
    LaunchedEffect(state) {
        snapshotFlow { state.search.text.toString() }.drop(1).collect { state.highlightFirstMatch() }
    }
}

@Composable
private fun TagFilter(state: ManagerState) {
    val colors = ManagerTheme.colors
    FlowRow(horizontalArrangement = Arrangement.spacedBy(ChipGap), verticalArrangement = Arrangement.spacedBy(ChipGap)) {
        for (tag in state.allTags) {
            val picked = tag in state.tags
            Label(
                tag,
                Modifier
                    .clip(ChipShape)
                    .background(if (picked) colors.accent else colors.hover)
                    .toggleable(picked, role = Role.Checkbox) { state.toggleTag(tag) }
                    .padding(ChipPadding)
                    .testTag("tag:$tag"),
                ManagerType.small,
                if (picked) colors.onAccent else colors.text,
            )
        }
    }
}

@Composable
private fun Tree(
    state: ManagerState,
    focus: FocusRequester,
    modifier: Modifier = Modifier,
) {
    val list = rememberLazyListState()
    val rows = state.rows
    LaunchedEffect(state.highlighted) {
        list.reveal(state.rows.indexOfFirst { it.key == state.highlighted })
    }
    // The list is there even when it is empty: it is what holds the keyboard focus.
    Box(modifier) {
        LazyColumn(
            Modifier
                .fillMaxSize()
                .focusRequester(focus)
                .focusable()
                .onKeyEvent { state.navigate(it) || state.foldOn(it) }
                .testTag(TREE_TAG),
            list,
        ) {
            items(rows, key = { it.key }) { row -> TreeRow(row, state) { focus.requestFocus() } }
        }
        if (rows.isEmpty()) {
            Label(
                if (state.index.stories.isEmpty()) "No stories yet." else "No story matches.",
                Modifier.padding(Inset),
                color = ManagerTheme.colors.muted,
            )
        }
    }
}

/** Scrolls just far enough for the row [index] to be seen; a row already in view is left where it is. */
private suspend fun LazyListState.reveal(index: Int) {
    val visible = layoutInfo.visibleItemsInfo
    if (index < 0 || visible.isEmpty()) return
    val first = visible.first().index
    val last = visible.last().index
    when {
        index <= first -> scrollToItem(index)
        index >= last -> scrollToItem((index - (last - first) + 1).coerceAtLeast(0))
    }
}

/** The keys that walk the tree. They are the same in the search field and in the tree itself. */
private fun ManagerState.navigate(event: KeyEvent): Boolean {
    val action: (() -> Unit)? =
        when (event.key) {
            Key.DirectionDown -> ({ move(1) })
            Key.DirectionUp -> ({ move(-1) })
            Key.Enter, Key.NumPadEnter -> ::activate
            Key.Escape -> search::clearText
            else -> null
        }
    if (event.type != KeyEventType.KeyDown || action == null) return false
    action()
    return true
}

/** Left and right fold and unfold. Not in the search field, where they move the caret. */
private fun ManagerState.foldOn(event: KeyEvent): Boolean {
    val open = event.key == Key.DirectionRight
    val handled = event.type == KeyEventType.KeyDown && (open || event.key == Key.DirectionLeft)
    if (handled) fold(open)
    return handled
}

internal val Inset = 12.dp
internal val Hairline = 1.dp
private val FieldShape = RoundedCornerShape(6.dp)
private val FieldPadding = 8.dp
private val ChipShape = RoundedCornerShape(10.dp)
private val ChipGap = 6.dp
private val ChipPadding = 6.dp
