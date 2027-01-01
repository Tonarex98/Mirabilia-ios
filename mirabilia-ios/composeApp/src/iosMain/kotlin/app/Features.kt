package it.vittorio.mirabilaspell

import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.HighlightOff
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.Alignment
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

/* Privilegi di classe e tratti razziali, letti da res/raw/features.json. */

data class Feature(val title: String, val level: Int, val text: String, val choice: String = "", val stats: List<String> = emptyList(), val optional: Boolean = false)
data class SubclassInfo(val name: String, val intro: String, val features: List<Feature>)
data class OptionGroup(val title: String, val sub: String, val counts: Map<Int, Int>, val options: List<Feature>) {
    fun max(level: Int): Int = counts.filterKeys { it <= level }.maxByOrNull { it.key }?.value ?: 0
    fun applies(entry: GameChar) = (sub.isEmpty() || entry.subclass.startsWith(sub)) && max(entry.level) > 0
}
data class ClassInfo(
    val name: String, val table: List<List<String>>, val features: List<Feature>,
    val infusions: List<Feature>, val subclasses: List<SubclassInfo>, val groups: List<OptionGroup>, val intro: String = "",
)
data class RaceChoice(val key: String, val title: String, val level: Int, val options: List<Pair<String, String>>)
data class RaceInfo(val name: String, val intro: String, val traits: List<Feature>, val choices: List<RaceChoice>)
data class FeatInfo(val name: String, val prereq: String, val text: String) {
    val setting get() = listOf("Eberron", "Dragonlance Campaign", "Planescape Campaign").any { it in prereq }
}
data class Library(val classes: List<ClassInfo>, val races: List<RaceInfo>, val feats: List<FeatInfo>) {
    /** Razza del manuale: "Half-Elf (High)" e "Tiefling (Demonic)" usano la voce base. */
    fun race(species: String) = races.firstOrNull { it.name == species }
        ?: races.firstOrNull { it.name == species.substringBefore(" (") }

    fun maneuvers(): List<Feature> = classes.firstOrNull { it.name == "Fighter" }
        ?.groups?.firstOrNull { it.title == "Maneuvers" }?.options.orEmpty()

    /** Voce del manuale per un talento; le varianti "Magic Initiate (Bard)" usano quella base. */
    fun feat(name: String) = feats.firstOrNull { it.name == name }
        ?: feats.firstOrNull { it.name == name.substringBefore(" (") }

    /** Nomi selezionabili: quelli dell'app (con le spell) più tutti quelli del manuale. */
    val featNames: List<String> = (FEATS.map { it.name } +
        feats.map { it.name }.filter { n -> FEATS.none { it.name == n || it.name.startsWith("$n (") } }).distinct().sorted()

    /** Controlla razza, classe, livello, incantesimi e talenti richiesti (non punteggi e competenze). */
    fun compatible(c: GameChar, name: String): Boolean {
        if (!featAllowed(name, c.species)) return false
        val req = feat(name)?.prereq ?: return true
        val tokens = req.split(",", ";", " or ").map { it.trim().removePrefix("or ") }
        fun base(r: String) = r.substringBefore(" (")
        val wanted = tokens.filter { t -> races.any { it.name == t || base(it.name) == t } }
        if (wanted.isNotEmpty() && wanted.none { c.species == it || base(c.species) == it }) return false
        val own = c.entries().map { it.cls }
        val wantedClass = tokens.filter { t -> classes.any { it.name == t } }
        if (wantedClass.isNotEmpty() && wantedClass.none { it in own }) return false
        val level = Regex("Level (\\d+)").find(req)?.groupValues?.get(1)?.toInt() ?: 0
        if (level > c.totalLevel()) return false
        val casters = listOf("Artificer", "Bard", "Cleric", "Druid", "Paladin", "Ranger", "Sorcerer", "Warlock", "Wizard")
        if (("Spellcasting" in req || "cast at least" in req) && own.none { it in casters }) return false
        // il talento richiesto deve coincidere con una voce intera ("Dragon" non è "Dragonlance")
        val needed = tokens.map { it.substringBefore(" (") }
        // le Robes richiedono la loro luna: "Initiate of High Sorcery (Nuitari)"
        if (tokens.any { it.startsWith("Initiate of High Sorcery (") && it !in c.feats }) return false
        // una sola luna per personaggio
        if (name.startsWith("Initiate of High Sorcery") &&
            c.feats.any { it != name && it.startsWith("Initiate of High Sorcery") }) return false
        return feats.filter { it.name != name && it.name in needed }.all { need -> c.feats.any { it.startsWith(need.name) } }
    }
}

