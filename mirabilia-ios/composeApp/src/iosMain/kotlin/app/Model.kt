package it.vittorio.mirabilaspell

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import platform.Foundation.NSUUID

/* ---------- modelli ---------- */

data class Spell(
    val id: String,
    val name: String,
    val level: Int,
    val book: String,
    val school: String,
    val castingTime: String,
    val range: String,
    val components: String,
    val duration: String,
    val ritual: Boolean,
    val concentration: Boolean,
    val classes: List<String>,
    val damage: List<String>,
    val save: String,
    val stats: List<String>,   // nomi delle immagini dei blocchi statistiche (drawable)
    val statText: List<String>, // blocchi statistiche scritti come testo (vedi StatBlockText)
    val text: String,
    val custom: Boolean,
)

data class GameChar(
    val id: String,
    val name: String,
    val cls: String,
    val subclass: String,
    val race: String,
    val icon: String,
    val level: Int,
    val color: Int,
    val known: List<String>,
    val prepared: List<String>,
    val saveDc: Int,
    val attackBonus: Int,
    val knownCount: Int,      // numero impostato dall'utente (riquadro "Spells known")
    val preparedCount: Int,   // numero impostato dall'utente (riquadro "Spells prepared")
    val slotsMax: List<Int>,   // 9 valori, livelli 1..9
    val slotsUsed: List<Int>,  // 9 valori
    val resMax: Int,           // sorcery points (Sorcerer) / channel divinity (Cleric) / ki points (Monk)
    val resUsed: Int,
    val hidden: List<String> = emptyList(), // spell concesse dalla sottoclasse che l'utente ha tolto con la X
    val variant: String = "", // fase lunare / divinità scelta dalla sottoclasse (se prevista)
    val spellClass: Map<String, String> = emptyMap(), // multiclasse: id spell -> classe con cui è stata aggiunta a Known/Prepared
    val species: String = "",      // razza scelta dall'elenco
    val picks: Map<String, List<String>> = emptyMap(), // scelte di classe: chiave -> id spell
    val feats: List<String> = emptyList(),
    val prodigySchool: String = "",
    val pact: String = "",
    val invocations: List<String> = emptyList(),
    val speciesSpell: String = "", // id del cantrip scelto per la razza
    val infusions: List<String> = emptyList(), // infusioni conosciute dall'artefice
    val raceChoices: Map<String, String> = emptyMap(), // tratti a scelta: "Razza:chiave" -> opzione
    val multi: List<ClassLevel> = emptyList(), // classi aggiuntive del multiclasse (la classe principale è nei campi cls/subclass/level)
)

/** Classe aggiuntiva di un personaggio multiclasse, con i propri riquadri (DC, attacco, known/prepared, risorsa). */
data class ClassLevel(
    val cls: String, val subclass: String, val level: Int, val variant: String = "",
    val saveDc: Int = 8, val attackBonus: Int = 0, val knownCount: Int = 0, val preparedCount: Int = 0,
    val resMax: Int = 0, val resUsed: Int = 0,
)

fun GameChar.entryCount(): Int = 1 + multi.size

/** Vista della i-esima classe: i campi cls/subclass/level/riquadri sono quelli di quella classe (0 = principale). */
fun GameChar.asEntry(i: Int): GameChar {
    if (i <= 0 || i > multi.size) return copy(multi = emptyList())
    val e = multi[i - 1]
    return copy(cls = e.cls, subclass = e.subclass, level = e.level, variant = e.variant, saveDc = e.saveDc,
        attackBonus = e.attackBonus, knownCount = e.knownCount, preparedCount = e.preparedCount,
        resMax = e.resMax, resUsed = e.resUsed, multi = emptyList())
}

/** Riporta nel personaggio le modifiche fatte sulla vista della i-esima classe. */
fun GameChar.putEntry(i: Int, v: GameChar): GameChar {
    if (i <= 0 || i > multi.size) return copy(cls = v.cls, subclass = v.subclass, level = v.level, variant = v.variant,
        saveDc = v.saveDc, attackBonus = v.attackBonus, knownCount = v.knownCount, preparedCount = v.preparedCount,
        resMax = v.resMax, resUsed = v.resUsed)
    val e = ClassLevel(v.cls, v.subclass, v.level, v.variant, v.saveDc, v.attackBonus, v.knownCount, v.preparedCount, v.resMax, v.resUsed)
    return copy(multi = multi.toMutableList().also { it[i - 1] = e })
}

