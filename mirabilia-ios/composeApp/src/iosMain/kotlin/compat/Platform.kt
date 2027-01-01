package androidx.compose.ui.platform

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

val LocalContext = staticCompositionLocalOf<Context> { error("No context") }

class Configuration(val screenWidthDp: Int)

object LocalConfiguration {
    @OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
    val current: Configuration
        @Composable get() = Configuration(
            with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp().value.toInt() },
        )
}
