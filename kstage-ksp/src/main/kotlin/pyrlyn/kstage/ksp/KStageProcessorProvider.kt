package pyrlyn.kstage.ksp

import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.processing.SymbolProcessorEnvironment
import com.google.devtools.ksp.processing.SymbolProcessorProvider

/**
 * Finds the stories objects of a compilation and generates the registry that lists them.
 *
 * Option [REGISTRY_OPTION]: the fully qualified name of the generated object; [DEFAULT_REGISTRY]
 * when it is not given.
 */
public class KStageProcessorProvider : SymbolProcessorProvider {
    override fun create(environment: SymbolProcessorEnvironment): SymbolProcessor =
        KStageProcessor(
            environment.codeGenerator,
            environment.logger,
            environment.options[REGISTRY_OPTION] ?: DEFAULT_REGISTRY,
        )

    public companion object {
        public const val REGISTRY_OPTION: String = "kstage.registry"
        public const val DEFAULT_REGISTRY: String = "kstage.generated.KStageRegistry"
    }
}