private fun <T> JSONArray?.map(f: (JSONObject) -> T): List<T> =
    if (this == null) emptyList() else (0 until length()).map { f(getJSONObject(it)) }

private fun features(a: JSONArray?) =
    a.map { Feature(it.getString("title"), it.optInt("level", 1), it.optString("text"), it.optString("choice"), strings(it.optJSONArray("stats")), it.optBoolean("optional")) }

private fun strings(a: JSONArray?) = if (a == null) emptyList() else (0 until a.length()).map { a.getString(it) }

private var cache: Library? = null

/** Voci "scegli la sottoclasse": nella scheda lasciano il posto ai privilegi di quella scelta. */
private val SUBCLASS_SLOTS = setOf(
    "Artificer Specialist", "Primal Path", "Bard College", "Divine Domain", "Druid Circle", "Martial Archetype",
    "Monastic Tradition", "Sacred Oath", "Ranger Archetype", "Ranger Conclave", "Roguish Archetype",
    "Sorcerous Origin", "Otherworldly Patron", "Arcane Tradition",
)

fun library(context: Context): Library = cache ?: run {
    val root = JSONObject(context.readRaw("features"))
    Library(
        root.getJSONArray("classes").map { c ->
            val t = c.getJSONArray("table")
            ClassInfo(
                c.getString("name"),
                (0 until t.length()).map { r -> t.getJSONArray(r).let { a -> (0 until a.length()).map { a.getString(it) } } },
                features(c.optJSONArray("features")), features(c.optJSONArray("infusions")),
                c.optJSONArray("subclasses").map { s ->
                    SubclassInfo(s.getString("name"), s.optString("intro"), features(s.optJSONArray("features")))
                },
                c.optJSONArray("options").map { g ->
                    val n = g.getJSONObject("counts")
                    OptionGroup(
                        g.getString("title"), g.optString("sub"),
                        n.keys().asSequence().associate { it.toInt() to n.getInt(it) }, features(g.optJSONArray("options")),
                    )
                },
                c.optString("intro"),
            )
        },
        root.getJSONArray("races").map { r ->
            RaceInfo(
                r.getString("name"), r.optString("intro"), features(r.optJSONArray("traits")),
                r.optJSONArray("choices").map { c ->
                    RaceChoice(
                        c.getString("key"), c.getString("title"), c.optInt("level", 1),
                        c.optJSONArray("options").map { it.getString("title") to it.optString("text") },
                    )
                },
            )
        },
        root.getJSONArray("feats").map { FeatInfo(it.getString("name"), it.optString("prereq"), it.optString("text")) },
    ).also { cache = it }
}

fun LazyListScope.featureCards(list: List<Feature>, source: String, push: (Screen) -> Unit, charId: String? = null) {
    items(list) { f ->
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 3.dp).clip(MaterialTheme.shapes.medium)
                .background(LocalSpellCardColor.current.takeOrElse { MaterialTheme.colorScheme.surfaceContainer })
                .clickable { push(Screen.FeaturePage(f.title, "$source · Level ${f.level}", f.text, charId, f.stats)) }
                .padding(horizontal = 18.dp, vertical = 12.dp),
        ) {
            Text(f.title, fontSize = 18.sp)
            Text("$source · Level ${f.level}", fontSize = 13.sp, color = muted())
        }
    }
}

private fun LazyListScope.header(text: String) = item {
    Box(Modifier.padding(horizontal = 18.dp)) { SectionTitle(text) }
}

