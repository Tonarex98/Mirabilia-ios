@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)

package it.vittorio.mirabilaspell

import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBackIosNew
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.roundToInt

/* ---------- colori ---------- */

fun contrast(c: Color): Color = if (c.luminance() > 0.5f) Color.Black else Color.White

@Composable
fun muted(): Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)

@Composable
fun pillColors() = OutlinedTextFieldDefaults.colors(
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
    unfocusedBorderColor = Color.Transparent,
    focusedBorderColor = MaterialTheme.colorScheme.primary,
)

/* ---------- barra superiore piatta ---------- */

@Composable
fun IconBtn(icon: ImageVector, tint: Color = MaterialTheme.colorScheme.primary, size: Dp = 28.dp, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size))
    }
}

/** Icona d'azione per le righe delle liste (X, +): piccola, senza il riquadro minimo di 48dp, con area di tocco allargata solo verso l'interno. */
@Composable
fun RowActionBtn(icon: ImageVector, tint: Color = MaterialTheme.colorScheme.primary, size: Dp = 22.dp, onClick: () -> Unit) {
    Icon(
        icon, contentDescription = null, tint = tint,
        modifier = Modifier.clickable(onClick = onClick).padding(start = 6.dp, top = 6.dp, bottom = 6.dp).size(size),
    )
}

@Composable
fun FlatBar(title: String, onBack: (() -> Unit)? = null, right: @Composable () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = CircleShape) {
                IconBtn(Icons.Outlined.ArrowBackIosNew, size = 20.dp, onClick = onBack)
            }
        }
        Text(
            title, modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
            style = if (onBack == null) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.titleLarge,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
        right()
    }
}

/* ---------- campi a pillola (come nella schermata Create your own Spell) ---------- */

@Composable
fun PillField(placeholder: String, value: String, keyboard: KeyboardType = KeyboardType.Text, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange,
        placeholder = { Text(placeholder) },
        singleLine = true, shape = RoundedCornerShape(50),
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        colors = pillColors(),
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
    )
}

@Composable
fun PillPick(text: String, placeholder: String, onClick: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = RoundedCornerShape(50),
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).height(52.dp).clickable(onClick = onClick),
    ) {
        Box(Modifier.padding(horizontal = 18.dp), contentAlignment = Alignment.CenterStart) {
            Text(
                text.ifBlank { placeholder }, color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun PickDialog(
    title: String, options: List<String>, selected: Set<String>, multi: Boolean,
    onDone: (Set<String>) -> Unit, onDismiss: () -> Unit,
) {
    var sel by remember { mutableStateOf(selected) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                options.forEach { o ->
                    Row(
                        Modifier.fillMaxWidth().clickable {
                            if (multi) sel = if (o in sel) sel - o else sel + o else onDone(setOf(o))
                        }.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (multi) {
                            Checkbox(checked = o in sel, onCheckedChange = null)
                            Spacer(Modifier.width(12.dp))
                        }
                        Text(o, fontSize = 17.sp)
                    }
                }
            }
        },
        confirmButton = { if (multi) TextButton(onClick = { onDone(sel) }) { Text("OK") } },
        dismissButton = {
            Row {
                TextButton(onClick = { onDone(emptySet()) }) { Text("Clear") }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
    )
}

/* ---------- elementi base ---------- */

@Composable
fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainer).padding(horizontal = 18.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontSize = 18.sp, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
fun LabelValue(label: String, value: String, size: Float = 1f) {
    if (value.isBlank()) return
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("$label: ") }
            append(value)
        },
        fontSize = (16 * size).sp, lineHeight = (19 * size).sp,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 14.dp, bottom = 8.dp),
    )
}

@Composable
fun RoundBtn(label: String, filled: Boolean = false, size: Dp = 36.dp, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    val shape = pressShape(source)
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(if (filled) cs.primary else cs.surfaceContainerHighest)
            .clickable(interactionSource = source, indication = LocalIndication.current, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = if (filled) cs.onPrimary else cs.onSurface, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun Pip(filled: Boolean, color: Color, size: Dp = 28.dp, onClick: () -> Unit) {
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .then(
                if (filled) Modifier.background(color)
                else Modifier.border(2.dp, color, CircleShape)
            )
            .clickable(onClick = onClick)
    )
}

@Composable
fun PillToggle(label: String, on: Boolean, color: Color, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Box(
        Modifier
            .clip(shape)
            .background(if (on) color else MaterialTheme.colorScheme.surfaceContainerHighest)
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 5.dp),
    ) {
        Text(label, fontSize = 13.5.sp, lineHeight = 17.5.sp, color = if (on) contrast(color) else MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun Stepper(label: String, value: Int, min: Int, max: Int, signed: Boolean = false, onChange: (Int) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 12.sp, color = muted())
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RoundBtn("−") { if (value > min) onChange(value - 1) }
            Text(
                if (signed && value >= 0) "+$value" else "$value",
                fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 44.dp),
            )
            RoundBtn("+") { if (value < max) onChange(value + 1) }
        }
    }
}

