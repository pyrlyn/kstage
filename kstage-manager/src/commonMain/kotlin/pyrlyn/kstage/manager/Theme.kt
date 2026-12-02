package pyrlyn.kstage.manager

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import pyrlyn.kstage.core.StoryState

/** The colours of the manager's own UI. A story is drawn with its own; nothing here reaches it. */
internal interface ManagerColors {
    val window: Color
    val sidebar: Color
    val border: Color
    val text: Color
    val muted: Color
    val accent: Color
    val onAccent: Color
    val hover: Color
    val field: Color

    /** Behind a story. Light in both themes: most components are drawn for a light page. */
    val canvas: Color

    val loading: Color
    val empty: Color
    val error: Color
    val custom: Color

    /** The colour a story of [state] is marked with. */
    fun of(state: StoryState): Color =
        when (state) {
            StoryState.Loading -> loading
            StoryState.Empty -> empty
            StoryState.Error -> error
            else -> custom
        }
}

private object LightColors : ManagerColors {
    override val window = Color(0xFFFFFFFF)
    override val sidebar = Color(0xFFF6F6F7)
    override val border = Color(0xFFE1E1E4)
    override val text = Color(0xFF1D1D1F)
    override val muted = Color(0xFF6E6E73)
    override val accent = Color(0xFF2F6FED)
    override val onAccent = Color(0xFFFFFFFF)
    override val hover = Color(0xFFE9E9EC)
    override val field = Color(0xFFFFFFFF)
    override val canvas = Color(0xFFFFFFFF)
    override val loading = Color(0xFF1F6FB5)
    override val empty = Color(0xFF6E6E73)
    override val error = Color(0xFFB3261E)
    override val custom = Color(0xFF7A3FB0)
}

private object DarkColors : ManagerColors {
    override val window = Color(0xFF1C1C1E)
    override val sidebar = Color(0xFF232326)
    override val border = Color(0xFF38383C)
    override val text = Color(0xFFF2F2F4)
    override val muted = Color(0xFFA1A1A8)
    override val accent = Color(0xFF4C8DFF)
    override val onAccent = Color(0xFFFFFFFF)
    override val hover = Color(0xFF2E2E32)
    override val field = Color(0xFF1C1C1E)
    override val canvas = Color(0xFFFFFFFF)
    override val loading = Color(0xFF6DB3F2)
    override val empty = Color(0xFFA1A1A8)
    override val error = Color(0xFFFF8A80)
    override val custom = Color(0xFFC79BF2)
}

private val LocalManagerColors = staticCompositionLocalOf<ManagerColors> { LightColors }

internal object ManagerTheme {
    val colors: ManagerColors
        @Composable
        @ReadOnlyComposable
        get() = LocalManagerColors.current
}

@Composable
internal fun ManagerTheme(
    dark: Boolean,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalManagerColors provides if (dark) DarkColors else LightColors, content = content)
}

internal object ManagerType {
    val body = TextStyle(fontSize = 13.sp)
    val strong = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium)
    val small = TextStyle(fontSize = 11.sp)
    val heading = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
}

/** One line of the manager's text, cut with an ellipsis when it does not fit. */
@Composable
internal fun Label(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = ManagerType.body,
    color: Color = ManagerTheme.colors.text,
) {
    BasicText(text, modifier, style, overflow = TextOverflow.Ellipsis, maxLines = 1, color = { color })
}
