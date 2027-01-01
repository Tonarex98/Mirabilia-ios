package it.vittorio.mirabilaspell

const val UNLIMITED = 999
const val SPELL_STORING = "Spell-Storing Item"

/** Spell a scelta date da classi, sottoclassi e opzioni di classe. */
data class SpellPick(
    val cls: String, val sub: String, val at: Int, val title: String, val count: Int,
    val min: Int = 0, val max: Int = 0,             // livelli ammessi (0 = cantrip)
    val from: String = "",                          // liste di classe (vuoto = tutte)
    val school: String = "", val ritual: Boolean = false,
    val names: String = "",                         // elenco chiuso
    val needs: String = "",                         // Pact Boon o invocazione richiesta
    val casting: String = "",                       // tempo di lancio richiesto
    val auto: Boolean = true,                       // false = opzione facoltativa, niente finestra automatica
) {
    val key: String get() = "$cls|$sub|$title"
    val source: String get() = if (title == SPELL_STORING) title else if (cls == "Feat") sub else if (sub.isEmpty()) cls else "$cls ($sub)"
    fun options(all: List<Spell>): List<Spell> = all.filter { s ->
        if (names.isNotEmpty()) names.split(",").any { it.equals(s.name, true) }
        else s.level in min..max && (from.isEmpty() || from.split(",").any { it in s.classes }) &&
            (school.isEmpty() || school.split(",").any { s.school.contains(it, true) }) && (!ritual || s.ritual) &&
            (casting.isEmpty() || s.castingTime.trim().startsWith(casting, ignoreCase = true))
    }
}

private val PICKS: List<SpellPick> = listOf(
    SpellPick("Artificer", "", 11, SPELL_STORING, 1, 1, 2, "Artificer", casting = "1 action", auto = false),
    SpellPick("Cleric", "Death Domain", 1, "Reaper", 1, school = "Necromancy"),
    SpellPick("Cleric", "Nature Domain", 1, "Acolyte of Nature", 2, from = "Druid"),
    SpellPick("Cleric", "Arcana Domain", 1, "Arcane Initiate", 2, from = "Wizard"),
) + (6..9).map { SpellPick("Cleric", "Arcana Domain", 17, "Arcane Mastery $it", 1, it, it, "Wizard") } + listOf(
    SpellPick("Barbarian", "Path of the Giant", 3, "Giant's Power", 1, names = "Druidcraft,Thaumaturgy"),
    SpellPick("Fighter", "Arcane Archer", 3, "Arcane Archer Lore", 1, names = "Prestidigitation,Druidcraft"),
    SpellPick("Monk", "Way of the Weave", 17, "Magic School Apotheosis", 2, names = "Globe of Invulnerability,Teleport,Hold Monster,Prismatic Spray,Mental Prison,Danse Macabre,Animate Objects"),
    SpellPick("Sorcerer", "Divine Soul", 1, "Divine Affinity", 1, names = "Cure Wounds,Inflict Wounds,Bless,Bane,Protection from Evil and Good"),
    SpellPick("Sorcerer", "Primeval Soul", 1, "Primeval cantrip", 1, from = "Druid"),
    SpellPick("Sorcerer", "Primeval Soul", 1, "Primeval spell", 1, 1, 1, "Druid"),
    SpellPick("Bard", "College of Lore", 6, "Additional Magical Secrets", 2, 0, 3),
    SpellPick("Bard", "", 10, "Magical Secrets (10)", 2, 0, 5),
    SpellPick("Bard", "", 14, "Magical Secrets (14)", 2, 0, 7),
    SpellPick("Bard", "", 18, "Magical Secrets (18)", 2, 0, 9),
    SpellPick("Warlock", "", 3, "Pact of the Tome", 3, needs = "Pact of the Tome"),
    SpellPick("Warlock", "", 3, "Book of Ancient Secrets", 2, 1, 1, ritual = true, needs = "Book of Ancient Secrets"),
    SpellPick("Warlock", "", 3, "Added rituals", UNLIMITED, 1, 9, ritual = true, needs = "Book of Ancient Secrets", auto = false),
)

/**
 * Bardo College of Spirits, Spirit Session (6° livello): una spell di Divinazione o Necromanzia
 * di qualsiasi classe, di livello non superiore agli slot del bardo né al bonus di competenza
 * (massimo numero di partecipanti al rituale).
 */
private fun GameChar.spiritSession(v: GameChar): List<SpellPick> {
    // stili di combattimento che insegnano due trucchetti
    val style = raceChoices["group:${v.cls}:Fighting Style"].orEmpty()
    // il menù dei trucchetti esiste solo con quello stile (o se un vecchio PG li aveva già scelti)
    listOf(
        SpellPick("Paladin", "", 2, "Blessed Warrior", 2, 0, 0, "Cleric"),
        SpellPick("Ranger", "", 2, "Druidic Warrior", 2, 0, 0, "Druid"),
    ).firstOrNull { it.cls == v.cls && v.level >= 2 && (it.title in style || picks[it.key].orEmpty().isNotEmpty()) }
        ?.let { return listOf(it) }
    if (v.cls != "Bard" || v.subclass != "College of Spirits" || v.level < 6) return emptyList()
    val proficiency = 2 + (totalLevel() - 1) / 4
    val max = minOf((v.level + 1) / 2, proficiency, 9)
    return listOf(SpellPick("Bard", v.subclass, 6, "Spirit Session", 1, 0, max, school = "Divination,Necromancy"))
}

fun GameChar.activePicks(): List<SpellPick> = entries().flatMap { v ->
    PICKS.filter { it.cls == v.cls && (it.sub.isEmpty() || it.sub == v.subclass) && v.level >= it.at && (it.needs.isEmpty() || it.needs == pact ||
        availableInvocations().any { i -> i.name == it.needs && i.name in invocations }) } + spiritSession(v)
} + feats.flatMap { featNamed(it)?.picks.orEmpty() }