@Composable
fun ChipGroup(options: List<String>, selected: Set<String>, onChange: (Set<String>) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEach { o ->
            FilterChip(
                selected = o in selected,
                onClick = { onChange(if (o in selected) selected - o else selected + o) },
                label = { Text(o) },
            )
        }
    }
}

/* ---------- selettore colore: tavolozza + codice esadecimale ---------- */

@Composable
fun ColorPicker(value: Int, onChange: (Int) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PALETTE.forEach { (_, c) ->
                val sel = (value and 0xFFFFFF) == (c and 0xFFFFFF)
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(c))
                        .then(if (sel) Modifier.border(3.dp, cs.onBackground, CircleShape) else Modifier)
                        .clickable { onChange(c) }
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        var hex by remember(value) { mutableStateOf((value and 0xFFFFFF).toString(16).uppercase().padStart(6, '0')) }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = hex,
                onValueChange = { raw ->
                    val h = raw.filter { it.isDigit() || it.uppercaseChar() in 'A'..'F' }.uppercase().take(6)
                    hex = h
                    if (h.length == 6) onChange(0xFF000000.toInt() or h.toInt(16))
                },
                label = { Text("Hex color") },
                prefix = { Text("#") },
                singleLine = true,
                modifier = Modifier.width(180.dp),
            )
            Box(Modifier.size(40.dp).clip(CircleShape).background(Color(value)))
        }
    }
}

/* ---------- header che si comprime scorrendo la lista ---------- */

@Composable
fun CollapsingColumn(header: @Composable () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    var headerH by remember { mutableIntStateOf(0) }
    var offset by rememberSaveable { mutableFloatStateOf(0f) }
    val conn = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y >= 0f) return Offset.Zero
                val next = (offset + available.y).coerceIn(-headerH.toFloat(), 0f)
                val used = next - offset
                offset = next
                return Offset(0f, used)
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (available.y <= 0f) return Offset.Zero
                val next = (offset + available.y).coerceIn(-headerH.toFloat(), 0f)
                val used = next - offset
                offset = next
                return Offset(0f, used)
            }
        }
    }
    Column(Modifier.fillMaxSize().nestedScroll(conn)) {
        Box(
            Modifier.clipToBounds().layout { measurable, constraints ->
                val p = measurable.measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity))
                headerH = p.height
                val off = offset.roundToInt().coerceIn(-p.height, 0)
                layout(p.width, p.height + off) { p.placeRelative(0, off) }
            }
        ) { header() }
        content()
    }
}

/* ---------- stato e schermata dei filtri (stile app di riferimento) ---------- */

/** Conserva i filtri di ogni elenco mentre si apre la scheda di una spell e si torna indietro. */
object UiMemory {
    private val filters = mutableMapOf<String, FilterState>()
    fun filter(key: String): FilterState = filters.getOrPut(key) { FilterState() }
}

class FilterState(initial: SpellFilters = SpellFilters()) {
    var q by mutableStateOf("")
    var f by mutableStateOf(initial)
    var dialog by mutableStateOf(false)
}

private fun <T> Set<T>.toggle(v: T): Set<T> = if (v in this) this - v else this + v

@Composable
private fun FilterSection(
    title: String, count: Int, expanded: Boolean,
    onToggle: () -> Unit, onClear: () -> Unit, content: @Composable () -> Unit,
) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp).clip(MaterialTheme.shapes.medium)
            .background(LocalSpellCardColor.current.takeOrElse { MaterialTheme.colorScheme.surfaceContainer }),
    ) {
        Row(
            Modifier.fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(horizontal = 13.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title.uppercase(), fontSize = 15.sp, modifier = Modifier.weight(1f))
            if (expanded) {
                Text("Clear", fontSize = 14.sp, modifier = Modifier.clickable(onClick = onClear).padding(horizontal = 10.dp))
            }
            Text("$count", fontSize = 15.sp, modifier = Modifier.padding(horizontal = 10.dp))
            Icon(
                if (expanded) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                contentDescription = null, modifier = Modifier.size(20.dp),
            )
        }
        if (expanded) content()
    }
}

@Composable
private fun OptionRow(label: String, selected: Boolean, onClick: () -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 13.dp, vertical = 7.5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontSize = 14.5.sp, color = if (selected) primary else Color.Unspecified, modifier = Modifier.weight(1f))
        if (selected) Icon(Icons.Outlined.Check, contentDescription = null, tint = primary)
    }
}