fun GameChar.entries(): List<GameChar> = (0 until entryCount()).map { asEntry(it) }

fun GameChar.totalLevel(): Int = level + multi.sumOf { it.level }

/** "Cleric 3 / Wizard 2" */
fun GameChar.classSummary(): String =
    entries().filter { it.cls.isNotBlank() }.joinToString(" / ") { "${it.cls} ${it.level}" }

/**
 * Spell slot automatici. Con una sola classe valgono le tabelle di classe; con più classi si usa la tabella Multiclass Spellcaster:
 * livelli pieni di bard/cleric/druid/sorcerer/wizard + metà (per difetto) di artificer/paladin/ranger + un terzo (per difetto)
 * di fighter/rogue se Eldritch Knight/Arcane Trickster. Gli slot del Warlock (Pact Magic) si sommano a parte.
 */
fun GameChar.autoSlots(): List<Int> {
    if (multi.isEmpty()) return slotsFor(cls, level, subclass)
    var cl = 0
    val out = MutableList(9) { 0 }
    for (v in entries()) {
        when (v.cls) {
            "Bard", "Cleric", "Druid", "Sorcerer", "Wizard" -> cl += v.level
            "Artificer", "Paladin", "Ranger" -> cl += v.level / 2
            "Fighter", "Rogue" -> if (castsAsThird(v.cls, v.subclass)) cl += v.level / 3
            "Warlock" -> slotsFor("Warlock", v.level).forEachIndexed { i, x -> out[i] += x }
        }
    }
    if (cl > 0) slotsFor("Wizard", cl.coerceAtMost(20)).forEachIndexed { i, x -> out[i] += x }
    return out
}

/* ---------- costanti ---------- */

val PALETTE: List<Pair<String, Int>> = listOf(
    "Red" to 0xFFB3261E.toInt(), "Pink" to 0xFFD81B60.toInt(), "Bordeaux" to 0xFF9B2C3C.toInt(),
    "Orange" to 0xFFE64A19.toInt(), "Amber" to 0xFFB4690E.toInt(), "Yellow" to 0xFFF9A825.toInt(),
    "Lime" to 0xFF7CB342.toInt(), "Forest" to 0xFF2F6F55.toInt(), "Teal" to 0xFF00897B.toInt(),
    "Cyan" to 0xFF00ACC1.toInt(), "Ocean" to 0xFF24607F.toInt(), "Blue" to 0xFF1E88E5.toInt(),
    "Indigo" to 0xFF3949AB.toInt(), "Purple" to 0xFF68449A.toInt(), "Magenta" to 0xFF8E24AA.toInt(), "Violet" to 0xFF8A2BE2.toInt(),
    "Brown" to 0xFF6D4C41.toInt(), "Slate" to 0xFF434A58.toInt(), "Grey" to 0xFF757575.toInt(),
)
val DEFAULT_ACCENT: Int = 0xFF8A2BE2.toInt()

val CLASSES = listOf(
    "Artificer", "Barbarian", "Bard", "Cleric", "Druid", "Fighter", "Monk",
    "Paladin", "Ranger", "Rogue", "Sorcerer", "Warlock", "Wizard",
)
val SCHOOLS = listOf(
    "Abjuration", "Conjuration", "Divination", "Enchantment",
    "Evocation", "Illusion", "Necromancy", "Transmutation",
)
val DAMAGE_TYPES = listOf(
    "Acid", "Bludgeoning", "Cold", "Fire", "Force", "Lightning", "Necrotic",
    "Piercing", "Poison", "Psychic", "Radiant", "Slashing", "Thunder",
)
val SAVES = listOf("STR", "DEX", "CON", "INT", "WIS", "CHA")
val COMPONENT_FILTERS = listOf("V", "S", "M")
val ACTION_OPTIONS = listOf("1 action", "1 bonus action", "1 reaction", "1 minute", "10 minutes", "1 hour")
val DURATION_OPTIONS = listOf(
    "Instantaneous", "1 round", "1 minute", "10 minutes", "1 hour", "8 hours", "Up to 8 hours",
    "24 hours", "7 days", "10 days", "30 days",
    "Concentration, up to 1 round", "Concentration, up to 1 minute", "Concentration, up to 10 minutes",
    "Concentration, up to 1 hour", "Concentration, up to 8 hours", "Concentration, up to 24 hours",
    "Until dispelled", "Special",
)
val RANGE_OPTIONS = listOf(
    "Self", "Self (5-foot radius)", "Self (10-foot radius)", "Self (15-foot radius)", "Self (30-foot radius)",
    "Self (15-foot cube)", "Self (15-foot cone)", "Self (30-foot cone)", "Self (60-foot cone)",
    "Self (30-foot line)", "Self (60-foot line)", "Self (100-foot line)", "Touch",
    "5 feet", "10 feet", "30 feet", "60 feet", "90 feet", "100 feet", "120 feet", "150 feet",
    "300 feet", "500 feet", "1 mile", "Sight",
)

