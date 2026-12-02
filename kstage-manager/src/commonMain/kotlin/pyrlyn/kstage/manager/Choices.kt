package pyrlyn.kstage.manager

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import pyrlyn.kstage.core.AlignmentAxis
import pyrlyn.kstage.core.ArgType
import pyrlyn.kstage.runtime.Arg

@Composable
internal fun SwitchControl(
    on: Boolean,
    modifier: Modifier = Modifier,
    onChange: (Boolean) -> Unit,
) {
    val colors = ManagerTheme.colors
    Box(
        modifier
            .size(SwitchWidth, SwitchHeight)
            .clip(CircleShape)
            .background(if (on) colors.accent else colors.border)
            .toggleable(on, role = Role.Switch, onValueChange = onChange)
            .padding(SwitchInset),
        if (on) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(Modifier.size(SwitchHeight - SwitchInset * 2).clip(CircleShape).background(colors.onAccent))
    }
}

/** A box that shows [picked] and opens the list of [options] under itself. */
@Composable
internal fun SelectControl(
    name: String,
    options: List<String>,
    picked: String,
    onPick: (String) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    var box by remember { mutableStateOf(IntSize.Zero) }
    Box(Modifier.fillMaxWidth().onSizeChanged { box = it }) {
        FieldBox(Modifier.fillMaxWidth().clickable(role = Role.DropdownList) { open = !open }.testTag(ControlTag.input(name))) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Label(picked, Modifier.weight(1f))
                Chevron(expanded = true, ManagerTheme.colors.muted)
            }
        }
        if (open) {
            // Focusable, so that a click anywhere else and the Escape key close the list.
            Popup(offset = IntOffset(0, box.height), onDismissRequest = { open = false }, properties = PopupProperties(focusable = true)) {
                val width = with(LocalDensity.current) { box.width.toDp() }
                Options(name, options, picked, Modifier.width(width)) {
                    open = false
                    onPick(it)
                }
            }
        }
    }
}

@Composable
private fun Options(
    name: String,
    options: List<String>,
    picked: String,
    modifier: Modifier = Modifier,
    onPick: (String) -> Unit,
) {
    val colors = ManagerTheme.colors
    Column(
        modifier
            .heightIn(max = OptionsHeight)
            .clip(ChoiceShape)
            .background(colors.field)
            .border(Hairline, colors.border, ChoiceShape)
            .verticalScroll(rememberScrollState()),
    ) {
        for (option in options) {
            val selected = option == picked
            Label(
                option,
                Modifier
                    .fillMaxWidth()
                    .background(if (selected) colors.accent else colors.field)
                    .selectable(selected, role = Role.RadioButton) { onPick(option) }
                    .padding(OptionPadding)
                    .testTag(ControlTag.option(name, option)),
                color = if (selected) colors.onAccent else colors.text,
            )
        }
    }
}

private val Horizontals = listOf("Start" to Alignment.Start, "Center" to Alignment.CenterHorizontally, "End" to Alignment.End)
private val Verticals = listOf("Top" to Alignment.Top, "Center" to Alignment.CenterVertically, "Bottom" to Alignment.Bottom)
private val Grid =
    listOf(
        "TopStart" to Alignment.TopStart,
        "TopCenter" to Alignment.TopCenter,
        "TopEnd" to Alignment.TopEnd,
        "CenterStart" to Alignment.CenterStart,
        "Center" to Alignment.Center,
        "CenterEnd" to Alignment.CenterEnd,
        "BottomStart" to Alignment.BottomStart,
        "BottomCenter" to Alignment.BottomCenter,
        "BottomEnd" to Alignment.BottomEnd,
    )

/** The name of [value] when it is one of the alignments a control offers. */
internal fun alignmentName(value: Any?): String? = (Horizontals + Verticals + Grid).firstOrNull { it.second == value }?.first

/** Start, centre and end along one axis, or the nine points of the grid for an arg that has both. */
@Composable
internal fun AlignmentControl(
    arg: Arg<*>,
    onPick: (Any) -> Unit,
) {
    val name = arg.spec.name
    val value = arg.value
    when ((arg.spec.type as? ArgType.Alignment)?.axis) {
        AlignmentAxis.Horizontal -> {
            Segments(name, Horizontals, value, onPick)
        }

        AlignmentAxis.Vertical -> {
            Segments(name, Verticals, value, onPick)
        }

        else -> {
            Row(horizontalArrangement = Arrangement.spacedBy(ControlGap), verticalAlignment = Alignment.CenterVertically) {
                Column(verticalArrangement = Arrangement.spacedBy(CellGap)) {
                    for (line in Grid.chunked(GRID_SIDE)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(CellGap)) {
                            for ((label, alignment) in line) {
                                Cell(
                                    ControlTag.option(name, label),
                                    label,
                                    alignment,
                                    value == alignment,
                                    onPick,
                                )
                            }
                        }
                    }
                }
                Label(alignmentName(value) ?: "Custom", color = ManagerTheme.colors.muted)
            }
        }
    }
}

@Composable
private fun Segments(
    name: String,
    options: List<Pair<String, Any>>,
    value: Any?,
    onPick: (Any) -> Unit,
) {
    val colors = ManagerTheme.colors
    Row(Modifier.clip(ChoiceShape).border(Hairline, colors.border, ChoiceShape)) {
        for ((label, alignment) in options) {
            val selected = value == alignment
            Label(
                label,
                Modifier
                    .background(if (selected) colors.accent else colors.field)
                    .selectable(selected, role = Role.RadioButton) { onPick(alignment) }
                    .padding(OptionPadding)
                    .testTag(ControlTag.option(name, label)),
                color = if (selected) colors.onAccent else colors.text,
            )
        }
    }
}

/** One point of the grid. The dot sits in the cell where the point sits in a box. */
@Composable
internal fun Cell(
    tag: String,
    label: String,
    alignment: Alignment,
    selected: Boolean,
    onPick: (Any) -> Unit,
) {
    val colors = ManagerTheme.colors
    Box(
        Modifier
            .size(CellSize)
            .clip(CellShape)
            .background(if (selected) colors.accent else colors.hover)
            .selectable(selected, role = Role.RadioButton) { onPick(alignment) }
            .semantics { contentDescription = label }
            .padding(CellPadding)
            .testTag(tag),
        alignment,
    ) {
        Box(Modifier.size(DotSize).clip(CircleShape).background(if (selected) colors.onAccent else colors.muted))
    }
}

private val SwitchWidth = 36.dp
private val SwitchHeight = 20.dp
private val SwitchInset = 2.dp
private val ChoiceShape = RoundedCornerShape(6.dp)
private val OptionsHeight = 240.dp
private val OptionPadding = 8.dp
private const val GRID_SIDE = 3
private val CellSize = 24.dp
private val CellGap = 3.dp
private val CellShape = RoundedCornerShape(4.dp)
private val CellPadding = 4.dp
private val DotSize = 6.dp
