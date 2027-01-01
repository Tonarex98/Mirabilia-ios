package it.vittorio.mirabilaspell

import android.content.Context
import compat.readFile
import compat.writeFile
import platform.Foundation.*

/**
 * Backup automatico nella cartella dell'app, visibile in File > Sul mio iPhone/iPad > Mirabilia 5e.
 * Un file al giorno, si tengono gli ultimi 10.
 */
object BackupScheduler {
    private const val PREFIX = "Mirabila Spell backup "

    private fun folder(): String =
        NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true).first() as String

    private fun prefs(context: Context) = context.getSharedPreferences("mirabila_backup", Context.MODE_PRIVATE)

    fun isOn(context: Context) = prefs(context).getString("auto", "on") == "on"

    fun setOn(context: Context, on: Boolean) {
        prefs(context).edit().putString("auto", if (on) "on" else "off").apply()
    }

    /** Nomi dei file, dal più recente. */
    fun list(): List<String> = (NSFileManager.defaultManager.contentsOfDirectoryAtPath(folder(), null) ?: emptyList<Any?>())
        .filterIsInstance<String>()
        .filter { it.startsWith(PREFIX) }
        .sortedDescending()

    fun read(name: String): String = readFile("${folder()}/$name") ?: error("Cannot read the backup")

    fun write(context: Context, text: String) {
        if (!isOn(context)) return
        val f = NSDateFormatter()
        f.locale = NSLocale(localeIdentifier = "en_US_POSIX")
        f.dateFormat = "yyyy-MM-dd"
        writeFile("${folder()}/$PREFIX${f.stringFromDate(NSDate())}.json", text)
        list().drop(10).forEach { NSFileManager.defaultManager.removeItemAtPath("${folder()}/$it", null) }
    }
}