private fun rangeKey(r: String): Triple<Int, Double, String> {
    val x = r.trim()
    if (x.equals("Self", ignoreCase = true)) return Triple(0, 0.0, x)
    if (x.equals("Touch", ignoreCase = true)) return Triple(200, 0.0, x)
    if (x.equals("Sight", ignoreCase = true)) return Triple(400, 0.0, x)
    if (x.equals("Unlimited", ignoreCase = true)) return Triple(600, 0.0, x)
    fun feet(n: String, unit: String): Double =
        (n.toDoubleOrNull() ?: 0.0) * (if (unit.lowercase().startsWith("mile")) 5280 else 1)
    Regex("^Self \\((\\d+(?:\\.\\d+)?)[- ](foot|feet|mile|miles)[- ]?([a-z]*)", RegexOption.IGNORE_CASE).find(x)?.let { m ->
        val shape = when (m.groupValues[3].lowercase()) {
            "radius" -> 1; "sphere" -> 2; "hemisphere" -> 3; "cube" -> 4; "square" -> 5
            "cylinder" -> 6; "cone" -> 7; "line" -> 8; else -> 9
        }
        return Triple(100 + shape, feet(m.groupValues[1], m.groupValues[2]), x)
    }
    Regex("^(\\d+(?:\\.\\d+)?)\\s*(feet|foot|ft|mile|miles)", RegexOption.IGNORE_CASE).find(x)?.let { m ->
        return Triple(300, feet(m.groupValues[1], m.groupValues[2]), x)
    }
    return Triple(500, 0.0, x)
}

private fun timeSecs(x: String): Long {
    val m = Regex("(\\d+)\\s*(round|minute|hour|day)", RegexOption.IGNORE_CASE).findAll(x).lastOrNull() ?: return 0L
    val unit = when (m.groupValues[2].lowercase()) { "round" -> 6L; "minute" -> 60L; "hour" -> 3600L; else -> 86400L }
    return (m.groupValues[1].toLongOrNull() ?: 0L) * unit
}

private fun durationKey(d: String): Triple<Int, Long, String> {
    val x = d.trim().lowercase()
    val cat = when {
        x.startsWith("instantaneous") -> 0
        x.startsWith("concentration") -> 2
        x.contains("until dispelled") -> 3
        x.startsWith("special") -> 4
        timeSecs(x) > 0 -> 1
        else -> 5
    }
    return Triple(cat, timeSecs(x), d)
}

private fun actionKey(a: String): Triple<Int, Long, String> {
    val x = a.trim().lowercase()
    val cat = when {
        x.startsWith("1 action") -> 0
        x.startsWith("1 bonus action") -> 1
        x.startsWith("1 reaction") -> 2
        else -> 3
    }
    return Triple(cat, timeSecs(x), a)
}

/** Ordina le voci dei filtri dalla più piccola alla più grande (Self, Self (…), Touch, feet, mile, Sight…). */
private fun sortOptions(kind: String, list: List<String>): List<String> = when (kind) {
    "range" -> list.sortedWith(compareBy({ rangeKey(it).first }, { rangeKey(it).second }, { rangeKey(it).third }))
    "duration" -> list.sortedWith(compareBy({ durationKey(it).first }, { durationKey(it).second }, { durationKey(it).third }))
    else -> list.sortedWith(compareBy({ actionKey(it).first }, { actionKey(it).second }, { actionKey(it).third }))
}

