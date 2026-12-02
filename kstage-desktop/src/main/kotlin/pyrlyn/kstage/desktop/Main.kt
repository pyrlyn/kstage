package pyrlyn.kstage.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import pyrlyn.kstage.runtime.StoryHost
import pyrlyn.kstage.runtime.StoryRegistry
import pyrlyn.kstage.runtime.rememberStoryHostState
import kotlin.system.exitProcess

/** Opens a window on the stories of a project. Argument: the name of the generated registry. */
public fun main(arguments: Array<String>) {
    if (arguments.size != 1) {
        System.err.println("Usage: <registry object>")
        exitProcess(2)
    }
    val registry = loadRegistry(arguments.single())
    application {
        Window(onCloseRequest = ::exitApplication, title = "KStage") {
            Stories(registry)
        }
    }
}

/** The list of the stories of [registry] next to the one that is picked. */
@Composable
internal fun Stories(registry: StoryRegistry) {
    val state = rememberStoryHostState(registry)
    var shown by remember(registry) { mutableStateOf(registry.stories.firstOrNull()?.id) }
    Row(Modifier.fillMaxSize().background(Color.White)) {
        Column(
            Modifier
                .width(ListWidth)
                .fillMaxHeight()
                .background(ListColor)
                .verticalScroll(rememberScrollState()),
        ) {
            for (story in registry.stories) {
                BasicText(
                    "${story.title} / ${story.story.name}",
                    Modifier
                        .fillMaxWidth()
                        .background(if (story.id == shown) PickedColor else Color.Transparent)
                        .clickable { shown = story.id }
                        .padding(RowPadding)
                        .testTag("story:${story.id}"),
                )
            }
        }
        Box(Modifier.fillMaxSize()) {
            shown?.let { StoryHost(state, it) } ?: BasicText("This project has no stories yet.", Modifier.padding(RowPadding))
        }
    }
}

private val ListWidth = 320.dp
private val RowPadding = 12.dp
private val ListColor = Color(0xFFF2F2F2)
private val PickedColor = Color(0xFFDADADA)
