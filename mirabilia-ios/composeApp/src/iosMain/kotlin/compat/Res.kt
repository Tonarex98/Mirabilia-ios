package androidx.compose.ui.res

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toComposeImageBitmap
import it.vittorio.mirabilaspell.R
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import org.jetbrains.skia.Image
import platform.Foundation.*
import platform.posix.memcpy

@Composable
fun painterResource(id: Int): Painter = remember(id) {
    val data = NSData.dataWithContentsOfFile("${NSBundle.mainBundle.resourcePath}/res/drawable/${R.drawable.name(id)}.png")
        ?: error("Missing image $id")
    val bytes = ByteArray(data.length.toInt())
    bytes.usePinned { memcpy(it.addressOf(0), data.bytes, data.length) }
    BitmapPainter(Image.makeFromEncoded(bytes).toComposeImageBitmap())
}
