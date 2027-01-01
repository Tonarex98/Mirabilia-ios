package android.content

import platform.Foundation.*

/** Sostituti delle classi Android usate dall'app. */
class Context {
    val applicationContext: Context get() = this

    fun getSharedPreferences(name: String, mode: Int) = SharedPreferences(name)

    /** Legge res/raw/<name>.json dal pacchetto dell'app. */
    fun readRaw(name: String): String =
        NSString.stringWithContentsOfFile("${NSBundle.mainBundle.resourcePath}/res/raw/$name.json", NSUTF8StringEncoding, null)
            ?: error("Missing resource $name")

    companion object {
        const val MODE_PRIVATE = 0
    }
}

class SharedPreferences(private val prefix: String) {
    private val d = NSUserDefaults.standardUserDefaults
    private fun k(key: String) = "$prefix.$key"
    fun getString(key: String, def: String?): String? = d.stringForKey(k(key)) ?: def
    fun getLong(key: String, def: Long): Long = d.stringForKey(k(key))?.toLongOrNull() ?: def
    fun edit() = Editor()

    inner class Editor {
        fun putString(key: String, v: String) = apply { d.setObject(v, k(key)) }
        fun putLong(key: String, v: Long) = apply { d.setObject(v.toString(), k(key)) }
        fun apply() {}
    }
}