fun newId(): String = NSUUID().UUIDString().lowercase().take(12)

fun levelLabel(l: Int): String = if (l == 0) "Cantrip" else "Level $l"

fun ordinal(l: Int): String = when (l) {
    0 -> "Cantrip"
    1 -> "1st"
    2 -> "2nd"
    3 -> "3rd"
    else -> "${l}th"
}

/** "1 bonus action" -> "Bonus action", "1 reaction, which you take..." -> "Reaction" */
fun shortCasting(ct: String): String {
    val t = ct.substringBefore(",").trim()
    val s = if (t.startsWith("1 ")) t.substring(2) else t
    return s.replaceFirstChar { it.uppercase() }
}

fun Spell.noteLines(): List<String> = listOfNotNull(
    if (concentration) duration.ifBlank { "Concentration" } else null,
    if (castCategory(castingTime) == "Bonus action" || castCategory(castingTime) == "Reaction") shortCasting(castingTime) else null,
    if (ritual) "Ritual" else null,
)

/* ---------- filtri ---------- */

fun castCategory(t: String): String {
    val x = t.lowercase()
    return when {
        "bonus" in x -> "Bonus action"
        "reaction" in x -> "Reaction"
        x.startsWith("1 action") -> "Action"
        else -> "Longer"
    }
}

fun Spell.componentSet(): Set<String> =
    components.substringBefore("(").split(",", " ")
        .map { it.trim().uppercase() }
        .filter { it == "V" || it == "S" || it == "M" }
        .toSet()

private fun sameText(a: String, b: String): Boolean = a.trim().equals(b.trim(), ignoreCase = true)

data class SpellFilters(
    val classes: Set<String> = emptySet(),
    val levels: Set<Int> = emptySet(),
    val components: Set<String> = emptySet(),
    val schools: Set<String> = emptySet(),
    val saves: Set<String> = emptySet(),
    val damage: Set<String> = emptySet(),
    val actions: Set<String> = emptySet(),
    val ranges: Set<String> = emptySet(),
    val durations: Set<String> = emptySet(),
    val concentration: Set<String> = emptySet(), // "Yes" / "No"
    val ritual: Set<String> = emptySet(),        // "Yes" / "No"
    val favourite: Boolean = false,
) {
    val count: Int
        get() = classes.size + levels.size + components.size + schools.size + saves.size +
            damage.size + actions.size + ranges.size + durations.size +
            concentration.size + ritual.size + (if (favourite) 1 else 0)
}

