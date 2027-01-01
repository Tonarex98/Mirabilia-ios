package it.vittorio.mirabilaspell

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BackupFileSection(store: Store) {
    val ctx = LocalContext.current
    var on by remember { mutableStateOf(BackupScheduler.isOn(ctx)) }

    SectionTitle("Automatic backup")
    Text(
        "After each change a copy is saved in Files > On My iPhone/iPad > Mirabilia 5e (one per day, last 10). " +
            "Deleting the app also deletes these copies: use Export backup to keep one elsewhere.",
        color = muted(), fontSize = 13.sp,
    )
    SwitchRow("Save copies automatically", on) {
        on = it
        BackupScheduler.setOn(ctx, it)
    }
    BackupScheduler.list().forEach { name ->
        Text(
            "Restore " + name.removePrefix("Mirabila Spell backup ").removeSuffix(".json"),
            modifier = Modifier.fillMaxWidth().clickable {
                val message = try {
                    val (n, sp) = store.importBackup(BackupScheduler.read(name))
                    "Restored $n characters and $sp custom spells"
                } catch (e: Exception) {
                    "Restore failed: ${e.message}"
                }
                Toast.makeText(ctx, message, Toast.LENGTH_LONG).show()
            }.padding(vertical = 10.dp),
        )
    }
}