@Composable
fun FilterDialog(fs: FilterState, spells: List<Spell>, favs: Set<String>) {
    val f = fs.f
    var open by remember { mutableStateOf(setOf<String>()) }
    val found = spells.count { it.matches(fs.q, f, favs) }
    fun extra(opts: List<String>, values: List<String>): List<String> =
        opts + values.filter { v -> v.isNotBlank() && opts.none { it.equals(v, ignoreCase = true) } }.distinct().sorted()
    val close = { fs.dialog = false }

    @Composable
    fun section(title: String, count: Int, clear: () -> Unit, content: @Composable () -> Unit) {
        FilterSection(title, count, title in open, { open = open.toggle(title) }, clear, content)
    }

    Dialog(onDismissRequest = close, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(96.dp), contentAlignment = Alignment.CenterStart) {
                        Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = CircleShape) {
                            IconBtn(Icons.Outlined.ArrowBackIosNew, size = 24.dp, onClick = close)
                        }
                    }
                    Text("Filters", Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 18.sp)
                    Box(Modifier.width(96.dp), contentAlignment = Alignment.CenterEnd) {
                        TextButton(onClick = close) { Text("Search", fontSize = 16.sp) }
                    }
                }
                Text(
                    "Clear All", fontSize = 15.5.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().clickable { fs.f = SpellFilters() }.padding(vertical = 6.dp),
                )
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    section("Class", f.classes.size, { fs.f = f.copy(classes = emptySet()) }) {
                        CLASSES.forEach { o -> OptionRow(classLabel(o), o in f.classes) { fs.f = f.copy(classes = f.classes.toggle(o)) } }
                    }
                    section("Level", f.levels.size, { fs.f = f.copy(levels = emptySet()) }) {
                        (0..9).forEach { l -> OptionRow(ordinal(l), l in f.levels) { fs.f = f.copy(levels = f.levels.toggle(l)) } }
                    }
                    section("Components", f.components.size, { fs.f = f.copy(components = emptySet()) }) {
                        listOf("V" to "Verbal (V)", "S" to "Somatic (S)", "M" to "Material (M)").forEach { (k, label) ->
                            OptionRow(label, k in f.components) { fs.f = f.copy(components = f.components.toggle(k)) }
                        }
                    }
                    section("School", f.schools.size, { fs.f = f.copy(schools = emptySet()) }) {
                        SCHOOLS.forEach { o -> OptionRow(o, o in f.schools) { fs.f = f.copy(schools = f.schools.toggle(o)) } }
                    }
                    section("Saving throw", f.saves.size, { fs.f = f.copy(saves = emptySet()) }) {
                        SAVES.forEach { o -> OptionRow(o, o in f.saves) { fs.f = f.copy(saves = f.saves.toggle(o)) } }
                    }
                    section("Damage type", f.damage.size, { fs.f = f.copy(damage = emptySet()) }) {
                        DAMAGE_TYPES.forEach { o -> OptionRow(o, o in f.damage) { fs.f = f.copy(damage = f.damage.toggle(o)) } }
                    }
                    section("Action", f.actions.size, { fs.f = f.copy(actions = emptySet()) }) {
                        sortOptions("action", extra(ACTION_OPTIONS, spells.map { it.castingTime.substringBefore(",").trim() })).forEach { o ->
                            OptionRow(o, o in f.actions) { fs.f = f.copy(actions = f.actions.toggle(o)) }
                        }
                    }
                    section("Range", f.ranges.size, { fs.f = f.copy(ranges = emptySet()) }) {
                        sortOptions("range", extra(RANGE_OPTIONS, spells.map { it.range })).forEach { o ->
                            OptionRow(o, o in f.ranges) { fs.f = f.copy(ranges = f.ranges.toggle(o)) }
                        }
                    }
                    section("Duration", f.durations.size, { fs.f = f.copy(durations = emptySet()) }) {
                        sortOptions("duration", extra(DURATION_OPTIONS, spells.map { it.duration })).forEach { o ->
                            OptionRow(o, o in f.durations) { fs.f = f.copy(durations = f.durations.toggle(o)) }
                        }
                    }
                    section("Concentration", f.concentration.size, { fs.f = f.copy(concentration = emptySet()) }) {
                        listOf("Yes", "No").forEach { o ->
                            OptionRow(o, o in f.concentration) { fs.f = f.copy(concentration = f.concentration.toggle(o)) }
                        }
                    }
                    section("Ritual", f.ritual.size, { fs.f = f.copy(ritual = emptySet()) }) {
                        listOf("Yes", "No").forEach { o ->
                            OptionRow(o, o in f.ritual) { fs.f = f.copy(ritual = f.ritual.toggle(o)) }
                        }
                    }
                    section("Favourite", if (f.favourite) 1 else 0, { fs.f = f.copy(favourite = false) }) {
                        OptionRow("Favourites only", f.favourite) { fs.f = f.copy(favourite = !f.favourite) }
                    }
                }
                Box(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp).clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable(onClick = close).padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Spells found $found", color = MaterialTheme.colorScheme.onPrimary, fontSize = 17.sp)
                }
            }
        }
    }
}

/* ---------- lista spell: intestazioni di livello e righe ---------- */

@Composable
fun LevelHeader(
    level: Int, count: Int, slots: Int, expanded: Boolean, onToggle: () -> Unit,
    pips: @Composable (Boolean) -> Unit,
) {
    Column(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 12.dp, vertical = 6.dp).clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.primaryContainer).padding(horizontal = 18.dp, vertical = 10.dp),
    ) {
        val ink = MaterialTheme.colorScheme.onPrimaryContainer
        Box(
            Modifier.fillMaxWidth().then(if (slots > 0) Modifier.clickable(onClick = onToggle) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            Text("Level $level", color = ink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.align(Alignment.CenterStart))
            if (slots > 0) {
                if (expanded) Text("Slot", color = ink, fontSize = 14.sp) else pips(false)
            }
            Text("Spells: $count", color = ink, fontSize = 14.sp, modifier = Modifier.align(Alignment.CenterEnd))
        }
        if (slots > 0 && expanded) {
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) { pips(true) }
        }
    }
}