fun Spell.matches(q: String, f: SpellFilters, favs: Set<String> = emptySet()): Boolean {
    val k = q.trim().lowercase()
    if (k.isNotEmpty() && !name.lowercase().contains(k)) return false
    if (f.classes.isNotEmpty()) {
        // Fighter (Eldritch Knight) e Rogue (Arcane Trickster) attingono alla lista del Wizard
        val effective = f.classes.map { if (isThirdCaster(it)) "Wizard" else it }.toSet()
        if (classes.none { it in effective }) return false
    }
    if (f.levels.isNotEmpty() && level !in f.levels) return false
    if (f.components.isNotEmpty() && !componentSet().containsAll(f.components)) return false
    if (f.schools.isNotEmpty() && school !in f.schools) return false
    if (f.saves.isNotEmpty() && save !in f.saves) return false
    if (f.damage.isNotEmpty() && damage.none { it in f.damage }) return false
    if (f.actions.isNotEmpty() && f.actions.none { sameText(it, castingTime.substringBefore(",")) }) return false
    if (f.ranges.isNotEmpty() && f.ranges.none { sameText(it, range) }) return false
    if (f.durations.isNotEmpty() && f.durations.none { sameText(it, duration) }) return false
    if (f.concentration.isNotEmpty() && (if (concentration) "Yes" else "No") !in f.concentration) return false
    if (f.ritual.isNotEmpty() && (if (ritual) "Yes" else "No") !in f.ritual) return false
    if (f.favourite && id !in favs) return false
    return true
}

/* ---------- slot e risorse di classe ---------- */

private val FULL = listOf(
    "2", "3", "42", "43", "432", "433", "4331", "4332", "43331", "43332",
    "433321", "433321", "4333211", "4333211", "43332111", "43332111",
    "433321111", "433331111", "433332111", "433332211",
)
private val HALF = listOf(
    "", "2", "3", "3", "42", "42", "43", "43", "432", "432",
    "433", "433", "4331", "4331", "4332", "4332", "43331", "43331", "43332", "43332",
)

private val THIRD = listOf(
    "", "", "2", "3", "3", "3", "42", "42", "42", "43",
    "43", "43", "432", "432", "432", "433", "433", "433", "4331", "4331",
)

/** Fighter = Eldritch Knight e Rogue = Arcane Trickster: lanciano incantesimi come terzo di incantatore. */
fun isThirdCaster(cls: String): Boolean = cls == "Fighter" || cls == "Rogue"

fun defaultSubclassFor(cls: String): String = when (cls) {
    "Fighter" -> "Eldritch Knight"
    "Rogue" -> "Arcane Trickster"
    else -> ""
}

fun classLabel(cls: String): String = cls

/** Lista di spell da cui il personaggio attinge (Eldritch Knight e Arcane Trickster usano quella del Wizard). */
fun spellListClass(c: GameChar): String =
    if (isThirdCaster(c.cls) && castsAsThird(c.cls, c.subclass)) "Wizard" else if (isThirdCaster(c.cls)) "" else c.cls

/** Classi che conoscono un numero fisso di spell invece di prepararle: il riquadro mostra "Spells known". */
/** Segnaposto per le spell aggiunte dalla lista generale: nel personaggio compaiono come "From • Other". */
const val OTHER_SOURCE = "Other"

val KNOWN_CASTERS = setOf("Bard", "Ranger", "Monk", "Sorcerer", "Warlock")

fun resourceName(cls: String): String = when (cls) {
    "Sorcerer" -> "Sorcery Points"
    "Cleric" -> "Channel Divinity"
    "Monk" -> "Ki Points"
    "Paladin" -> "Channel Divinity"
    "Druid" -> "Wild Shape"
    else -> ""
}

/** Risorse che si gestiscono con un contatore (−/+) invece che con i pallini. */
fun usesCounter(cls: String): Boolean = cls == "Sorcerer" || cls == "Monk"

fun slotsFor(cls: String, level: Int, sub: String = ""): List<Int> {
    val lv = level.coerceIn(1, 20)
    val out = MutableList(9) { 0 }
    if (isThirdCaster(cls) && !castsAsThird(cls, sub)) return out
    when (cls) {
        "Bard", "Cleric", "Druid", "Sorcerer", "Wizard" ->
            FULL[lv - 1].forEachIndexed { i, ch -> out[i] = ch.digitToInt() }
        "Artificer" ->
            (if (lv == 1) "2" else HALF[lv - 1]).forEachIndexed { i, ch -> out[i] = ch.digitToInt() }
        "Paladin", "Ranger" ->
            HALF[lv - 1].forEachIndexed { i, ch -> out[i] = ch.digitToInt() }
        "Fighter", "Rogue" ->
            THIRD[lv - 1].forEachIndexed { i, ch -> out[i] = ch.digitToInt() }
        "Warlock" -> {
            val (n, l) = when {
                lv == 1 -> 1 to 1
                lv == 2 -> 2 to 1
                lv <= 4 -> 2 to 2
                lv <= 6 -> 2 to 3
                lv <= 8 -> 2 to 4
                lv <= 10 -> 2 to 5
                lv <= 16 -> 3 to 5
                else -> 4 to 5
            }
            out[l - 1] = n
            // Mystic Arcanum: un uso per ogni livello 6-9, ripristinato solo con il riposo lungo
            if (lv >= 11) out[5] = 1
            if (lv >= 13) out[6] = 1
            if (lv >= 15) out[7] = 1
            if (lv >= 17) out[8] = 1
        }
    }
    return out
}

