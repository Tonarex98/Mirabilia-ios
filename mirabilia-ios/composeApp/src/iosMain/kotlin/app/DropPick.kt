package it.vittorio.mirabilaspell

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Menù a tendina: a scelta singola si chiude subito, a scelta multipla resta aperto con le caselle. */
@Composable
fun DropPick(
    text: String, placeholder: String, options: List<String>, selected: Set<String>,
    multi: Boolean = false, header: ((String) -> String)? = null,
    onSelect: (Set<String>) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    var width by remember { mutableStateOf(0) }
    Box(Modifier.fillMaxWidth().padding(vertical = 6.dp).onSizeChanged { width = it.width }) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable { open = true },
        ) {
            Row(Modifier.padding(horizontal = 18.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text.ifBlank { placeholder }, fontSize = 18.sp, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Icon(if (open) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown, contentDescription = null)
            }
        }
        DropdownMenu(
            expanded = open, onDismissRequest = { open = false },
            modifier = Modifier.width(with(LocalDensity.current) { width.toDp() }).heightIn(max = 360.dp),
        ) {
            DropdownMenuItem(
                text = { Text("Clear selection", color = MaterialTheme.colorScheme.primary) },
                onClick = { open = false; onSelect(emptySet()) },
            )
            options.forEachIndexed { i, o ->
                // titolo del gruppo quando cambia rispetto alla voce precedente
                val title = header?.invoke(o)
                if (title != null && (i == 0 || header.invoke(options[i - 1]) != title)) {
                    Text(
                        title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
                DropdownMenuItem(
                    text = { Text(o, fontSize = 17.sp) },
                    leadingIcon = if (multi) ({ Checkbox(checked = o in selected, onCheckedChange = null) }) else null,
                    trailingIcon = if (!multi && o in selected) ({ Text("✓", color = MaterialTheme.colorScheme.primary) }) else null,
                    onClick = {
                        if (multi) onSelect(if (o in selected) selected - o else selected + o)
                        else {
                            open = false
                            onSelect(setOf(o))
                        }
                    },
                )
            }
        }
    }
}