/** Colore delle schede spell; nelle schede personaggio è quello del PG. */
val LocalSpellCardColor = compositionLocalOf { Color.Unspecified }

@Composable
fun SpellRow(
    s: Spell,
    leading: (@Composable () -> Unit)? = null,
    fromClass: String? = null,
    chosenClass: Pair<String, Boolean>? = null, // (classe scelta, true = Known / false = Prepared) per i multiclasse
    grantNote: Pair<String, Boolean>? = null, // ("Classe (Sottoclasse)", true se la classe conosce le spell invece di prepararle)
    onClick: () -> Unit,
    trailing: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 3.dp).clip(MaterialTheme.shapes.medium)
            .background(LocalSpellCardColor.current.takeOrElse { MaterialTheme.colorScheme.surfaceContainer })
            .clickable(onClick = onClick),
    ) {
        Row(
            Modifier.heightIn(min = 74.dp).padding(start = if (leading != null) 8.dp else 18.dp, end = 16.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                leading()
                Spacer(Modifier.width(8.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(s.name + if (s.custom) "  ✎" else "", fontSize = 18.sp, lineHeight = 24.sp)
                if (s.school.isNotBlank()) Text(s.school, fontSize = 13.5.sp, lineHeight = 19.sp, color = muted())
                s.noteLines().forEach { Text(it, fontSize = 13.sp, lineHeight = 19.sp, color = muted()) }
                if (grantNote != null) {
                    Text(
                        buildAnnotatedString {
                            val short = raceNamed(grantNote.first) != null || featNamed(grantNote.first) != null // razze e talenti: dicitura breve, senza la coda sul conteggio
                            append(if (grantNote.first == SPELL_STORING) "Stored with " else if (short) "Known from " else if (grantNote.second) "Always known from " else "Always prepared from ")
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) { append(grantNote.first) }
                            if (!short && grantNote.first != SPELL_STORING) append(
                                if (grantNote.second) " and doesn't count against the number of spells you know"
                                else " and doesn't count against the number of spells you can prepare each day"
                            )
                        },
                        fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.padding(top = 2.dp),
                    )
                } else if (chosenClass != null) {
                    Text(
                        buildAnnotatedString {
                            append(if (chosenClass.second) "Known from " else "Prepared from ")
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) { append(chosenClass.first) }
                        },
                        fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.padding(top = 2.dp),
                    )
                } else if (fromClass != null) {
                    Text(
                        buildAnnotatedString {
                            append("From • ")
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) { append(fromClass) }
                        },
                        fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp), content = trailing)
        }
    }
}

fun LazyListScope.spellGroups(
    data: List<Spell>,
    slotCount: (Int) -> Int = { 0 },
    slotExpanded: (Int) -> Boolean = { false },
    onSlotToggle: (Int) -> Unit = {},
    slotPips: @Composable (Int, Boolean) -> Unit = { _, _ -> },
    row: @Composable (Spell) -> Unit,
) {
    data.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name }).groupBy { it.level }.entries.sortedBy { it.key }.forEach { (lvl, list) ->
        stickyHeader(key = "header-$lvl") {
            LevelHeader(lvl, list.size, slotCount(lvl), slotExpanded(lvl), { onSlotToggle(lvl) }) { big ->
                slotPips(lvl, big)
            }
        }
        items(list, key = { it.id }) { s -> row(s) }
    }
}

/* ---------- simboli dei personaggi (PNG bianchi, colorati in automatico) ---------- */

val ICON_IDS = listOf(
    "artificer", "barbarian", "bard", "cleric", "druid", "fighter", "monk", "paladin",
    "ranger", "rogue", "sorcerer", "warlock", "wizard", "d20", "dnd",
)

fun iconRes(id: String): Int? = when (id) {
    "artificer" -> R.drawable.ic_cls_artificer
    "barbarian" -> R.drawable.ic_cls_barbarian
    "bard" -> R.drawable.ic_cls_bard
    "cleric" -> R.drawable.ic_cls_cleric
    "druid" -> R.drawable.ic_cls_druid
    "fighter" -> R.drawable.ic_cls_fighter
    "monk" -> R.drawable.ic_cls_monk
    "paladin" -> R.drawable.ic_cls_paladin
    "ranger" -> R.drawable.ic_cls_ranger
    "rogue" -> R.drawable.ic_cls_rogue
    "sorcerer" -> R.drawable.ic_cls_sorcerer
    "warlock" -> R.drawable.ic_cls_warlock
    "wizard" -> R.drawable.ic_cls_wizard
    "d20" -> R.drawable.ic_cls_d20
    "dnd" -> R.drawable.ic_cls_dnd
    else -> null
}

