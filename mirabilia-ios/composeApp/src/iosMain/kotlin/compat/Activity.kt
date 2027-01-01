package androidx.activity.compose

import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*

class FileLauncher(private val onResult: () -> (Uri?) -> Unit) {
    fun launch(types: Array<String>) = compat.pickFile { url -> onResult()(url?.path?.let { Uri(it) }) }
}

@Composable
fun rememberLauncherForActivityResult(contract: ActivityResultContracts.OpenDocument, onResult: (Uri?) -> Unit): FileLauncher {
    val latest by rememberUpdatedState(onResult)
    return remember { FileLauncher { latest } }
}

/** iOS non ha il tasto Indietro: si usa la freccia in alto. */
@Composable
fun BackHandler(enabled: Boolean = true, onBack: () -> Unit) {}
