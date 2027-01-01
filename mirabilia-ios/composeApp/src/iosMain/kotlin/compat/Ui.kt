package compat

import platform.Foundation.*
import platform.UIKit.*
import platform.UniformTypeIdentifiers.UTTypeItem
import platform.darwin.NSObject
import platform.darwin.DISPATCH_TIME_NOW
import platform.darwin.dispatch_after
import platform.darwin.dispatch_get_main_queue
import platform.darwin.dispatch_time

fun keyWindow(): UIWindow? = UIApplication.sharedApplication.windows
    .filterIsInstance<UIWindow>().let { all -> all.firstOrNull { it.isKeyWindow() } ?: all.firstOrNull() }

private fun topController(): UIViewController? {
    var c = keyWindow()?.rootViewController
    while (c?.presentedViewController != null) c = c.presentedViewController
    return c
}

private class PickerDelegate(val done: (NSURL?) -> Unit) : NSObject(), UIDocumentPickerDelegateProtocol {
    override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) {
        done(didPickDocumentsAtURLs.firstOrNull() as? NSURL)
    }

    override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
        done(null)
    }
}

// il selettore tiene solo un riferimento debole al delegato
private var current: PickerDelegate? = null

private fun present(picker: UIDocumentPickerViewController, done: (NSURL?) -> Unit) {
    val d = PickerDelegate { url -> done(url); current = null }
    current = d
    picker.delegate = d
    topController()?.presentViewController(picker, animated = true, completion = null)
}

fun pickFile(done: (NSURL?) -> Unit) =
    present(UIDocumentPickerViewController(forOpeningContentTypes = listOf(UTTypeItem), asCopy = true), done)

fun readFile(path: String): String? = NSString.stringWithContentsOfFile(path, NSUTF8StringEncoding, null)

@Suppress("CAST_NEVER_SUCCEEDS")
fun writeFile(path: String, text: String): Boolean =
    (text as NSString).writeToFile(path, true, NSUTF8StringEncoding, null)

/** Scrive un file temporaneo e lascia scegliere dove salvarlo (File, iCloud Drive, ecc.). */
fun exportFile(name: String, text: String, done: (Boolean) -> Unit) {
    val path = NSTemporaryDirectory() + name
    if (!writeFile(path, text)) return done(false)
    present(UIDocumentPickerViewController(forExportingURLs = listOf(NSURL.fileURLWithPath(path)), asCopy = true)) {
        if (it != null) done(true)
    }
}

fun showToast(message: String) {
    val window = keyWindow() ?: return
    val (w, h) = platform.CoreGraphics.CGRectGetWidth(window.bounds) to platform.CoreGraphics.CGRectGetHeight(window.bounds)
    val label = UILabel(frame = platform.CoreGraphics.CGRectMake(24.0, h - 160.0, w - 48.0, 60.0))
    label.text = message
    label.numberOfLines = 3
    label.textAlignment = NSTextAlignmentCenter
    label.textColor = UIColor.whiteColor
    label.backgroundColor = UIColor.blackColor.colorWithAlphaComponent(0.85)
    label.layer.cornerRadius = 16.0
    label.clipsToBounds = true
    window.addSubview(label)
    dispatch_after(dispatch_time(DISPATCH_TIME_NOW, 2_500_000_000L), dispatch_get_main_queue()) {
        label.removeFromSuperview()
    }
}