fun autoResMax(cls: String, level: Int): Int = when (cls) {
    "Sorcerer", "Monk" -> if (level >= 2) level else 0
    "Paladin" -> if (level >= 3) 1 else 0
    "Druid" -> if (level >= 2) 2 else 0
    "Cleric" -> when {
        level < 2 -> 0
        level < 6 -> 1
        level < 18 -> 2
        else -> 3
    }
    else -> 0
}

fun GameChar.longRest(): GameChar = copy(slotsUsed = List(9) { 0 }, resUsed = 0, multi = multi.map { it.copy(resUsed = 0) })

val SHORT_REST_CLASSES = setOf("Cleric", "Warlock", "Monk", "Paladin", "Druid")

fun GameChar.shortRest(): GameChar {
    val resetRes = { cls: String -> cls in setOf("Cleric", "Monk", "Paladin", "Druid") }
    var n = copy(
        resUsed = if (resetRes(cls)) 0 else resUsed,
        multi = multi.map { if (resetRes(it.cls)) it.copy(resUsed = 0) else it },
    )
    val pact = entries().filter { it.cls == "Warlock" }
    if (pact.isNotEmpty()) {
        // il riposo breve ripristina gli slot del Patto (livello 5 o inferiore), non gli Arcanum (6-9)
        if (multi.isEmpty()) {
            n = n.copy(slotsUsed = slotsUsed.mapIndexed { i, u -> if (i < 5) 0 else u })
        } else {
            val back = MutableList(9) { 0 }
            pact.forEach { w -> slotsFor("Warlock", w.level).forEachIndexed { i, x -> if (i < 5) back[i] += x } }
            n = n.copy(slotsUsed = slotsUsed.mapIndexed { i, u -> (u - back[i]).coerceAtLeast(0) })
        }
    }
    return n
}

/* ---------- JSON ---------- */

fun Spell.toJson(withId: Boolean): JSONObject = JSONObject().apply {
    if (withId) put("id", id)
    put("name", name)
    put("book", book)
    put("level", level)
    put("school", school)
    put("castingTime", castingTime)
    put("range", range)
    put("components", components)
    put("duration", duration)
    put("ritual", ritual)
    put("concentration", concentration)
    put("classes", JSONArray(classes))
    put("damage", JSONArray(damage))
    put("save", save)
    put("stats", JSONArray(stats))
    put("statText", JSONArray(statText))
    put("text", text)
}

private fun readStrings(v: Any?): List<String> {
    val out = mutableListOf<String>()
    if (v is JSONArray) {
        for (i in 0 until v.length()) out.add(v.optString(i))
    } else if (v is String) {
        out.addAll(v.split(",").map { it.trim() }.filter { it.isNotEmpty() })
    }
    return out
}

fun spellFromJson(o: JSONObject, id: String = newId(), custom: Boolean = true): Spell = Spell(
    id = id,
    name = o.optString("name", "Unnamed").ifBlank { "Unnamed" },
    book = o.optString("book", ""),
    level = o.optInt("level", 0).coerceIn(0, 9),
    school = o.optString("school", ""),
    castingTime = o.optString("castingTime", "1 action"),
    range = o.optString("range", ""),
    components = o.optString("components", ""),
    duration = o.optString("duration", ""),
    ritual = o.optBoolean("ritual", false),
    concentration = o.optBoolean("concentration", false),
    classes = readStrings(o.opt("classes")),
    damage = readStrings(o.opt("damage")),
    save = o.optString("save", o.optString("savingThrow", "")).uppercase(),
    stats = readStrings(o.opt("stats")),
    statText = readStrings(o.opt("statText")),
    text = o.optString("text", ""),
    custom = custom,
)

