package pyrlyn.kstage.ksp.fixture

import androidx.compose.foundation.text.BasicText
import pyrlyn.kstage.annotations.KStageIgnore
import pyrlyn.kstage.annotations.KStageStories
import pyrlyn.kstage.core.StoryState
import pyrlyn.kstage.runtime.Meta

enum class Size { Small, Medium, Large }

@KStageStories(title = "Fixture/Buttons/Primary Button", tags = ["ds", "smoke"])
object PrimaryButtonStories : Meta() {
    val Default by story {
        val text by arg("Continue")
        val enabled by arg(true)
        val size by arg(Size.Medium)
        BasicText("$text $enabled $size")
    }

    val Loading by story(state = StoryState.Loading, tags = listOf("slow")) {
        BasicText("…")
    }

    @KStageIgnore
    @Suppress("ObjectPropertyNaming") // An ignored property needs no letters or digits for an id.
    val `---` by story {}

    @KStageIgnore
    val Draft by story {
        BasicText("not ready")
    }
}

object Screens {
    @KStageStories(title = "Fixture/Screens/Say \"hi\" for $5")
    internal object Greeting : Meta() {
        val Empty by story(state = StoryState.Empty) {}
    }
}

@KStageIgnore
object Scratch : Meta() {
    val Anything by story {}
}