@Composable
private fun SearchField(value: String, hint: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange, placeholder = { Text(hint) },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
        trailingIcon = if (value.isEmpty()) null else ({ IconBtn(Icons.Outlined.HighlightOff, size = 22.dp) { onChange("") } }),
        singleLine = true, shape = CircleShape, colors = pillColors(),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

/** Elenco delle classi o delle razze (schede della barra in basso). */
@Composable
fun LibraryTab(title: String, names: List<String>, open: (String) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        FlatBar(title)
        var query by rememberSaveable { mutableStateOf("") }
        if (title == "Races") SearchField(query, "Search races") { query = it }
        LazyColumn {
            items(names.filter { it.contains(query.trim(), ignoreCase = true) }) { n ->
                Text(
                    n, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
                        .clip(MaterialTheme.shapes.large).background(MaterialTheme.colorScheme.surfaceContainer)
                        .clickable { open(n) }.padding(20.dp),
                )
            }
        }
    }
}

private fun LazyListScope.featCards(list: List<FeatInfo>, push: (Screen) -> Unit, charId: String? = null) {
    items(list) { f ->
        val source = if (f.prereq.isEmpty()) "Feat" else "Prerequisite: ${f.prereq}"
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 3.dp).clip(MaterialTheme.shapes.medium)
                .background(LocalSpellCardColor.current.takeOrElse { MaterialTheme.colorScheme.surfaceContainer })
                .clickable { push(Screen.FeaturePage(f.name, source, f.text, charId)) }
                .padding(horizontal = 18.dp, vertical = 12.dp),
        ) {
            Text(f.name, fontSize = 18.sp)
            if (f.prereq.isNotEmpty()) Text(source, fontSize = 13.sp, color = muted())
        }
    }
}

@Composable
fun FeatsTab(push: (Screen) -> Unit) {
    val all = library(LocalContext.current).feats
    Column(Modifier.fillMaxSize()) {
        FlatBar("Feats")
        var query by rememberSaveable { mutableStateOf("") }
        SearchField(query, "Search feats") { query = it }
        val shown = all.filter { it.name.contains(query.trim(), ignoreCase = true) }.sortedBy { it.name }
        if (shown.isEmpty()) Text("No feats match your search.", color = muted(), modifier = Modifier.padding(32.dp))
        LazyColumn { featCards(shown, push) }
    }
}

/** Stesso sfondo della pagina di descrizione di una spell. */
@Composable
private fun detailBg() = MaterialTheme.colorScheme.run { if (background.luminance() < 0.5f) surfaceContainer else background }

@Composable
private fun Page(title: String, pop: () -> Unit, content: LazyListScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(detailBg()).statusBarsPadding().navigationBarsPadding()) {
        FlatBar(title, onBack = pop)
        LazyColumn(Modifier.weight(1f), content = content)
    }
}

@Composable
fun ClassPage(name: String, push: (Screen) -> Unit, pop: () -> Unit) {
    val c = library(LocalContext.current).classes.firstOrNull { it.name == name } ?: return
    var subName by rememberSaveable { mutableStateOf("") }
    val sub = c.subclasses.firstOrNull { it.name == subName }
    Page(name, pop) {
        item { ClassTableButton(c) }
        item { Box(Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) { StatBlockText(c.intro) } }
        header("Class features")
        featureCards(c.features, name, push)
        if (c.infusions.isNotEmpty()) {
            header("$name Infusions")
            featureCards(c.infusions, "Infusion", push)
        }
        item {
            Box(Modifier.padding(horizontal = 12.dp)) {
                DropPick(sub?.name ?: "", "Choose a Subclass", c.subclasses.map { it.name }, setOfNotNull(sub?.name)) {
                    subName = it.firstOrNull() ?: ""
                }
            }
        }
        if (sub != null) {
            item { Box(Modifier.padding(horizontal = 18.dp)) { StatBlockText(sub.intro) } }
            header(sub.name)
            featureCards(sub.features, sub.name, push)
        }
    }
}