private fun ints(a: JSONArray?, size: Int): List<Int> =
    List(size) { i -> a?.optInt(i, 0) ?: 0 }

/* ---------- spell incorporate ---------- */

private fun loadBuiltin(context: Context): List<Spell> = try {
    val text = context.readRaw("builtin_spells")
    val arr = JSONArray(text)
    (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        spellFromJson(o, o.getString("id"), custom = false)
    }
} catch (e: Exception) {
    emptyList()
}

/* ---------- stato salvato sul dispositivo ---------- */

fun GameChar.toJson(): JSONObject = JSONObject().apply {
    put("id", id); put("name", name); put("cls", cls); put("subclass", subclass); put("race", race)
    put("species", species); put("speciesSpell", speciesSpell)
    put("raceChoices", JSONObject(raceChoices))
    put("infusions", JSONArray(infusions))
    put("feats", JSONArray(feats))
    put("pact", pact); put("invocations", JSONArray(invocations))
    put("prodigySchool", prodigySchool)
    put("picks", JSONObject().also { o -> picks.forEach { (k, v) -> o.put(k, JSONArray(v)) } })
    put("icon", icon); put("level", level); put("color", color)
    put("known", JSONArray(known)); put("prepared", JSONArray(prepared))
    put("saveDc", saveDc); put("attackBonus", attackBonus)
    put("knownCount", knownCount); put("preparedCount", preparedCount)
    put("slotsMax", JSONArray(slotsMax)); put("slotsUsed", JSONArray(slotsUsed))
    put("resMax", resMax); put("resUsed", resUsed); put("variant", variant); put("hidden", JSONArray(hidden))
    put("spellClass", JSONObject().also { o -> spellClass.forEach { (k, v) -> o.put(k, v) } })
    put("multi", JSONArray().also { a -> multi.forEach { e -> a.put(JSONObject().apply {
        put("cls", e.cls); put("subclass", e.subclass); put("level", e.level); put("variant", e.variant)
        put("saveDc", e.saveDc); put("attackBonus", e.attackBonus); put("knownCount", e.knownCount)
        put("preparedCount", e.preparedCount); put("resMax", e.resMax); put("resUsed", e.resUsed)
    }) } })
}

fun charFromJson(co: JSONObject): GameChar = GameChar(
    id = co.optString("id", newId()).ifBlank { newId() },
    name = co.optString("name", "Character"),
    cls = co.optString("cls", ""),
    subclass = co.optString("subclass", ""),
    race = co.optString("race", ""),
    species = co.optString("species", ""),
    pact = co.optString("pact", ""),
    invocations = co.optJSONArray("invocations")?.let { a -> (0 until a.length()).map { a.getString(it) } } ?: emptyList(),
    prodigySchool = co.optString("prodigySchool", ""),
    feats = co.optJSONArray("feats")?.let { a -> (0 until a.length()).map { a.getString(it) } } ?: emptyList(),
    picks = co.optJSONObject("picks")?.let { o ->
        o.keys().asSequence().associateWith { k -> o.getJSONArray(k).let { a -> (0 until a.length()).map { a.getString(it) } } }
    } ?: emptyMap(),
    speciesSpell = co.optString("speciesSpell", ""),
    infusions = co.optJSONArray("infusions")?.let { a -> (0 until a.length()).map { a.getString(it) } } ?: emptyList(),
    raceChoices = co.optJSONObject("raceChoices")?.let { o -> o.keys().asSequence().associateWith { o.getString(it) } } ?: emptyMap(),
    icon = co.optString("icon", ""),
    level = co.optInt("level", 1).coerceIn(1, 20),
    color = co.optInt("color", DEFAULT_ACCENT),
    known = readStrings(co.optJSONArray("known")),
    prepared = readStrings(co.optJSONArray("prepared")),
    saveDc = co.optInt("saveDc", 8),
    attackBonus = co.optInt("attackBonus", 0),
    knownCount = co.optInt("knownCount", 0),
    preparedCount = co.optInt("preparedCount", 0),
    slotsMax = ints(co.optJSONArray("slotsMax"), 9),
    slotsUsed = ints(co.optJSONArray("slotsUsed"), 9),
    resMax = co.optInt("resMax", 0),
    resUsed = co.optInt("resUsed", 0),
    variant = co.optString("variant", ""),
    hidden = readStrings(co.optJSONArray("hidden")),
    spellClass = co.optJSONObject("spellClass")?.let { o -> o.keys().asSequence().associateWith { o.getString(it) } } ?: emptyMap(),
    multi = co.optJSONArray("multi")?.let { a -> (0 until a.length()).map { i -> a.getJSONObject(i).let { e ->
        ClassLevel(e.optString("cls"), e.optString("subclass"), e.optInt("level", 1), e.optString("variant"),
            e.optInt("saveDc", 8), e.optInt("attackBonus", 0), e.optInt("knownCount", 0), e.optInt("preparedCount", 0),
            e.optInt("resMax", 0), e.optInt("resUsed", 0))
    } } } ?: emptyList(),
)


