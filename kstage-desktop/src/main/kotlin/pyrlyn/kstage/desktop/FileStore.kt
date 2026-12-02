package pyrlyn.kstage.desktop

import pyrlyn.kstage.manager.ManagerStore
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.name
import kotlin.io.path.readText
import kotlin.io.path.writeText

/**
 * Keeps the manager's state in [file]. A file that cannot be read or written costs the user the
 * remembered selection and nothing else: [warn] is told and the catalog goes on.
 */
internal class FileStore(
    private val file: Path,
    private val warn: (String) -> Unit,
) : ManagerStore {
    override fun load(): String? =
        try {
            if (file.exists()) file.readText() else null
        } catch (failed: IOException) {
            warn("The saved state $file cannot be read: ${failed.message}")
            null
        }

    override fun save(text: String) {
        try {
            file.toAbsolutePath().parent.createDirectories()
            // Written next to the file and moved over it, so a run that is killed while it writes
            // leaves the old state behind and not half of the new one.
            val draft = file.resolveSibling(file.name + ".tmp")
            draft.writeText(text)
            Files.move(draft, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
        } catch (failed: IOException) {
            warn("The state cannot be saved to $file: ${failed.message}")
        }
    }
}