@Composable
private fun ClassTableButton(c: ClassInfo) {
    var open by rememberSaveable { mutableStateOf(false) }
    OutlinedButton(onClick = { open = true }, modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
        Text("Class table")
    }
    if (open) Dialog(onDismissRequest = { open = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val cs = MaterialTheme.colorScheme
        Column(Modifier.fillMaxSize().background(cs.background).statusBarsPadding().navigationBarsPadding()) {
            FlatBar("Class table", onBack = { open = false })
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 12.dp)) {
                StatBlockText("# The ${c.name}\n---")
                val widths = c.table.first().indices.map { j ->
                    (c.table.drop(1).maxOf { it.getOrElse(j) { "" }.length } * 8 + 16).coerceIn(if (c.table[0][j].startsWith("Proficiency")) 80 else 52, 240).dp
                }
                Column(Modifier.horizontalScroll(rememberScrollState())) {
                    c.table.forEachIndexed { i, row ->
                        val head = i == 0
                        Row(
                            Modifier.background(if (!head && i % 2 == 1) cs.surfaceContainer else cs.background)
                                .padding(vertical = 6.dp),
                        ) {
                            row.forEachIndexed { j, cell ->
                                Text(
                                    cell, fontSize = if (head) 11.sp else 14.sp,
                                    fontWeight = if (head) FontWeight.Bold else FontWeight.Normal,
                                    color = if (head) cs.primary else cs.onSurface, textAlign = TextAlign.Center,
                                    modifier = Modifier.width(widths[j]).padding(horizontal = 3.dp),
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

/** Chiave con cui il PG ricorda di usare un privilegio opzionale. */
fun optionalKey(cls: String, feature: String) = "optional:$cls:$feature"

/** Privilegi che un'opzione scelta sostituisce. */
private val REPLACES = mapOf("Blessed Strikes" to setOf("Divine Strike", "Potent Spellcasting"))

/** Nomi scelti dal PG in un gruppo; le invocazioni usano il campo che concede anche le spell. */
fun GameChar.chosenOptions(cls: String, group: String): List<String> =
    if (group == "Eldritch Invocations") invocations
    else raceChoices["group:$cls:$group"]?.split("\n").orEmpty()

/** Talento -> (classe, gruppo di opzioni, quante sceglierne). */
val FEAT_OPTIONS = mapOf(
    "Metamagic Adept" to Triple("Sorcerer", "Metamagic", 2),
    "Eldritch Adept" to Triple("Warlock", "Eldritch Invocations", 1),
    "Fighting Initiate" to Triple("Fighter", "Fighting Style", 1),
    "Martial Adept" to Triple("Fighter", "Maneuvers", 2),
)

/** Vero se il PG ha scelto "Superior Technique" nel menù indicato (chiave "Classe:Gruppo"). */
fun GameChar.hasTechnique(key: String) = "Superior Technique" in raceChoices["group:$key"].orEmpty()

/** Opzioni in più di un gruppo di classe, date da talenti o da Superior Technique. */
fun GameChar.extraOptions(cls: String, group: String): List<String> {
    val fromFeats = feats.filter { FEAT_OPTIONS[it]?.let { o -> o.first == cls && o.second == group } == true }
        .flatMap { chosenOptions("Feat", it) }
    val technique = if (group != "Maneuvers") emptyList() else
        raceChoices.filterKeys { it.startsWith("group:Technique:") }.values.flatMap { it.split("\n") }
    return fromFeats + technique
}

/** Vero se una delle classi del PG ha già quel gruppo di opzioni al suo livello. */
private fun Library.hasGroup(c: GameChar, cls: String, group: String) = c.entries().any { e ->
    e.cls == cls && classes.firstOrNull { it.name == cls }?.groups.orEmpty().any { it.title == group && it.applies(e) }
}

/** Numero di infusioni conosciute a un dato livello, dalla tabella di classe. */
fun ClassInfo.infusionsKnown(level: Int): Int = if (infusions.isEmpty()) 0 else table.getOrNull(level)?.getOrNull(3)?.toIntOrNull() ?: 0

/** Infusioni selezionabili a un dato livello (la voce introduttiva non è un'infusione). */
fun ClassInfo.infusionsFor(level: Int): List<String> =
    infusions.filter { it.level <= level && it.title != "About infusions" }.map { it.title }

@Composable
fun RacePage(name: String, pop: () -> Unit) {
    val r = library(LocalContext.current).races.firstOrNull { it.name == name } ?: return
    Page(name, pop) {
        item { RaceSheet(r, null) }
    }
}

/** Tutti i tratti in un'unica pagina, nello stile della scheda di una spell. */
@Composable
private fun RaceSheet(r: RaceInfo, c: GameChar?) {
    val variant = if (r.name == "Half-Elf" || r.name == "Tiefling") c?.species?.substringAfter(" (", "")?.removeSuffix(")").orEmpty() else ""
    fun own(text: String) = if (variant.isEmpty()) text else text.split("\n")
        .filter { !it.startsWith("@row ") || variant in it.substringBefore("|") || it.startsWith("@row Legacy|") || it.startsWith("@row Type of") }
        .joinToString("\n")
    val traits = r.traits.filter { c == null || it.level <= c.totalLevel() }.map { withChoice(r, it, c) }
    val intro = if (c == null) "${r.intro}\n" else ""
    Box(Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
        StatBlockText(
            "# ${c?.species ?: r.name}\n---\n$intro" + (if (c == null) "## ${r.name} Traits\n" else "") + traits.joinToString("\n") { "**${it.title}.** ${own(it.text)}" }
        )
    }
}

/** Aggiunge al tratto l'opzione scelta dal PG; senza personaggio le elenca tutte. */
private fun withChoice(r: RaceInfo, f: Feature, c: GameChar?): Feature {
    val choice = r.choices.firstOrNull { it.key == f.choice } ?: return f
    val picked = c?.raceChoices?.get("${r.name}:${choice.key}")
    val shown = choice.options.filter { c == null || it.first == picked }
    val extra = shown.filter { it.second.isNotEmpty() }.joinToString("") { "\n**${it.first}.** ${it.second}" }
    return f.copy(title = if (picked != null) "${f.title}: $picked" else f.title, text = f.text + extra)
}

/** Privilegi (di una classe) o tratti (della razza) che il PG possiede al suo livello. */
@Composable
fun SheetFeatures(c: GameChar, tab: String, push: (Screen) -> Unit, modifier: Modifier) {
    val lib = library(LocalContext.current)
    // la razza usa lo stesso sfondo della pagina di descrizione di una spell
    val page = if (lib.race(tab) != null) Modifier.background(detailBg()) else Modifier
    LazyColumn(modifier.fillMaxWidth().then(page).padding(top = 8.dp)) {
        val info = lib.classes.firstOrNull { it.name == tab }
        if (info == null && c.entries().any { it.cls == tab }) item {
            Text(
                "$tab features aren't in the app yet.", color = muted(),
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            )
        }
        info?.let {
            val entry = c.entries().first { it.cls == tab }
            val sub = info.subclasses.firstOrNull { entry.subclass.startsWith(it.name) }
            fun own(l: List<Feature>) = l.filter { it.level <= entry.level }
            val subOwn = sub?.let { own(it.features) }.orEmpty()
            // la voce "Artificer Specialist" lascia il posto ai privilegi della sottoclasse
            val taken = info.features.filter { it.optional && optionalKey(tab, it.title) in c.raceChoices && it.level <= entry.level }
            val hidden = taken.flatMap { REPLACES[it.title].orEmpty() }.toSet()
            val merged = own(info.features).filter { !it.optional || it in taken }.flatMap { f ->
                if (sub != null && f.title in SUBCLASS_SLOTS) subOwn.filter { it.level <= f.level }.map { it to sub.name }
                else listOf(f to tab)
            }
            val rest = subOwn.filter { s -> merged.none { it.first === s } }.map { it to (sub?.name ?: tab) }
            header(if (sub == null) "Class features" else "$tab · ${sub.name}")
            val styleGroups = info.groups.filter { "Fighting Style" in it.title && it.applies(entry) }
            val styleNames = styleGroups.flatMap { c.chosenOptions(tab, it.title) } +
                (if ("Fighting Initiate" in c.feats) c.chosenOptions("Feat", "Fighting Initiate") else emptyList())
            val allStyles = styleGroups.flatMap { it.options } +
                lib.classes.firstOrNull { it.name == "Fighter" }?.groups?.firstOrNull { it.title == "Fighting Style" }?.options.orEmpty()
            val styles = allStyles.filter { it.title in styleNames }.distinctBy { it.title }
            fun onlyChosen(f: Feature) = if (f.title != "Fighting Style" || styleGroups.isEmpty()) f else f.copy(
                text = f.text.substringBefore("\n") + styles.joinToString("") { "\n**${it.title}:** ${it.text}" }
            )
            (merged + rest).filter { it.first.title !in hidden }.sortedBy { it.first.level }
                .forEach { (f, source) -> featureCards(listOf(onlyChosen(f)), source, push, c.id) }
            info.groups.filter { it.applies(entry) && "Fighting Style" !in it.title }.forEach { g ->
                val chosen = g.options.filter { it.title in c.chosenOptions(tab, g.title) + c.extraOptions(tab, g.title) }
                if (chosen.isNotEmpty()) {
                    header(g.title)
                    featureCards(chosen, g.title, push, c.id)
                }
            }
            val extra = info.groups.filter { c.hasTechnique("$tab:${it.title}") }.flatMap { c.chosenOptions("Technique", "$tab:${it.title}") }
            val moves = lib.maneuvers().filter { it.title in extra }
            if (moves.isNotEmpty() && !lib.hasGroup(c, "Fighter", "Maneuvers")) {
                header("Superior Technique maneuvers")
                featureCards(moves, "Maneuver", push, c.id)
            }
            if (entry.level >= 2 && info.infusions.isNotEmpty()) {
                header("$tab Infusions")
                val chosen = own(info.infusions).filter { it.title in c.infusions }
                if (chosen.isEmpty()) item {
                    Text(
                        "No infusions selected. Choose them in Edit character.", color = muted(),
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                    )
                }
                featureCards(chosen, "Infusion", push, c.id)
            }
        }
        if (tab == "Feats") {
            featCards(c.feats.mapNotNull { n -> lib.feat(n)?.copy(name = n) }, push, c.id)
            if (c.hasTechnique("Feat:Fighting Initiate") && !lib.hasGroup(c, "Fighter", "Maneuvers")) {
                val extra = c.chosenOptions("Technique", "Feat:Fighting Initiate")
                header("Superior Technique maneuvers")
                featureCards(lib.maneuvers().filter { it.title in extra }, "Maneuver", push, c.id)
            }
            c.feats.forEach { feat ->
                val (cls, title, _) = FEAT_OPTIONS[feat] ?: return@forEach
                if (lib.hasGroup(c, cls, title)) return@forEach // già mostrate nella scheda della classe
                val chosen = c.chosenOptions("Feat", feat)
                val list = lib.classes.firstOrNull { it.name == cls }?.groups?.firstOrNull { it.title == title }
                    ?.options.orEmpty().filter { it.title in chosen }
                if (list.isNotEmpty()) {
                    header(feat)
                    featureCards(list, title, push, c.id)
                }
            }
        }
        lib.race(tab)?.let { r ->
            item { RaceSheet(r, c) }
        }
    }
}

/** Testo completo di un privilegio o tratto, nello stesso stile delle spell. */
@Composable
fun FeaturePage(title: String, source: String, text: String, stats: List<String>, pop: () -> Unit) {
    var open by rememberSaveable { mutableStateOf(-1) }
    Column(Modifier.fillMaxSize().background(detailBg()).statusBarsPadding().navigationBarsPadding()) {
        FlatBar(title, onBack = pop)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 8.dp)) {
            StatBlockText("# $title\n_$source\n---\n$text")
            if (stats.size == 1) {
                Spacer(Modifier.height(16.dp))
                StatBlockText(stats[0])
            } else stats.forEachIndexed { i, block ->
                // un pulsante per ogni stat block: si apre e si richiude sotto
                OutlinedButton(
                    onClick = { open = if (open == i) -1 else i },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                ) { Text(block.substringBefore("\n").removePrefix("# ")) }
                if (open == i) StatBlockText(block)
            }
        }
    }
}
