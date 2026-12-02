package pyrlyn.kstage.gradle

import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property

/** The `kstage { }` block of a project that applies the plugin. */
public abstract class KStageExtension {
    /**
     * The package and name of the object KStage generates with every story of the project.
     * Give each module its own when several modules of one app have stories.
     */
    public abstract val registry: Property<String>

    /** The file `kstageIndex` writes. */
    public abstract val indexFile: RegularFileProperty

    internal companion object {
        const val NAME = "kstage"
        const val DEFAULT_REGISTRY = "kstage.generated.KStageRegistry"
        const val DEFAULT_INDEX = "kstage/index.json"
    }
}