fun defaultIconFor(cls: String): String = cls.lowercase().takeIf { it in ICON_IDS } ?: ""

@Composable
fun ClassIcon(id: String, color: Color, size: Dp) {
    val r = iconRes(id) ?: return
    Image(
        painter = painterResource(r), contentDescription = null,
        modifier = Modifier.size(size), colorFilter = ColorFilter.tint(color),
    )
}

/* ---------- testo della spell: paragrafi, tabelle, blocchi statistiche ---------- */

private sealed interface TextBlock {
    data class Plain(val text: String) : TextBlock
    data class Table(val rows: List<List<String>>) : TextBlock
    data class Bullets(val items: List<String>) : TextBlock
}

/** Le righe che iniziano con "|" sono righe di tabella (celle separate da "|"). */
private fun parseBlocks(text: String): List<TextBlock> {
    val out = mutableListOf<TextBlock>()
    val buf = mutableListOf<String>()
    var rows = mutableListOf<List<String>>()
    var items = mutableListOf<String>()
    fun flushText() {
        val t = buf.joinToString("\n").trim('\n')
        if (t.isNotBlank()) out.add(TextBlock.Plain(t))
        buf.clear()
    }
    fun flushTable() {
        if (rows.isNotEmpty()) {
            out.add(TextBlock.Table(rows))
            rows = mutableListOf()
        }
    }
    fun flushBullets() {
        if (items.isNotEmpty()) {
            out.add(TextBlock.Bullets(items))
            items = mutableListOf()
        }
    }
    for (line in text.split("\n")) {
        when {
            line.startsWith("|") -> {
                flushText()
                flushBullets()
                rows.add(line.trim().trim('|').split("|").map { it.trim() })
            }
            line.startsWith("• ") -> {
                flushText()
                flushTable()
                items.add(line.substring(2).trim())
            }
            else -> {
                flushTable()
                flushBullets()
                buf.add(line)
            }
        }
    }
    flushText()
    flushTable()
    flushBullets()
    return out
}

@Composable
private fun TableView(rows: List<List<String>>, scale: Float) {
    val cols = rows.maxOf { it.size }
    val weights = (0 until cols).map { c ->
        val len = rows.maxOf { r -> r.getOrNull(c)?.length ?: 0 }
        (if (len <= 5) 10 else (len + 3).coerceIn(6, 60)).toFloat()
    }
    val stripe = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f)
    Column(Modifier.fillMaxWidth()) {
        rows.forEachIndexed { ri, row ->
            Row(
                Modifier.fillMaxWidth()
                    .then(if (ri % 2 == 1) Modifier.background(stripe) else Modifier)
                    .padding(vertical = 5.dp, horizontal = 4.dp),
            ) {
                for (c in 0 until cols) {
                    Text(
                        row.getOrNull(c) ?: "",
                        modifier = Modifier.weight(weights[c]).padding(end = 8.dp),
                        fontSize = (16 * scale).sp,
                        fontWeight = if (ri == 0) FontWeight.Bold else FontWeight.Normal,
                    )
                }
            }
        }
    }
}

/** Rende in grassetto la dicitura "At Higher Levels." */
private fun boldHigherLevels(t: String): androidx.compose.ui.text.AnnotatedString {
    val m = Regex("At Higher Levels?[.:]", RegexOption.IGNORE_CASE).find(t)
    return buildAnnotatedString {
        if (m == null) append(t) else {
            append(t.substring(0, m.range.first))
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(m.value) }
            append(t.substring(m.range.last + 1))
        }
    }
}

