package android.net

class Uri(private val path: String) {
    fun readText(): String = compat.readFile(path) ?: throw IllegalStateException("Cannot read the file (is it UTF-8 text?)")
}
