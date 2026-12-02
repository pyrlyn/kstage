package pyrlyn.kstage.sample

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kstage.generated.KStageRegistry
import pyrlyn.kstage.manager.Manager
import pyrlyn.kstage.manager.ManagerState
import pyrlyn.kstage.runtime.StoryHostState
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class CatalogTest {
    @Test
    fun aClickOnTheButtonIsListedInTheActionsPanel() =
        runComposeUiTest {
            setContent { Manager(ManagerState(KStageRegistry.index()), StoryHostState(KStageRegistry)) }

            // The controls panel has a field with the same text; the role tells the button from it.
            onNode(hasText("Continue") and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)).performClick()

            onNodeWithText("onClick()").assertIsDisplayed()
        }
}
