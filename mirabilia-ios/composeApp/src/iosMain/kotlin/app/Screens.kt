@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)

package it.vittorio.mirabilaspell

import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.material.icons.outlined.MilitaryTech
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.School
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.graphics.lerp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.layout.heightIn
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Surface
import androidx.compose.ui.semantics.Role
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.key
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ArrowBackIosNew
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.HighlightOff
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.json.JSONArray

private val DANGER = Color(0xFFE5534B)

@Composable
private fun rootBg() = MaterialTheme.colorScheme.background

/* ---------- schermata principale: tre icone in basso ---------- */

@Composable
fun MainScreen(store: Store, push: (Screen) -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(4) }
    val cs = MaterialTheme.colorScheme
    val tabs = listOf(
        BookIcon to "Characters",
        Icons.Outlined.School to "Classes",
        Icons.Outlined.MilitaryTech to "Feats",
        Icons.Outlined.Person to "Races",
        ScrollIcon to "Spells",
        Icons.Outlined.Settings to "Settings",
    )
    Column(Modifier.fillMaxSize().background(rootBg()).statusBarsPadding()) {
        Box(Modifier.weight(1f)) {
            when (tab) {
                0 -> CharactersTab(store, push)
                1 -> LibraryTab("Classes", library(LocalContext.current).classes.map { it.name }) { push(Screen.ClassPage(it)) }
                2 -> FeatsTab(push)
                3 -> LibraryTab("Races", library(LocalContext.current).races.map { it.name }) { push(Screen.RacePage(it)) }
                4 -> SpellsTab(store, push)
                else -> SettingsTab(store)
            }
        }
        Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
            Surface(color = cs.surfaceContainerHigh, shape = CircleShape, shadowElevation = 6.dp) {
                Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    tabs.forEachIndexed { i, (icon, label) ->
                        val on = tab == i
                        Row(
                            Modifier.height(52.dp).clip(CircleShape)
                                .background(if (on) cs.primary else Color.Transparent)
                                .selectable(selected = on, role = Role.Tab) { tab = i }
                                .animateContentSize(spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow))
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val tint = if (on) cs.onPrimary else cs.onSurfaceVariant
                            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(26.dp))
                            if (on) {
                                Spacer(Modifier.width(8.dp))
                                Text(label, color = tint, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}

/* ---------- elenco spell ---------- */

@Composable
fun SpellsTab(store: Store, push: (Screen) -> Unit) {
    val fs = remember { UiMemory.filter("spells") }
    var addFor by remember { mutableStateOf<Spell?>(null) }
    val data = store.allSpells.filter { it.matches(fs.q, fs.f, store.favorites.toSet()) }
    Column(Modifier.fillMaxSize()) {
        FlatBar("Spells")
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconBtn(Icons.Outlined.NoteAdd) { push(Screen.Editor(null)) }
            OutlinedTextField(
                value = fs.q, onValueChange = { fs.q = it },
                placeholder = { Text("Search by name") },
                trailingIcon = {
                    if (fs.q.isNotEmpty()) {
                        IconBtn(Icons.Outlined.Close, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f), size = 20.dp) {
                            fs.q = ""
                        }
                    }
                },
                singleLine = true, shape = CircleShape, colors = pillColors(),
                modifier = Modifier.weight(1f),
            )
            IconBtn(
                Icons.Outlined.Tune,
                tint = if (fs.f.count > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            ) { fs.dialog = true }
        }
        if (data.isEmpty()) {
            Text(
                "No spells match your search or filters.", color = muted(),
                modifier = Modifier.fillMaxWidth().padding(32.dp), textAlign = TextAlign.Center,
            )
        }
        LazyColumn(Modifier.weight(1f)) {
            spellGroups(data) { s ->
                SpellRow(
                    s,
                    leading = { RowActionBtn(Icons.Outlined.AddCircleOutline, size = 27.dp) { addFor = s } },
                    onClick = { push(Screen.Detail(s.id)) },
                ) { Text(ordinal(s.level), fontSize = 14.sp) }
            }
        }
    }
    if (fs.dialog) FilterDialog(fs, store.allSpells, store.favorites.toSet())
    addFor?.let { AddToCharDialog(store, it) { addFor = null } }
}

/* ---------- elenco personaggi ---------- */

@Composable
fun CharactersTab(store: Store, push: (Screen) -> Unit) {
    var reorder by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    var delId by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize()) {
        FlatBar(
            "Characters",
            right = {
                Box {
                    IconBtn(Icons.Outlined.MoreHoriz) { menu = true }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(
                            text = { Text("Reorder characters") },
                            onClick = { menu = false; reorder = true },
                        )
                    }
                }
            },
        )
        // il pulsante "nuovo" sta a sinistra come nell'app di riferimento
        Row(Modifier.fillMaxWidth().padding(start = 4.dp)) {
            IconBtn(Icons.Outlined.AddCircleOutline, size = 32.dp) {
                push(Screen.CharEdit(null))
            }
            Text(
                "New character", color = muted(),
                modifier = Modifier.align(Alignment.CenterVertically),
            )
        }
        if (store.chars.isEmpty()) {
            Text(
                "No characters yet.", color = muted(),
                modifier = Modifier.fillMaxWidth().padding(32.dp), textAlign = TextAlign.Center,
            )
        }
        LazyColumn(Modifier.weight(1f)) {
            items(store.chars, key = { it.id }) { c ->
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp).clip(MaterialTheme.shapes.large)
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .clickable { push(Screen.CharScreen(c.id)) },
                ) {
                    Row(
                        Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (c.icon.isNotBlank()) {
                            Box(Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                                ClassIcon(c.icon, Color(c.color), 32.dp)
                            }
                        } else {
                            Box(
                                Modifier.size(34.dp).clip(CircleShape).background(Color(c.color)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    c.name.take(1).uppercase(), color = contrast(Color(c.color)),
                                    fontSize = 17.sp, fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        Spacer(Modifier.size(6.dp))
                        Column(Modifier.weight(1f)) {
                            Text(c.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            val sub = if (c.multi.isNotEmpty()) c.classSummary() + " · Level ${c.totalLevel()}"
                            else (if (c.cls.isBlank()) "No class" else c.cls) +
                                (if (c.subclass.isNotBlank()) "  (${c.subclass})" else "")
                            Text(sub, fontSize = 12.5.sp)
                            val raceLine = listOf(c.species, c.race).filter { it.isNotBlank() }.joinToString(" · ")
                            if (raceLine.isNotBlank()) Text(raceLine, fontSize = 12.5.sp, color = muted())
                        }
                        RowActionBtn(Icons.Outlined.HighlightOff, tint = MaterialTheme.colorScheme.onSurface, size = 21.dp) {
                            delId = c.id
                        }
                    }
                }
            }
        }
    }
    delId?.let { id ->
        val c = store.chars.firstOrNull { it.id == id }
        if (c != null) {
            AlertDialog(
                onDismissRequest = { delId = null },
                title = { Text("Delete this character?") },
                text = { Text(c.name) },
                confirmButton = { TextButton(onClick = { delId = null; store.deleteChar(id) }) { Text("Delete") } },
                dismissButton = { TextButton(onClick = { delId = null }) { Text("Cancel") } },
            )
        }
    }
    if (reorder) {
        AlertDialog(
            onDismissRequest = { reorder = false },
            title = { Text("Reorder characters") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    store.chars.forEachIndexed { i, ch ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(ch.name.ifBlank { "(no name)" }, Modifier.weight(1f), fontSize = 18.sp, maxLines = 1)
                            IconBtn(Icons.Outlined.KeyboardArrowUp, tint = if (i > 0) MaterialTheme.colorScheme.onSurface else muted()) {
                                store.moveChar(ch.id, -1)
                            }
                            IconBtn(Icons.Outlined.KeyboardArrowDown, tint = if (i < store.chars.size - 1) MaterialTheme.colorScheme.onSurface else muted()) {
                                store.moveChar(ch.id, 1)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { reorder = false }) { Text("Done") } },
        )
    }
}

/* ---------- impostazioni ---------- */

@Composable
fun SettingsTab(store: Store) {
    val ctx = LocalContext.current
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            try {
                val text = uri.readText()
                val arr = JSONArray(text)
                val list = (0 until arr.length()).map { spellFromJson(arr.getJSONObject(it)) }
                store.importSpells(list)
                Toast.makeText(ctx, "${list.size} spells imported", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(ctx, "Invalid file: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
    fun exportSpells(name: String) = compat.exportFile(name, store.exportJson()) { ok ->
        Toast.makeText(ctx, if (ok) "Export complete" else "Export failed", Toast.LENGTH_LONG).show()
    }
    fun exportCharacters(name: String) = compat.exportFile(name, store.exportBackup()) { ok ->
        Toast.makeText(ctx, if (ok) "Backup saved (${store.chars.size} characters)" else "Backup failed", Toast.LENGTH_LONG).show()
    }
    val backupImport = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            try {
                val text = uri.readText()
                val (n, sp) = store.importBackup(text)
                Toast.makeText(ctx, "Restored $n characters and $sp custom spells", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(ctx, "Invalid backup: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
    Column(Modifier.fillMaxSize()) {
        FlatBar("Settings")
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
            SectionTitle("App color")
            ColorPicker(store.accent) { store.setAccentColor(it) }
            Spacer(Modifier.height(8.dp))
            SwitchRow("Dark theme", store.dark) { store.setDarkTheme(it) }

            Spacer(Modifier.height(20.dp))
            SectionTitle("Import spells")
            Text(
                "Pick a .json file with a list of spells. Fields: name, book, level, school, castingTime, range, " +
                    "components, duration, ritual, concentration, classes, damage, save, text.",
                color = muted(), modifier = Modifier.padding(bottom = 8.dp),
            )
            Button(onClick = { importLauncher.launch(arrayOf("*/*")) }) { Text("Import from file") }

            Spacer(Modifier.height(20.dp))
            SectionTitle("Export your spells")
            Text(
                "Save your ${store.custom.size} custom spells to a .json file.",
                color = muted(), modifier = Modifier.padding(bottom = 8.dp),
            )
            OutlinedButton(onClick = {
                if (store.custom.isEmpty()) {
                    Toast.makeText(ctx, "No custom spells to export", Toast.LENGTH_SHORT).show()
                } else {
                    exportSpells("mirabila-spell.json")
                }
            }) { Text("Export to file") }

            Spacer(Modifier.height(20.dp))
            SectionTitle("Backup characters")
            Text(
                "Save all your characters, with their custom spells and favourites, to a file, and restore " +
                    "them here or on another device. Restoring replaces characters with the same ID and adds the others.",
                color = muted(), modifier = Modifier.padding(bottom = 8.dp),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    if (store.chars.isEmpty()) {
                        Toast.makeText(ctx, "No characters to back up", Toast.LENGTH_SHORT).show()
                    } else {
                        exportCharacters("mirabila-characters-backup.json")
                    }
                }) { Text("Export backup") }
                OutlinedButton(onClick = { backupImport.launch(arrayOf("*/*")) }) { Text("Import backup") }
            }

            Spacer(Modifier.height(24.dp))
            BackupFileSection(store)

            Spacer(Modifier.height(32.dp))
            Text(
                "Built-in spells and conditions come from the Homebrewery documents provided by the user. " +
                    "Their content may be owned by Wizards of the Coast and other publishers; this app is for " +
                    "personal use and is not affiliated with them.",
                fontSize = 12.sp, color = muted(),
            )
        }
    }
}

/* ---------- dettaglio spell ---------- */

@Composable
fun DetailScreen(store: Store, id: String, push: (Screen) -> Unit, pop: () -> Unit) {
    val spell = store.allSpells.firstOrNull { it.id == id }
    if (spell == null) {
        LaunchedEffect(Unit) { pop() }
        return
    }
    var confirm by remember { mutableStateOf(false) }
    var adding by remember { mutableStateOf(false) }
    var scaleIdx by rememberSaveable { mutableIntStateOf(0) }
    val scale = listOf(1f, 1.15f, 1.3f)[scaleIdx]
    // nel tema scuro la pagina della descrizione ha uno sfondo un filo più chiaro
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val pageBg = if (dark) MaterialTheme.colorScheme.surfaceContainer else rootBg()
    Column(Modifier.fillMaxSize().background(pageBg).statusBarsPadding().navigationBarsPadding()) {
        FlatBar(
            "", onBack = pop,
            right = {
                val fav = spell.id in store.favorites
                IconBtn(
                    if (fav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    size = 32.dp,
                ) { store.toggleFavorite(spell.id) }
                TextButton(onClick = { scaleIdx = (scaleIdx + 1) % 3 }) { Text("aA", fontSize = 20.sp) }
                IconBtn(Icons.Outlined.AddCircleOutline, size = 32.dp) { adding = true }
            },
        )
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text(
                spell.name, fontSize = (21 * scale).sp, color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 16.dp),
            )
            LabelValue("Level", spell.level.toString(), scale)
            LabelValue("School", spell.school, scale)
            LabelValue("Casting time", spell.castingTime, scale)
            LabelValue("Range", spell.range, scale)
            LabelValue("Components", spell.components, scale)
            LabelValue("Duration", spell.duration, scale)
            LabelValue("Classes", spell.classes.joinToString(", "), scale)
            if (spell.ritual) LabelValue("Ritual", "Yes", scale)
            SpellText(spell.text, scale)
            spell.stats.forEach { st ->
                Spacer(Modifier.height(16.dp))
                StatBlockImage(st)
            }
            spell.statText.forEach { st ->
                Spacer(Modifier.height(16.dp))
                StatBlockText(st)
            }
            conditionsIn(spell.text).forEach { cd ->
                Spacer(Modifier.height(20.dp))
                Text(
                    cd.name, fontSize = (16.5 * scale).sp, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(4.dp))
                Text(cd.text, fontSize = (15.5 * scale).sp, lineHeight = (19 * scale).sp)
            }

            Spacer(Modifier.height(28.dp))
            if (!spell.custom) {
                OutlinedButton(
                    onClick = {
                        val n = store.copySpell(spell)
                        push(Screen.Editor(n.id))
                    },
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Create your own copy of this spell") }
            } else {
                OutlinedButton(
                    onClick = { push(Screen.Editor(spell.id)) },
                    shape = CircleShape, modifier = Modifier.fillMaxWidth(),
                ) { Text("Edit") }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { confirm = true },
                    shape = CircleShape, modifier = Modifier.fillMaxWidth(),
                ) { Text("Delete spell", color = DANGER) }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    if (adding) AddToCharDialog(store, spell) { adding = false }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Delete this spell?") },
            text = { Text(spell.name) },
            confirmButton = {
                TextButton(onClick = { confirm = false; store.deleteSpell(spell.id); pop() }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } },
        )
    }
}

/* ---------- creazione e modifica spell ---------- */

@Composable
fun EditorScreen(store: Store, id: String?, pop: () -> Unit) {
    val ctx = LocalContext.current
    val existing = if (id == null) null else store.custom.firstOrNull { it.id == id }
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var levelText by remember { mutableStateOf(existing?.level?.toString() ?: "") }
    var school by remember { mutableStateOf(existing?.school ?: "") }
    var castingTime by remember { mutableStateOf(existing?.castingTime ?: "") }
    var range by remember { mutableStateOf(existing?.range ?: "") }
    var components by remember { mutableStateOf(existing?.components ?: "") }
    var duration by remember { mutableStateOf(existing?.duration ?: "") }
    var classes by remember { mutableStateOf(existing?.classes?.toSet() ?: emptySet()) }
    var damage by remember { mutableStateOf(existing?.damage?.toSet() ?: emptySet()) }
    var save by remember { mutableStateOf(existing?.save ?: "") }
    var ritual by remember { mutableStateOf(existing?.ritual ?: false) }
    var conc by remember { mutableStateOf(existing?.concentration ?: false) }
    var text by remember { mutableStateOf(existing?.text ?: "") }
    var picker by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().background(rootBg()).statusBarsPadding().navigationBarsPadding().imePadding()) {
        FlatBar(if (existing != null) "Edit your Spell" else "Create your own Spell", onBack = pop)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            PillField("Name", name) { name = it }
            PillField("Level", levelText, KeyboardType.Number) { levelText = it.filter { c -> c.isDigit() }.take(1) }
            PillPick(school, "Choose a School") { picker = "school" }
            SwitchRow("Ritual", ritual) { ritual = it }
            SwitchRow("Concentration", conc) { conc = it }
            PillField("Casting time", castingTime) { castingTime = it }
            PillField("Range", range) { range = it }
            PillField("Components", components) { components = it }
            PillField("Duration", duration) { duration = it }
            PillPick(classes.joinToString(", "), "Choose Classes") { picker = "classes" }
            PillPick(damage.joinToString(", "), "Choose Damage Types") { picker = "damage" }
            PillPick(save, "Choose Saving Throw") { picker = "save" }
            OutlinedTextField(
                value = text, onValueChange = { text = it },
                placeholder = { Text("Description") },
                shape = RoundedCornerShape(24.dp), colors = pillColors(), minLines = 6,
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    if (name.isBlank()) {
                        Toast.makeText(ctx, "Enter a name for the spell", Toast.LENGTH_SHORT).show()
                    } else {
                        val s = Spell(
                            id = existing?.id ?: newId(),
                            name = name.trim(), level = levelText.toIntOrNull()?.coerceIn(0, 9) ?: 0,
                            book = existing?.book ?: "", school = school,
                            castingTime = castingTime.trim().ifBlank { "1 action" }, range = range.trim(),
                            components = components.trim(), duration = duration.trim(),
                            ritual = ritual, concentration = conc,
                            classes = classes.toList(), damage = damage.toList(), save = save,
                            stats = existing?.stats ?: emptyList(),
                            statText = existing?.statText ?: emptyList(),
                            text = text, custom = true,
                        )
                        if (existing != null) store.updateSpell(s) else store.addSpell(s)
                        pop()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) { Text("Save", fontSize = 18.sp) }
            Spacer(Modifier.height(24.dp))
        }
    }
    when (picker) {
        "school" -> PickDialog("School", SCHOOLS, setOf(school), false,
            onDone = { school = it.firstOrNull() ?: ""; picker = null }, onDismiss = { picker = null })
        "classes" -> PickDialog("Classes", CLASSES, classes, true,
            onDone = { classes = it; picker = null }, onDismiss = { picker = null })
        "damage" -> PickDialog("Damage types", DAMAGE_TYPES, damage, true,
            onDone = { damage = it; picker = null }, onDismiss = { picker = null })
        "save" -> PickDialog("Saving throw", SAVES, setOf(save), false,
            onDone = { save = it.firstOrNull() ?: ""; picker = null }, onDismiss = { picker = null })
    }
}

/* ---------- scheda personaggio ---------- */

@Composable
fun CharacterScreen(store: Store, id: String, push: (Screen) -> Unit, pop: () -> Unit) {
    val base = MaterialTheme.colorScheme
    val col = store.chars.firstOrNull { it.id == id }?.let { Color(it.color) } ?: base.primary
    val scheme = expressiveScheme(col, store.dark)
    val card = lerp(scheme.background, col, if (store.dark) 0.26f else 0.18f)
    MaterialTheme(colorScheme = scheme) {
        CompositionLocalProvider(LocalSpellCardColor provides card) { CharacterScreenBody(store, id, push, pop) }
    }
}

@Composable
private fun CharacterScreenBody(store: Store, id: String, push: (Screen) -> Unit, pop: () -> Unit) {
    val c = store.chars.firstOrNull { it.id == id }
    if (c == null) {
        LaunchedEffect(Unit) { pop() }
        return
    }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var slotsOpen by rememberSaveable { mutableStateOf(true) }
    var showStats by rememberSaveable { mutableStateOf(true) }
    var menu by remember { mutableStateOf(false) }
    var dialog by remember { mutableStateOf<String?>(null) }
    var slotEdit by remember { mutableStateOf<Int?>(null) }
    var slotTaps by remember { mutableIntStateOf(0) }
    LaunchedEffect(slotEdit, slotTaps) {
        if (slotEdit != null) {
            delay(3000)
            slotEdit = null
        }
    }
    val fs = remember(id) { UiMemory.filter("char-$id") }
    val color = Color(c.color)
    val fg = contrast(color)
    val ctx = LocalContext.current
    val all = store.allSpells

    val sd = store.subclassData
    val entries = c.entries()
    var dialogIdx by remember { mutableStateOf(0) }
    var boxIdx by remember { mutableStateOf(0) }
    var pendingAdd by remember { mutableStateOf<Pair<String, Boolean>?>(null) } // (id spell, true = Known / false = Prepared)
    /** Multiclasse: aggiungendo una spell a Known/Prepared si sceglie con quale classe. */
    fun addOrToggle(id: String, known: Boolean) {
        val on = if (known) id in c.known else id in c.prepared
        if (!on && c.multi.isNotEmpty() && c.spellClass[id] == null && id !in sd.granted(c)) pendingAdd = id to known
        else if (known) store.toggleKnown(c.id, id) else store.togglePrepared(c.id, id)
    }
    val granted = sd.granted(c) // id spell -> "Classe (Sottoclasse)", sempre preparate/conosciute
    var variantDialog by remember { mutableStateOf(-1) }
    var showProdigy by remember { mutableStateOf(false) }
    val base = when (tab) {
        0 -> (granted.keys + c.known).distinct().mapNotNull { sid -> all.firstOrNull { it.id == sid } }
        1 -> c.prepared.distinct().mapNotNull { sid -> all.firstOrNull { it.id == sid } }
        else -> sd.classTab(c, all)
    }
    val data = base.filter { it.matches(fs.q, fs.f, store.favorites.toSet()) }

    Column(Modifier.fillMaxSize().background(rootBg()).navigationBarsPadding()) {
        Spacer(Modifier.fillMaxWidth().background(color).windowInsetsTopHeight(WindowInsets.statusBars))
        CollapsingColumn(
            header = {
                Column(Modifier.fillMaxWidth().background(color).padding(bottom = 8.dp)) {
                    Row(Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                            IconBtn(Icons.Outlined.ArrowBackIosNew, tint = fg, size = 24.dp) { pop() }
                        }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(c.name, color = fg, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            val subtitle = if (c.cls.isBlank()) "No class · Level ${c.level}" else if (c.multi.isEmpty())
                                c.cls + (if (c.subclass.isNotBlank()) "  (${c.subclass})" else "") + " · Level ${c.level}"
                            else c.classSummary() + " · Level ${c.totalLevel()}"
                            Text(subtitle, color = fg, fontSize = 11.sp, maxLines = 1)
                        }
                        Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                            IconBtn(Icons.Outlined.MoreHoriz, tint = fg) { menu = true }
                            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                                DropdownMenuItem(text = { Text("Edit character") },
                                    onClick = { menu = false; push(Screen.CharEdit(c.id)) })
                                if (entries.any { it.cls in SHORT_REST_CLASSES }) {
                                    DropdownMenuItem(text = { Text("Short rest") },
                                        onClick = { menu = false; store.updateChar(c.shortRest()) })
                                }
                                DropdownMenuItem(text = { Text("Long rest") },
                                    onClick = { menu = false; store.updateChar(c.longRest()) })
                            }
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth().clickable { slotsOpen = !slotsOpen }.padding(top = 20.dp, bottom = 6.dp),
                        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Spell Slots", color = fg, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Icon(
                            if (slotsOpen) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                            contentDescription = null, tint = fg, modifier = Modifier.size(22.dp),
                        )
                    }
                    if (slotsOpen) {
                        Row(
                            Modifier.fillMaxWidth().clickable { dialog = "slots" }.padding(horizontal = 11.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.width(35.dp)) {
                                Text("Level", color = fg, fontSize = 13.sp, lineHeight = 16.sp, maxLines = 1, softWrap = false)
                                Text("Slot", color = fg, fontSize = 13.sp, lineHeight = 16.sp)
                            }
                            (1..9).forEach { lv ->
                                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("$lv", color = fg, fontSize = 14.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold)
                                    Text("${c.slotsMax[lv - 1]}", color = fg, fontSize = 14.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        // icona cliccabile senza il riquadro minimo di 48dp di IconButton: avvicina l'occhio a "Reset used slots"
                        Icon(
                            if (showStats) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = null, tint = fg,
                            modifier = Modifier.padding(end = 10.dp, top = 5.dp, bottom = 0.dp).size(22.dp)
                                .clickable { showStats = !showStats },
                        )
                    }
                    if (showStats) {
                        val ei = boxIdx.coerceIn(0, entries.size - 1)
                        val v = entries[ei]
                        val hasRes = resourceName(v.cls).isNotEmpty()
                        val n = if (hasRes) 4 else 3
                        if (entries.size > 1) {
                            Text(
                                "${v.cls.ifBlank { "No class" }} ${v.level}", color = fg, fontSize = 14.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 2.dp),
                            )
                        }
                        Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (entries.size > 1) {
                                IconBtn(Icons.Outlined.ChevronLeft, tint = fg, size = 32.dp) {
                                    boxIdx = (ei - 1 + entries.size) % entries.size
                                }
                            } else Spacer(Modifier.width(14.dp))
                            BoxWithConstraints(Modifier.weight(1f)) {
                                val w = minOf(96.dp, (maxWidth - 8.dp * (n - 1)) / n)
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                ) {
                                    val box = Modifier.width(w).heightIn(min = 68.dp)
                                    if (v.cls in KNOWN_CASTERS) {
                                        StatBox("${v.knownCount}", "Spells known", fg, box) { dialogIdx = ei; dialog = "knownCount" }
                                    } else {
                                        StatBox("${v.preparedCount}", "Spells prepared", fg, box) { dialogIdx = ei; dialog = "preparedCount" }
                                    }
                                    StatBox("${v.attackBonus}", "Spells attack", fg, box) { dialogIdx = ei; dialog = "atk" }
                                    StatBox("${v.saveDc}", "Spells save DC", fg, box) { dialogIdx = ei; dialog = "dc" }
                                    if (hasRes) {
                                        StatBox(
                                            "${(v.resMax - v.resUsed).coerceAtLeast(0)}",
                                            resourceName(v.cls), fg, box,
                                        ) { dialogIdx = ei; dialog = "res" }
                                    }
                                }
                            }
                            if (entries.size > 1) {
                                IconBtn(Icons.Outlined.ChevronRight, tint = fg, size = 32.dp) {
                                    boxIdx = (ei + 1) % entries.size
                                }
                            } else Spacer(Modifier.width(14.dp))
                        }
                    }
                }
            },
        ) {
            val lib = library(ctx)
            val extra = (entries.map { it.cls }.filter { it.isNotBlank() } +
                listOfNotNull(c.species.takeIf { lib.race(it) != null })).distinct()
            val labels = listOf("Known", "Prepared", "Class spells") + extra +
                (if (c.feats.isEmpty()) emptyList() else listOf("Feats"))
            if (tab >= labels.size) tab = 0
            // ogni scheda occupa un terzo dello schermo, come quando erano solo tre
            val tabWidth = (LocalConfiguration.current.screenWidthDp / 3).dp
            Row(Modifier.fillMaxWidth().background(color).horizontalScroll(rememberScrollState())) {
                labels.forEachIndexed { i, label ->
                    Column(
                        Modifier.width(tabWidth).clickable { tab = i }.padding(top = 15.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            label, color = fg, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1,
                            overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 6.dp),
                        )
                        Box(Modifier.fillMaxWidth().height(3.dp).background(if (tab == i) fg else Color.Transparent))
                    }
                }
            }
            if (tab > 2) SheetFeatures(c, labels[tab], push, Modifier.weight(1f))
            else LazyColumn(Modifier.weight(1f)) {
                if (tab != 2) {
                    entries.forEachIndexed { ei, v ->
                        val vs = sd.of(v)
                        if (vs != null && vs.variants.isNotEmpty()) {
                            item(key = "variant$ei") {
                                Row(
                                    Modifier.fillMaxWidth().clickable { variantDialog = ei }.padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
                                ) {
                                    Text("${vs.variantLabel}: ", fontSize = 20.sp)
                                    Text(
                                        sd.variantOf(v, vs) ?: "", fontSize = 20.sp, fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                            }
                        }
                    }
                }
                item(key = "filters") {
                    Text(
                        if (fs.f.count > 0 || fs.q.isNotBlank()) "Filters (${fs.f.count + if (fs.q.isNotBlank()) 1 else 0})" else "Filters",
                        fontSize = 15.sp, textDecoration = TextDecoration.Underline, textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().clickable { fs.dialog = true }.padding(vertical = 11.dp),
                    )
                }
                if (data.isEmpty()) {
                    item(key = "empty") {
                        Text(
                            when {
                                tab == 2 && c.entries().all { it.cls.isBlank() } -> "Set a class for this character (menu ••• > Edit character)."
                                tab == 0 -> "No known spells yet. Add them from the Class spells tab or with + in the Spells list."
                                tab == 1 -> "No prepared spells yet."
                                else -> "No spells match your filters."
                            },
                            color = muted(), textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                        )
                    }
                }
                spellGroups(
                    data,
                    slotCount = { lv -> if (tab != 2 && lv in 1..9) c.slotsMax[lv - 1] else 0 },
                    slotExpanded = { lv -> slotEdit == lv },
                    onSlotToggle = { lv ->
                        slotEdit = if (slotEdit == lv) null else lv
                        slotTaps++
                    },
                    slotPips = { lv, big ->
                        val max = c.slotsMax[lv - 1]
                        val used = c.slotsUsed[lv - 1]
                        Row(horizontalArrangement = Arrangement.spacedBy(if (big) 12.dp else 7.dp)) {
                            for (i in 0 until max) {
                                val filled = i < used
                                if (big) {
                                    Pip(filled, color, 26.dp) {
                                        val nu = (if (filled) used - 1 else used + 1).coerceIn(0, max)
                                        store.updateChar(
                                            c.copy(slotsUsed = c.slotsUsed.toMutableList().also { it[lv - 1] = nu })
                                        )
                                        slotTaps++
                                    }
                                } else {
                                    Pip(filled, MaterialTheme.colorScheme.onPrimaryContainer, 17.dp) {
                                        slotEdit = lv
                                        slotTaps++
                                    }
                                }
                            }
                        }
                    },
                ) { s ->
                    SpellRow(
                        s,
                        fromClass = if (tab != 2 && c.spellClass[s.id] == OTHER_SOURCE) OTHER_SOURCE
                        else entries.firstOrNull { spellListClass(it) in s.classes }?.cls
                            ?: (if (tab == 2) entries.firstOrNull { it.cls.isNotBlank() }?.cls else "Other"),
                        chosenClass = if (tab == 2 || s.id in granted) null else c.spellClass[s.id]?.takeIf { it != OTHER_SOURCE }?.let { it to (tab == 0) },
                        grantNote = if (tab != 0) null else granted[s.id]?.let { it to (it.substringBefore(" (") in KNOWN_CASTERS || raceNamed(it) != null || it.startsWith("Ritual Caster")) },
                        onClick = { push(Screen.Detail(s.id, id)) },
                    ) {
                        Text(ordinal(s.level), fontSize = 14.sp, modifier = Modifier.align(Alignment.End))
                        when (tab) {
                            0 -> {
                                PillToggle("Prepared", s.id in c.prepared, color) { addOrToggle(s.id, false) }
                                RowActionBtn(Icons.Outlined.HighlightOff, tint = MaterialTheme.colorScheme.onSurface, size = 19.dp) {
                                    if (s.id in granted) store.updateChar(c.copy(hidden = c.hidden + s.id, known = c.known - s.id, prepared = c.prepared - s.id))
                                    else store.toggleKnown(c.id, s.id)
                                }
                            }
                            1 -> RowActionBtn(Icons.Outlined.HighlightOff, tint = MaterialTheme.colorScheme.onSurface, size = 19.dp) {
                                store.togglePrepared(c.id, s.id)
                            }
                            else -> {
                                PillToggle("Known", s.id in c.known, color) { addOrToggle(s.id, true) }
                                PillToggle("Prepared", s.id in c.prepared, color) { addOrToggle(s.id, false) }
                            }
                        }
                    }
                }
                // Prodigy: spell della scuola scelta (fino al 2° livello), in fondo a Known
                if (tab == 0 && "Prodigy" in c.feats && c.prodigySchool.isNotBlank()) {
                    item(key = "prodigy") {
                        Text(
                            "Prodigy: ${c.prodigySchool} spells " + if (showProdigy) "▲" else "▼",
                            fontSize = 17.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().clickable { showProdigy = !showProdigy }.padding(vertical = 14.dp),
                        )
                    }
                    if (showProdigy) {
                        val school = all.filter { it.level <= 2 && it.school.contains(c.prodigySchool, true) }
                            .sortedWith(compareBy({ it.level }, { it.name }))
                        items(school, key = { "prodigy-" + it.id }) { s ->
                            SpellRow(
                                s, fromClass = "Prodigy", chosenClass = null, grantNote = null,
                                onClick = { push(Screen.Detail(s.id, id)) },
                            ) {
                                Text(ordinal(s.level), fontSize = 14.sp, modifier = Modifier.align(Alignment.End))
                            }
                        }
                    }
                }
            }
        }
    }

    if (fs.dialog) FilterDialog(fs, base, store.favorites.toSet())
    pendingAdd?.let { (sid, known) ->
        ClassChoiceDialog(c, all.firstOrNull { it.id == sid }?.name ?: "", onPick = { cls ->
            if (known) store.toggleKnown(c.id, sid, cls) else store.togglePrepared(c.id, sid, cls)
            pendingAdd = null
        }, onDismiss = { pendingAdd = null })
    }
    if (variantDialog >= 0 && variantDialog < entries.size) {
        val vi = variantDialog
        val vv = entries[vi]
        val vs = sd.of(vv)
        if (vs != null && vs.variants.isNotEmpty()) {
            PickDialog(vs.variantLabel, vs.variants, setOf(sd.variantOf(vv, vs) ?: ""), false,
                onDone = { sel ->
                    sel.firstOrNull()?.let { store.updateChar(c.putEntry(vi, vv.copy(variant = it))) }
                    variantDialog = -1
                },
                onDismiss = { variantDialog = -1 })
        } else variantDialog = -1
    }

    val cv = c.asEntry(dialogIdx)
    when (dialog) {
        "dc" -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text("Spell save DC") },
            text = {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Stepper("Spell save DC", cv.saveDc, 0, 30) { store.updateChar(c.putEntry(dialogIdx, cv.copy(saveDc = it))) }
                }
            },
            confirmButton = { TextButton(onClick = { dialog = null }) { Text("Done") } },
        )
        "knownCount" -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text("Spells known") },
            text = {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Stepper("Spells known", cv.knownCount, 0, 99) { store.updateChar(c.putEntry(dialogIdx, cv.copy(knownCount = it))) }
                }
            },
            confirmButton = { TextButton(onClick = { dialog = null }) { Text("Done") } },
        )
        "preparedCount" -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text("Spells prepared") },
            text = {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Stepper("Spells prepared", cv.preparedCount, 0, 99) { store.updateChar(c.putEntry(dialogIdx, cv.copy(preparedCount = it))) }
                }
            },
            confirmButton = { TextButton(onClick = { dialog = null }) { Text("Done") } },
        )
        "atk" -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text("Spell attack bonus") },
            text = {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Stepper("Spell attack bonus", cv.attackBonus, -5, 20, signed = true) {
                        store.updateChar(c.putEntry(dialogIdx, cv.copy(attackBonus = it)))
                    }
                }
            },
            confirmButton = { TextButton(onClick = { dialog = null }) { Text("Done") } },
        )
        "slots" -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text("Spell slots") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    (1..9).forEach { lv ->
                        val max = c.slotsMax[lv - 1]
                        val used = c.slotsUsed[lv - 1]
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Level $lv", Modifier.weight(1f), fontSize = 17.sp)
                            RoundBtn("−", size = 34.dp) {
                                val nm = (max - 1).coerceAtLeast(0)
                                store.updateChar(
                                    c.copy(
                                        slotsMax = c.slotsMax.toMutableList().also { it[lv - 1] = nm },
                                        slotsUsed = c.slotsUsed.toMutableList().also { it[lv - 1] = minOf(used, nm) },
                                    )
                                )
                            }
                            Text("$max", Modifier.width(40.dp), textAlign = TextAlign.Center, fontSize = 20.sp)
                            RoundBtn("+", size = 34.dp) {
                                val nm = (max + 1).coerceAtMost(9)
                                store.updateChar(c.copy(slotsMax = c.slotsMax.toMutableList().also { it[lv - 1] = nm }))
                            }
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    store.updateChar(c.copy(slotsMax = c.autoSlots(), slotsUsed = List(9) { 0 }))
                }) { Text("Auto") }
            },
            confirmButton = { TextButton(onClick = { dialog = null }) { Text("Done") } },
        )
        "res" -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text(resourceName(cv.cls)) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    if (usesCounter(cv.cls)) {
                        val cur = (cv.resMax - cv.resUsed).coerceAtLeast(0)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            RoundBtn("−", filled = true) { if (cur > 0) store.updateChar(c.putEntry(dialogIdx, cv.copy(resUsed = cv.resUsed + 1))) }
                            Text("$cur / ${cv.resMax}", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                            RoundBtn("+", filled = true) { if (cv.resUsed > 0) store.updateChar(c.putEntry(dialogIdx, cv.copy(resUsed = cv.resUsed - 1))) }
                        }
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            for (i in 0 until cv.resMax) {
                                val filled = i < cv.resUsed
                                Pip(filled, color, 34.dp) {
                                    val nu = (if (filled) cv.resUsed - 1 else cv.resUsed + 1).coerceIn(0, cv.resMax)
                                    store.updateChar(c.putEntry(dialogIdx, cv.copy(resUsed = nu)))
                                }
                            }
                        }
                        if (cv.resMax == 0) Text("No uses set.", color = muted())
                    }
                    Spacer(Modifier.height(16.dp))
                    Stepper(if (usesCounter(cv.cls)) "Max points" else "Max uses", cv.resMax, 0, 30) {
                        store.updateChar(c.putEntry(dialogIdx, cv.copy(resMax = it, resUsed = minOf(cv.resUsed, it))))
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    store.updateChar(c.putEntry(dialogIdx, cv.copy(resMax = autoResMax(cv.cls, cv.level), resUsed = 0)))
                }) { Text("Auto") }
            },
            confirmButton = { TextButton(onClick = { dialog = null }) { Text("Done") } },
        )
    }
}