@Composable
fun SpellText(text: String, scale: Float) {
    val blocks = remember(text) { parseBlocks(text) }
    Column(Modifier.fillMaxWidth()) {
        blocks.forEachIndexed { i, b ->
            if (i > 0) Spacer(Modifier.height(10.dp))
            when (b) {
                is TextBlock.Plain -> Text(boldHigherLevels(b.text), fontSize = (15.5 * scale).sp, lineHeight = (19 * scale).sp)
                is TextBlock.Table -> TableView(b.rows, scale)
                is TextBlock.Bullets -> Column(Modifier.fillMaxWidth().padding(start = 8.dp)) {
                    b.items.forEachIndexed { k, item ->
                        if (k > 0) Spacer(Modifier.height(3.dp))
                        Row {
                            Text("•", fontSize = (15.5 * scale).sp, lineHeight = (19 * scale).sp, modifier = Modifier.width(18.dp))
                            Text(item, fontSize = (15.5 * scale).sp, lineHeight = (19 * scale).sp, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatImageLayers(tId: Int, aId: Int) {
    val cs = MaterialTheme.colorScheme
    Box(Modifier.fillMaxWidth()) {
        Image(
            painter = painterResource(tId), contentDescription = null,
            modifier = Modifier.fillMaxWidth(), contentScale = ContentScale.FillWidth,
            colorFilter = ColorFilter.tint(cs.onSurface),
        )
        if (aId != 0) {
            Image(
                painter = painterResource(aId), contentDescription = null,
                modifier = Modifier.fillMaxWidth(), contentScale = ContentScale.FillWidth,
                colorFilter = ColorFilter.tint(cs.primary),
            )
        }
    }
}

/** Blocco statistiche: due immagini sovrapposte (testo e accento) ricolorate con il tema dell'app. Si tocca per ingrandire. */
@Composable
fun StatBlockImage(name: String) {
    val tId = remember(name) { R.drawable.id(name + "_t") }
    val aId = remember(name) { R.drawable.id(name + "_a") }
    var open by remember { mutableStateOf(false) }
    if (tId != 0) {
        Box(Modifier.fillMaxWidth().clickable { open = true }) { StatImageLayers(tId, aId) }
        Text("Tap the stat block to enlarge it", color = muted(), fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
        if (open) StatBlockViewer(tId, aId) { open = false }
    }
}

/** Schermo intero: pizzica per zoomare, trascina per spostare, doppio tocco per ingrandire o tornare. */
@Composable
private fun StatBlockViewer(tId: Int, aId: Int, onClose: () -> Unit) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var view by remember { mutableStateOf(IntSize.Zero) }
    var content by remember { mutableStateOf(IntSize.Zero) }

    fun clamp(o: Offset, s: Float): Offset {
        val mx = maxOf(0f, (content.width * s - view.width) / 2f)
        val my = maxOf(0f, (content.height * s - view.height) / 2f)
        return Offset(o.x.coerceIn(-mx, mx), o.y.coerceIn(-my, my))
    }

    // all'apertura mostra l'inizio del blocco (se è più alto dello schermo)
    LaunchedEffect(view, content) {
        if (view.height > 0 && content.height > 0 && scale == 1f) offset = clamp(Offset(0f, 1e6f), 1f)
    }

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box(
                Modifier
                    .fillMaxSize()
                    .onSizeChanged { view = it }
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val ns = (scale * zoom).coerceIn(1f, 6f)
                            scale = ns
                            offset = clamp(offset + pan, ns)
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(onDoubleTap = {
                            if (scale > 1f) {
                                scale = 1f
                                offset = clamp(Offset(0f, 1e6f), 1f)
                            } else {
                                scale = 2.5f
                                offset = clamp(offset, 2.5f)
                            }
                        })
                    },
            ) {
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .wrapContentHeight(align = Alignment.CenterVertically, unbounded = true)
                        .onSizeChanged { content = it }
                        .graphicsLayer(
                            scaleX = scale, scaleY = scale,
                            translationX = offset.x, translationY = offset.y,
                        ),
                ) { StatImageLayers(tId, aId) }
                TextButton(onClick = onClose, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)) {
                    Text("Close", fontSize = 18.sp)
                }
            }
        }
    }
}

/**
 * Blocco statistiche scritto come testo. Righe:
 * "# Nome", "_sottotitolo", "---" (linea), "@p Etichetta|valore", "@abilities 24 (+7);4 (-3);..." (STR..CHA),
 * "## Titolo sezione", "**Nome tratto.** testo", altrimenti testo semplice.
 */
@Composable
fun StatBlockText(markup: String) {
    val cs = MaterialTheme.colorScheme
    val lines = remember(markup) { markup.split("\n").filter { it.isNotBlank() } }
    Column(Modifier.fillMaxWidth()) {
        lines.forEachIndexed { index, line ->
            when {
                line.startsWith("# ") -> Text(
                    line.substring(2), fontSize = 26.sp, fontWeight = FontWeight.SemiBold,
                    color = cs.primary, letterSpacing = 0.5.sp,
                )
                line.startsWith("_") -> Text(
                    line.substring(1), fontStyle = FontStyle.Italic, fontSize = 15.sp,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
                line == "---" -> Box(
                    Modifier.fillMaxWidth().padding(vertical = 6.dp).height(3.dp)
                        .background(Brush.horizontalGradient(listOf(Color.Transparent, cs.primary, Color.Transparent)))
                )
                line.startsWith("@abilities ") -> {
                    val names = listOf("STR", "DEX", "CON", "INT", "WIS", "CHA")
                    val vals = line.substring(11).split(";").map { it.trim() }
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        names.forEachIndexed { i, n ->
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(n, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(vals.getOrElse(i) { "" }, fontSize = 15.sp, color = muted())
                            }
                        }
                    }
                }
                line.startsWith("## ") -> Column(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp)) {
                    Text(line.substring(3), fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = cs.primary)
                    Box(Modifier.fillMaxWidth().height(1.dp).background(cs.primary.copy(alpha = 0.6f)))
                }
                // grassetto dentro un punto elenco o a metà paragrafo
                "**" in line && !line.startsWith("**") && !line.startsWith("@") && !line.startsWith("#") && !line.startsWith("_") ->
                    Text(boldMarks(line), fontSize = 16.sp, modifier = Modifier.padding(vertical = 3.dp))
                line.startsWith("@row ") -> {
                    val cells = line.removePrefix("@row ").split("|")
                    val first = lines.getOrNull(index - 1)?.startsWith("@row ") != true
                    val last = lines.getOrNull(index + 1)?.startsWith("@row ") != true
                    // posizione della riga nella tabella, per alternare lo sfondo
                    var row = 0
                    while (lines.getOrNull(index - row - 1)?.startsWith("@row ") == true) row++
                    Row(
                        Modifier.fillMaxWidth().padding(top = if (first) 14.dp else 0.dp, bottom = if (last) 14.dp else 0.dp)
                            .background(
                                when {
                                    first -> MaterialTheme.colorScheme.surfaceContainerHighest
                                    row % 2 == 1 -> MaterialTheme.colorScheme.surfaceContainer
                                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                }
                            )
                            .padding(vertical = 5.dp),
                    ) {
                        cells.forEachIndexed { i, cell ->
                            Text(
                                boldMarks(cell), fontSize = if (cells.size >= 4) 11.sp else 13.sp, fontWeight = if (first) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.weight(if (cells.size == 2 && i == 1) 2.6f else 1f).padding(horizontal = 6.dp),
                            )
                        }
                    }
                }
                line.startsWith("@p ") -> {
                    val parts = line.substring(3).split("|", limit = 2)
                    Text(
                        buildAnnotatedString {
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(parts[0]) }
                            append("  " + parts.getOrElse(1) { "" })
                        },
                        fontSize = 16.sp, lineHeight = 22.sp,
                    )
                }
                line.startsWith("**") && line.indexOf("**", 2) > 2 -> {
                    val end = line.indexOf("**", 2)
                    Text(
                        buildAnnotatedString {
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic)) {
                                append(line.substring(2, end))
                            }
                            append(" " + line.substring(end + 2).trim())
                        },
                        fontSize = 16.sp, lineHeight = 22.sp, modifier = Modifier.padding(top = 8.dp),
                    )
                }
                else -> Text(line, fontSize = 16.sp, lineHeight = 22.sp, modifier = Modifier.padding(top = 6.dp))
            }
        }
    }
}