class Store(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = context.getSharedPreferences("mirabila_spell", Context.MODE_PRIVATE)

    /** Spell incorporate nell'app (res/raw/builtin_spells.json), non modificabili. */
    val builtin: List<Spell> = loadBuiltin(context)

    /** Sottoclassi e spell concesse (res/raw/subclasses.json). */
    val subclassData = SubclassData(context)

    val custom = mutableStateListOf<Spell>()
    val chars = mutableStateListOf<GameChar>()
    val favorites = mutableStateListOf<String>()
    var accent by mutableIntStateOf(DEFAULT_ACCENT)
    var dark by mutableStateOf(true)

    init {
        load()
    }

    val allSpells: List<Spell> get() = builtin + custom

    private fun load() {
        val raw = prefs.getString("state_v2", null) ?: return
        try {
            val o = JSONObject(raw)
            val cs = o.optJSONArray("custom") ?: JSONArray()
            for (i in 0 until cs.length()) {
                val so = cs.getJSONObject(i)
                custom.add(spellFromJson(so, so.optString("id", newId())))
            }
            val ch = o.optJSONArray("chars") ?: JSONArray()
            for (i in 0 until ch.length()) chars.add(charFromJson(ch.getJSONObject(i)))
            val fv = o.optJSONArray("favorites")
            if (fv != null) for (i in 0 until fv.length()) favorites.add(fv.optString(i))
            accent = o.optInt("accent", DEFAULT_ACCENT)
            dark = o.optBoolean("dark", true)
        } catch (e: Exception) {
            // dati illeggibili: si riparte da zero
        }
    }

    fun save() {
        val o = JSONObject()
        o.put("custom", JSONArray().also { a -> custom.forEach { a.put(it.toJson(true)) } })
        o.put("chars", JSONArray().also { a -> chars.forEach { a.put(it.toJson()) } })
        o.put("favorites", JSONArray(favorites.toList()))
        o.put("accent", accent)
        o.put("dark", dark)
        prefs.edit().putString("state_v2", o.toString()).apply()
        BackupScheduler.write(appContext, exportBackup())
    }

    /** Backup: personaggi, spell custom e preferiti in un unico file JSON. */
    fun exportBackup(): String = JSONObject().apply {
        put("app", "Mirabila Spell")
        put("version", 1)
        put("characters", JSONArray().also { a -> chars.forEach { a.put(it.toJson()) } })
        put("customSpells", JSONArray().also { a -> custom.forEach { a.put(it.toJson(true)) } })
        put("favorites", JSONArray(favorites.toList()))
    }.toString(2)

    /**
     * Ripristina un backup: i personaggi con lo stesso ID vengono sostituiti, gli altri aggiunti.
     * Restituisce (personaggi importati, spell custom importate).
     */
    fun importBackup(text: String): Pair<Int, Int> {
        val o = JSONObject(text)
        val ch = o.optJSONArray("characters") ?: throw IllegalArgumentException("This is not a characters backup")
        var spells = 0
        val cs = o.optJSONArray("customSpells") ?: JSONArray()
        for (i in 0 until cs.length()) {
            val so = cs.getJSONObject(i)
            val s = spellFromJson(so, so.optString("id", newId()).ifBlank { newId() })
            val idx = custom.indexOfFirst { it.id == s.id }
            if (idx >= 0) custom[idx] = s else custom.add(s)
            spells++
        }
        var n = 0
        for (i in 0 until ch.length()) {
            val c = charFromJson(ch.getJSONObject(i))
            val idx = chars.indexOfFirst { it.id == c.id }
            if (idx >= 0) chars[idx] = c else chars.add(c)
            n++
        }
        val fv = o.optJSONArray("favorites")
        if (fv != null) {
            for (i in 0 until fv.length()) {
                val id = fv.optString(i)
                if (id.isNotBlank() && id !in favorites) favorites.add(id)
            }
        }
        save()
        return n to spells
    }

    fun addSpell(s: Spell) { custom.add(s); save() }

    fun updateSpell(s: Spell) {
        val i = custom.indexOfFirst { it.id == s.id }
        if (i >= 0) { custom[i] = s; save() }
    }

    fun deleteSpell(id: String) {
        custom.removeAll { it.id == id }
        favorites.remove(id)
        for (i in chars.indices) {
            chars[i] = chars[i].copy(
                known = chars[i].known.filter { it != id },
                prepared = chars[i].prepared.filter { it != id },
            )
        }
        save()
    }

    fun copySpell(s: Spell): Spell {
        val n = s.copy(id = newId(), custom = true)
        custom.add(n); save()
        return n
    }

    fun longRestAll() {
        for (i in chars.indices) chars[i] = chars[i].longRest()
        save()
    }

    fun importSpells(list: List<Spell>) { custom.addAll(list); save() }

    fun exportJson(): String =
        JSONArray().also { a -> custom.forEach { a.put(it.toJson(false)) } }.toString(2)

    /** Personaggio non ancora salvato: viene aggiunto solo con addChar(). */
    fun draftChar(): GameChar = GameChar(
        id = newId(), name = "", cls = "", subclass = "", race = "", icon = "", level = 1, color = accent,
        known = emptyList(), prepared = emptyList(), saveDc = 8, attackBonus = 0, knownCount = 0, preparedCount = 0,
        slotsMax = List(9) { 0 }, slotsUsed = List(9) { 0 }, resMax = 0, resUsed = 0,
    )

    fun addChar(c: GameChar) { chars.add(c); save() }

    fun updateChar(c: GameChar) {
        val i = chars.indexOfFirst { it.id == c.id }
        if (i >= 0) { chars[i] = c; save() }
    }

    /** Sposta un personaggio nell'elenco (delta = -1 su, +1 giù). */
    fun moveChar(id: String, delta: Int) {
        val i = chars.indexOfFirst { it.id == id }
        val j = i + delta
        if (i < 0 || j < 0 || j >= chars.size) return
        val c = chars[i]; chars[i] = chars[j]; chars[j] = c
        save()
    }

    fun deleteChar(id: String) { chars.removeAll { it.id == id }; save() }

    fun toggleKnown(charId: String, spellId: String, cls: String? = null) {
        val c = chars.firstOrNull { it.id == charId } ?: return
        val k = if (spellId in c.known) c.known - spellId else c.known + spellId
        updateChar(withSource(c.copy(known = k), spellId, cls, spellId !in c.known))
    }

    fun togglePrepared(charId: String, spellId: String, cls: String? = null) {
        val c = chars.firstOrNull { it.id == charId } ?: return
        val p = if (spellId in c.prepared) c.prepared - spellId else c.prepared + spellId
        updateChar(withSource(c.copy(prepared = p), spellId, cls, spellId !in c.prepared))
    }

    /** Ricorda la classe scelta all'aggiunta; la dimentica quando la spell non è più né Known né Prepared. */
    private fun withSource(c: GameChar, spellId: String, cls: String?, added: Boolean): GameChar {
        var map = c.spellClass
        if (added && cls != null && spellId !in map) map = map + (spellId to cls)
        if (spellId !in c.known && spellId !in c.prepared) map = map - spellId
        return if (map == c.spellClass) c else c.copy(spellClass = map)
    }

    fun toggleFavorite(id: String) {
        if (id in favorites) favorites.remove(id) else favorites.add(id)
        save()
    }

    fun setAccentColor(c: Int) { accent = c; save() }
    fun setDarkTheme(d: Boolean) { dark = d; save() }
}
