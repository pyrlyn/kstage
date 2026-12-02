package pyrlyn.kstage.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import pyrlyn.kstage.runtime.Decorator

/** Every Acme component reads the theme, so every story is shown inside it. */
internal val Themed =
    Decorator { content ->
        AcmeTheme {
            Box(Modifier.background(AcmeTheme.colors.background)) { content() }
        }
    }

/** Room around a component that would otherwise touch the edges of the canvas. */
internal val Padded =
    Decorator { content ->
        Box(Modifier.padding(24.dp)) { content() }
    }