@Composable
private fun StatBox(value: String, label: String, fg: Color, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(22.dp))
            .background(fg.copy(alpha = 0.14f))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, color = fg, fontSize = 26.sp, lineHeight = 30.sp, maxLines = 1)
            Text(label, color = fg, fontSize = 11.sp, textAlign = TextAlign.Center, lineHeight = 13.sp, maxLines = 2)
        }
    }
}

/* ---------- modifica personaggio ---------- */

private val STYLE_CANTRIPS = setOf("Blessed Warrior", "Druidic Warrior")

@Composable
fun CharEditScreen(store: Store, id: String?, pop: () -> Unit) {
    val ctx = LocalContext.current
    val isNew = id == null
    var draft by remember { mutableStateOf(store.draftChar()) }
    val existing = if (id == null) null else store.chars.firstOrNull { it.id == id }
    if (!isNew && existing == null) {
        LaunchedEffect(Unit) { pop() }
        return
    }
    val c = existing ?: draft
    fun upd(n: GameChar) {
        if (isNew) draft = n else store.updateChar(n)
    }
    var confirm by remember { mutableStateOf(false) }
    var addingFeat by remember { mutableStateOf(0) } // 1 = normale, 2 = di ambientazione
    /** Applica una modifica e tiene aggiornati slot e risorse automatici (se non erano stati modificati a mano). */
    fun commit(old: GameChar, n0: GameChar) {
        var n = n0
        if (old.slotsMax == old.autoSlots() || old.slotsMax.all { it == 0 }) {
            val na = n.autoSlots()
            n = n.copy(slotsMax = na, slotsUsed = old.slotsUsed.mapIndexed { i, u -> minOf(u, na[i]) })
        }
        val oe = old.entries()
        for (i in 0 until n.entryCount()) {
            val nv = n.asEntry(i)
            val ov = oe.getOrNull(i)
            if (ov == null || ov.resMax == autoResMax(ov.cls, ov.level)) {
                val r = autoResMax(nv.cls, nv.level)
                n = n.putEntry(i, nv.copy(resMax = r, resUsed = minOf(nv.resUsed, r)))
            }
        }
        upd(n)
    }
    @Composable
    fun PickMenu(p: SpellPick) {
                val options = p.options(store.allSpells).sortedWith(compareBy({ it.level }, { it.name }))
                val free = p.count == UNLIMITED
                val label = { s: Spell -> if (free || p.title == "Spirit Session" || p.title == SPELL_STORING) "${ordinal(s.level)} · ${s.name}" else s.name }
                val current = options.filter { it.id in c.picks[p.key].orEmpty() }
                DropPick(
                    if (current.isEmpty()) "" else "${p.title}: ${current.joinToString { it.name }}",
                    "${p.source} - ${p.title}" + if (free) "" else " (${p.count})",
                    options.map(label), current.map(label).toSet(), multi = p.count > 1,
                    header = if ("Magical Secrets" !in p.title) null else { name ->
                        val level = options.firstOrNull { label(it) == name }?.level ?: 0
                        if (level == 0) "Cantrips" else "${ordinal(level)} level"
                    },
                ) { sel ->
                    if (sel.size > p.count) Toast.makeText(ctx, "Max ${p.count}", Toast.LENGTH_SHORT).show()
                    else {
                        val ids = sel.mapNotNull { n -> options.firstOrNull { label(it) == n }?.id }
                        upd(c.copy(picks = c.picks + (p.key to ids), hidden = c.hidden - ids.toSet()))
                    }
                }
            }
    @Composable
    fun Technique(key: String) {
        if (!c.hasTechnique(key)) return
        val options = library(ctx).maneuvers().map { it.title }
        val chosen = c.chosenOptions("Technique", key)
        DropPick(
            if (chosen.isEmpty()) "" else "Maneuvers: ${chosen.joinToString()}", "Superior Technique: choose maneuvers (2)",
            options, chosen.toSet(), multi = true,
        ) { sel ->
            if (sel.size > 2) Toast.makeText(ctx, "Max 2", Toast.LENGTH_SHORT).show()
            else upd(c.copy(raceChoices = c.raceChoices + ("group:Technique:$key" to sel.joinToString("\n"))))
        }
    }
    @Composable
    fun FeatOptions(feat: String) {
        val (cls, title, count) = FEAT_OPTIONS[feat] ?: return
        val group = library(ctx).classes.firstOrNull { it.name == cls }?.groups?.firstOrNull { it.title == title } ?: return
        val options = group.options.filter { it.level <= maxOf(1, c.warlockLevel()) }.map { it.title }
        val chosen = c.chosenOptions("Feat", feat).filter { it in options }
        DropPick(
            if (chosen.isEmpty()) "" else "$title: ${chosen.joinToString()}", "Choose $title ($count)",
            options, chosen.toSet(), multi = count > 1,
        ) { sel ->
            if (sel.size > count) Toast.makeText(ctx, "Max $count", Toast.LENGTH_SHORT).show()
            else upd(c.copy(raceChoices = c.raceChoices + ("group:Feat:$feat" to sel.joinToString("\n"))))
        }
        Technique("Feat:$feat")
    }
    MaterialTheme(colorScheme = expressiveScheme(Color(c.color), store.dark)) {
    Column(Modifier.fillMaxSize().background(rootBg()).statusBarsPadding().navigationBarsPadding().imePadding()) {
        FlatBar(if (isNew) "New character" else "Edit character", onBack = pop)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            PillField("Name", c.name) { upd(c.copy(name = it)) }
            c.entries().forEachIndexed { i, v ->
                if (i > 0) {
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Class ${i + 1}", Modifier.weight(1f), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        IconBtn(Icons.Outlined.HighlightOff, tint = DANGER, size = 32.dp) {
                            commit(c, c.copy(multi = c.multi.toMutableList().also { it.removeAt(i - 1) }, hidden = emptyList()))
                        }
                    }
                }
                DropPick(
                    if (v.cls.isBlank()) "" else classLabel(v.cls), "Choose a Class", CLASSES.map { classLabel(it) },
                    setOf(classLabel(v.cls)),
                ) { sel ->
                    val nc = CLASSES.firstOrNull { classLabel(it) == sel.firstOrNull() } ?: ""
                    var nv = v.copy(cls = nc)
                    var hid = c.hidden
                    if (v.subclass !in store.subclassData.namesFor(nc)) {
                        nv = nv.copy(subclass = defaultSubclassFor(nc), variant = "")
                        hid = emptyList()
                    }
                    var n = c.putEntry(i, nv).copy(hidden = hid)
                    if (i == 0 && (c.icon.isBlank() || c.icon == defaultIconFor(v.cls))) n = n.copy(icon = defaultIconFor(nc))
                    commit(c, n)
                }
                val subNames = store.subclassData.namesFor(v.cls)
                if (subNames.isEmpty()) {
                    PillField("Subclass", v.subclass) { commit(c, c.putEntry(i, v.copy(subclass = it))) }
                } else {
                    DropPick(v.subclass, "Choose a Subclass", subNames, setOf(v.subclass)) { sel ->
                        commit(c, c.putEntry(i, v.copy(subclass = sel.firstOrNull() ?: "", variant = "")).copy(hidden = emptyList()))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Stepper("Level", v.level, 1, (20 - (c.totalLevel() - v.level)).coerceAtLeast(1)) {
                        commit(c, c.putEntry(i, v.copy(level = it)))
                    }
                }
                if (i == c.entries().indexOfFirst { it.cls == v.cls }) {
                    if (v.cls == "Warlock") {
                    if (c.warlockLevel() >= 3) DropPick(c.pact, "Choose a Pact Boon", PACT_BOONS, setOf(c.pact)) { sel ->
                        upd(c.copy(pact = sel.firstOrNull() ?: "", hidden = c.hidden - spellId("Find Familiar")))
                    }
                    }
                    c.activePicks().filter { it.cls == v.cls && it.title !in STYLE_CANTRIPS }.forEach { PickMenu(it) }
                    library(ctx).classes.firstOrNull { it.name == v.cls }?.let { info ->
                        info.features.filter { it.optional && it.level <= v.level }.forEach { f ->
                            val k = optionalKey(v.cls, f.title)
                            DropPick(
                                if (k in c.raceChoices) "${f.title}: Yes" else "", "${f.title} (optional): No",
                                listOf("Yes"), if (k in c.raceChoices) setOf("Yes") else emptySet(),
                            ) { sel ->
                                upd(c.copy(raceChoices = if (sel.isEmpty()) c.raceChoices - k else c.raceChoices + (k to "Yes")))
                            }
                        }
                        info.groups.filter { it.applies(v) }.forEach { g ->
                            val limit = g.max(v.level)
                            val options = g.options.filter { it.level <= v.level }.map { it.title }
                            val chosen = c.chosenOptions(v.cls, g.title).filter { it in options }
                            DropPick(
                                if (chosen.isEmpty()) "" else "${g.title}: ${chosen.joinToString()}",
                                "Choose ${g.title} ($limit)", options, chosen.toSet(), multi = limit > 1,
                            ) { sel ->
                                val list = options.filter { it in sel }
                                if (list.size > limit) Toast.makeText(ctx, "Max $limit", Toast.LENGTH_SHORT).show()
                                else if (g.title == "Eldritch Invocations") {
                                    val ids = c.availableInvocations().filter { it.name in list && it.spell.isNotEmpty() }
                                        .map { spellId(it.spell) }.toSet()
                                    upd(c.copy(invocations = list, hidden = c.hidden - ids))
                                } else {
                                    // cambiando stile si scartano i trucchetti di quello precedente
                                    val dropped = c.activePicks()
                                        .filter { g.title == "Fighting Style" && it.cls == v.cls && it.title in STYLE_CANTRIPS && it.title !in list }
                                        .map { it.key }.toSet()
                                    upd(c.copy(
                                        raceChoices = c.raceChoices + ("group:${v.cls}:${g.title}" to list.joinToString("\n")),
                                        picks = c.picks - dropped,
                                    ))
                                }
                            }
                            if (g.title == "Fighting Style") {
                                c.activePicks().filter { it.cls == v.cls && it.title in STYLE_CANTRIPS }.forEach { PickMenu(it) }
                            }
                        }
                        info.groups.filter { it.applies(v) }.forEach { Technique("${v.cls}:${it.title}") }
                        val max = info.infusionsKnown(v.level)
                        if (max > 0) {
                            val options = info.infusionsFor(v.level)
                            val chosen = c.infusions.filter { it in options }
                            DropPick(
                                if (chosen.isEmpty()) "" else "Infusions: ${chosen.joinToString()}",
                                "Choose Infusions ($max)", options, chosen.toSet(), multi = true,
                            ) { sel ->
                                if (sel.size > max) Toast.makeText(ctx, "Max $max", Toast.LENGTH_SHORT).show()
                                else upd(c.copy(infusions = options.filter { it in sel }))
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    if (c.totalLevel() >= 20) Toast.makeText(ctx, "Total level is already 20", Toast.LENGTH_SHORT).show()
                    else commit(c, c.copy(multi = c.multi + ClassLevel("", "", 1)))
                },
                shape = CircleShape, modifier = Modifier.fillMaxWidth(),
            ) { Text("+ Add class (multiclass)") }
            if (c.multi.isNotEmpty()) {
                Text(
                    "Total level: ${c.totalLevel()}", fontSize = 20.sp, fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                )
            }
            DropPick(
                c.species, "Choose a Race", (RACES.map { it.name } + library(ctx).races.map { it.name }.filter { n -> RACES.none { it.name.startsWith("$n (") } }).distinct().sorted(), setOf(c.species),
               
            ) { sel ->
                val name = sel.firstOrNull() ?: ""
                if (name != c.species) upd(c.copy(species = name, speciesSpell = "", hidden = emptyList(), feats = c.feats.filter { featAllowed(it, name) }))
            }
            val chosen = store.allSpells.firstOrNull { it.id == c.speciesSpell }
            val racial = raceNamed(c.species)
            if (racial?.needsChoice == true) {
                val options = racial.options(store.allSpells)
                DropPick(
                    chosen?.name ?: "", "Choose a racial cantrip", options.map { it.name },
                    setOfNotNull(chosen?.name),
                ) { sel ->
                    val picked = options.firstOrNull { it.name == sel.firstOrNull() }
                    upd(c.copy(speciesSpell = picked?.id ?: "", hidden = c.hidden - setOfNotNull(picked?.id).toSet()))
                }
            }
            library(ctx).race(c.species)?.let { r ->
                r.choices.filter { it.level <= c.totalLevel() }.forEach { choice ->
                    val k = "${r.name}:${choice.key}"
                    val picked = c.raceChoices[k] ?: ""
                    DropPick(
                        if (picked.isEmpty()) "" else "${choice.title}: $picked", "Choose ${choice.title}",
                        choice.options.map { it.first }, setOf(picked),
                    ) { sel ->
                        val v = sel.firstOrNull()
                        upd(c.copy(raceChoices = if (v == null) c.raceChoices - k else c.raceChoices + (k to v)))
                    }
                }
            }
            // riepilogo sotto la razza: spell fisse e cantrip scelto
            val raceSpells = racial?.grants.orEmpty().map { Triple(it.name, it.level, false) } +
                listOfNotNull(chosen?.takeIf { racial?.needsChoice == true }?.let { Triple(it.name, 1, true) })
            if (raceSpells.isNotEmpty()) {
                Column(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceContainer).padding(horizontal = 18.dp, vertical = 12.dp),
                ) {
                    Text("Racial spells", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    raceSpells.sortedBy { it.second }.forEach { (name, level, picked) ->
                        val locked = level > c.totalLevel()
                        Text(
                            name + (if (picked) " (chosen)" else "") + (if (locked) " · from level $level" else ""),
                            fontSize = 16.sp, color = if (locked) muted() else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
            SectionTitle("Feats")
            val feats = library(ctx)
            val (setting, standard) = feats.featNames.filter { feats.compatible(c, it) }
                .partition { feats.feat(it)?.setting == true }
            fun setFeats(list: List<String>) {
                val ids = list.flatMap { featNamed(it)?.fixed.orEmpty() }.map(::spellId).toSet()
                upd(c.copy(feats = list, hidden = c.hidden - ids))
            }
            // ogni talento ha subito sotto i menù delle spell che concede
            run {
                // talento del background: senza prerequisiti di livello
                val bg = c.raceChoices["background:feat"].orEmpty()
                var adding by remember { mutableStateOf(false) }
                if (bg.isEmpty() && !adding) OutlinedButton(
                    onClick = { adding = true }, shape = CircleShape, modifier = Modifier.fillMaxWidth(),
                ) { Text("+ Add background feat") }
                else DropPick(
                    if (bg.isEmpty()) "" else "Background feat: $bg", "Choose a Background Feat",
                    standard.filter { "Level" !in feats.feat(it)?.prereq.orEmpty() && (it == bg || it !in c.feats) && it != "Prodigy" },
                    setOf(bg),
                ) { sel ->
                    val name = sel.firstOrNull()
                    adding = false
                    val list = c.feats.filter { it != bg } + listOfNotNull(name)
                    val ids = list.flatMap { featNamed(it)?.fixed.orEmpty() }.map(::spellId).toSet()
                    val choices = if (name == null) c.raceChoices - "background:feat" else c.raceChoices + ("background:feat" to name)
                    upd(c.copy(feats = list, raceChoices = choices, hidden = c.hidden - ids))
                }
                featNamed(bg)?.picks.orEmpty().forEach { PickMenu(it) }
                FeatOptions(bg)
            }
            (c.feats.filter { it != c.raceChoices["background:feat"] } + if (addingFeat > 0) listOf("") else emptyList()).forEachIndexed { i, feat ->
                key(i, feat) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) {
                            DropPick(
                                feat, "Choose a Feat", (if (if (feat.isEmpty()) addingFeat == 2 else feats.feat(feat)?.setting == true) setting else standard)
                                    .filter { it == feat || it !in c.feats }, setOf(feat),
                               
                            ) { sel ->
                                val name = sel.firstOrNull()
                                if (name == null) {
                                    // svuota il talento e lascia un menù vuoto al suo posto
                                    if (feat.isNotEmpty()) {
                                        setFeats(c.feats - feat)
                                        addingFeat = 1
                                    }
                                    return@DropPick
                                }
                                setFeats(if (feat.isEmpty()) c.feats + name else c.feats.map { if (it == feat) name else it })
                                if (feat.isEmpty()) addingFeat = 0
                            }
                        }
                        IconBtn(Icons.Outlined.HighlightOff, tint = DANGER) {
                            if (feat.isEmpty()) addingFeat = 0 else setFeats(c.feats - feat)
                        }
                    }
                    featNamed(feat)?.picks.orEmpty().forEach { PickMenu(it) }
                    FeatOptions(feat)
                    if (feat == "Prodigy") DropPick(
                        c.prodigySchool, "Prodigy: choose a school",
                        listOf("Abjuration", "Conjuration", "Divination", "Enchantment", "Evocation", "Illusion", "Necromancy", "Transmutation"),
                        setOf(c.prodigySchool),
                    ) { sel -> upd(c.copy(prodigySchool = sel.firstOrNull() ?: "")) }
                }
            }
            OutlinedButton(
                onClick = { addingFeat = 1 }, enabled = addingFeat == 0,
                shape = CircleShape, modifier = Modifier.fillMaxWidth(),
            ) { Text("+ Add feat") }
            // talenti legati a un'ambientazione specifica
            OutlinedButton(
                onClick = { addingFeat = 2 }, enabled = addingFeat == 0,
                shape = CircleShape, modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Outlined.MilitaryTech, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("+ Add setting feat")
            }
            Spacer(Modifier.height(8.dp))
            PillField("Notes", c.race) { upd(c.copy(race = it)) }
            Spacer(Modifier.height(16.dp))
            SectionTitle("Symbol")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ICON_IDS.forEach { ic ->
                    val sel = c.icon == ic
                    val shape = RoundedCornerShape(12.dp)
                    Box(
                        Modifier
                            .size(62.dp)
                            .clip(shape)
                            .then(if (sel) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, shape) else Modifier)
                            .clickable { upd(c.copy(icon = if (sel) "" else ic)) }
                            .padding(8.dp),
                        contentAlignment = Alignment.Center,
                    ) { ClassIcon(ic, Color(c.color), 46.dp) }
                }
            }
            Spacer(Modifier.height(16.dp))
            SectionTitle("Character color")
            ColorPicker(c.color) { upd(c.copy(color = it)) }
            Spacer(Modifier.height(24.dp))
            if (isNew) {
                Button(
                    onClick = {
                        if (c.name.isBlank()) {
                            Toast.makeText(ctx, "Enter a name for the character", Toast.LENGTH_SHORT).show()
                        } else {
                            store.addChar(c)
                            pop()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) { Text("Create character", fontSize = 18.sp) }
            } else {
                OutlinedButton(
                    onClick = { confirm = true }, shape = CircleShape,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Delete character", color = DANGER) }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    if (confirm && existing != null) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Delete this character?") },
            text = { Text(existing.name) },
            confirmButton = {
                TextButton(onClick = { confirm = false; store.deleteChar(existing.id); pop() }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } },
        )
    }
    }
}
