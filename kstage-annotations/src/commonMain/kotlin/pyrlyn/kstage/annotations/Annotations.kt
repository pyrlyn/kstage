package pyrlyn.kstage.annotations

/**
 * Marks a stories object, so that KStage lists its stories in the catalog.
 *
 * @param title where the object sits in the catalog: groups and then the component, separated by
 * `/`, as in `Design System/Buttons/PrimaryButton`.
 * @param tags the tags every story of the object carries.
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.BINARY)
public annotation class KStageStories(
    val title: String,
    val tags: Array<String> = [],
)

/** Keeps a stories object, or one story of it, out of the catalog. */
@Target(AnnotationTarget.CLASS, AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.BINARY)
public annotation class KStageIgnore