/* ---------- aggiunta rapida a un personaggio ---------- */

@Composable
fun ClassChoiceDialog(c: GameChar, spellName: String, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add $spellName as…") },
        text = {
            Column {
                Text("Which class are you adding it with?", modifier = Modifier.padding(bottom = 8.dp))
                c.entries().filter { it.cls.isNotBlank() }.forEach { v ->
                    OutlinedButton(
                        onClick = { onPick(v.cls) }, shape = CircleShape,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    ) { Text("${v.cls} ${v.level}") }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun AddToCharDialog(store: Store, spell: Spell, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Add ${spell.name}") },
        text = {
            if (store.chars.isEmpty()) {
                Text("Create a character first (Characters tab).")
            } else {
                Column {
                    store.chars.forEach { c ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(Modifier.size(12.dp).clip(CircleShape).background(Color(c.color)))
                            Text(c.name, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            FilterChip(
                                selected = spell.id in c.known,
                                onClick = { store.toggleKnown(c.id, spell.id, OTHER_SOURCE) },
                                label = { Text("Known") },
                            )
                            FilterChip(
                                selected = spell.id in c.prepared,
                                onClick = { store.togglePrepared(c.id, spell.id, OTHER_SOURCE) },
                                label = { Text("Prepared") },
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("Done") } },
    )
}

/** Trasforma i tratti tra ** in grassetto e toglie gli asterischi. */
fun boldMarks(text: String): androidx.compose.ui.text.AnnotatedString = androidx.compose.ui.text.buildAnnotatedString {
    text.split("**").forEachIndexed { i, part ->
        if (i % 2 == 1) {
            pushStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold))
            append(part)
            pop()
        } else append(part)
    }
}
