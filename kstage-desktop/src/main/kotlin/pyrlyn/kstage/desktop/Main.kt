package pyrlyn.kstage.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import pyrlyn.kstage.manager.Manager
import pyrlyn.kstage.manager.ManagerState
import pyrlyn.kstage.manager.ManagerStore
import pyrlyn.kstage.runtime.StoryRegistry
import pyrlyn.kstage.runtime.rememberStoryHostState
import java.nio.file.Path
import kotlin.system.exitProcess

/**
 * Opens the catalog on the stories of a project. Arguments: the name of the generated registry
 * and, to remember the selection between runs, the file to keep it in.
 */
public fun main(arguments: Array<String>) {
    if (arguments.size !in 1..2) {
        System.err.println("Usage: <registry object> [state file]")
        exitProcess(2)
    }
    val registry = loadRegistry(arguments[0])
    val store = arguments.getOrNull(1)?.let { FileStore(Path.of(it), ::warn) } ?: ManagerStore.None
    application {
        Window(onCloseRequest = ::exitApplication, state = rememberWindowState(size = WindowSize), title = "KStage") {
            Catalog(registry, store)
        }
    }
}

/** The manager on the stories of [registry], which run in this process. */
@Composable
internal fun Catalog(
    registry: StoryRegistry,
    store: ManagerStore = ManagerStore.None,
) {
    val host = rememberStoryHostState(registry)
    val state = remember(registry, store) { ManagerState(registry.index(), store, ::warn) }
    Manager(state, host)
}

private fun warn(message: String) {
    System.err.println("KStage: $message")
}

private val WindowSize = DpSize(1280.dp, 800.dp)
