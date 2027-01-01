package it.vittorio.mirabilaspell

/** Talenti del manuale che danno incantesimi: fissi e/o a scelta. */
data class Feat(val name: String, val fixed: List<String> = emptyList(), val picks: List<SpellPick> = emptyList())

private fun pick(feat: String, title: String, count: Int, level: Int, from: String = "", ritual: Boolean = false, names: String = "", school: String = "") =
    SpellPick("Feat", feat, 0, title, count, level, level, from, school = school, ritual = ritual, names = names)

private val CASTER_LISTS = listOf("Bard", "Cleric", "Druid", "Sorcerer", "Warlock", "Wizard")

val FEATS: List<Feat> = (listOf(
    "Aberrant Nature:Hypnotic Pattern", "Air Shaman:Gust of Wind,Warding Wind,Control Winds",
    "Cartomancer:Prestidigitation", "Dao Heritage:Detect Magic", "Dendron Harvest:Speak with Plants",
    "Djinn Heritage:Detect Magic", "Drow High Magic:Detect Magic,Levitate,Dispel Magic", "Efreeti Heritage:Detect Magic",
    "Firbolg Beast Magic:Speak with Animals,Speak with Plants,Beast Sense", "Gift of the Metallic Dragon:Cure Wounds",
    "Magical Item Savant:Identify", "Marid Heritage:Detect Magic", "Night Sky Dweller:Dream,See Invisibility",
    "Raven Queen’s Favorite:Speak with Animals,Shadow Blade", "Rune Shaper:Comprehend Languages",
    "Sea Ferrier:Water Walk,Control Water", "Seasonal Power:Druidcraft",
    "Svirfneblin Magic:Nondetection,Blindness/Deafness,Blur,Disguise Self", "Telekinetic:Mage Hand",
    "Telepathic:Detect Thoughts", "Triton Deep Magic:Create or Destroy Water,Water Jet,Water Breathing",
).map { val (n, s) = it.split(":"); Feat(n, s.split(",")) } + listOf(
    Feat("Artificer Initiate", picks = listOf(pick("Artificer Initiate", "Cantrip", 1, 0, "Artificer"), pick("Artificer Initiate", "1st level", 1, 1, "Artificer"))),
    Feat("Adept of the Black Robes", picks = listOf(pick("Adept of the Black Robes", "2nd level", 1, 2, school = "Enchantment,Necromancy"))),
    Feat("Adept of the Red Robes", picks = listOf(pick("Adept of the Red Robes", "2nd level", 1, 2, school = "Illusion,Transmutation"))),
    Feat("Adept of the White Robes", picks = listOf(pick("Adept of the White Robes", "2nd level", 1, 2, school = "Abjuration,Divination"))),
    Feat("Aberrant Dragonmark", picks = listOf(pick("Aberrant Dragonmark", "Cantrip", 1, 0, "Sorcerer"), pick("Aberrant Dragonmark", "1st level", 1, 1, "Sorcerer"))),
    Feat("Initiate of High Sorcery (Nuitari)", picks = listOf(
        pick("Initiate of High Sorcery (Nuitari)", "Cantrip", 1, 0, "Wizard"),
        pick("Initiate of High Sorcery (Nuitari)", "Nuitari spells", 2, 1, names = "Dissonant Whispers,False Life,Hex,Ray of Sickness"),
    )),
    Feat("Initiate of High Sorcery (Lunitari)", picks = listOf(
        pick("Initiate of High Sorcery (Lunitari)", "Cantrip", 1, 0, "Wizard"),
        pick("Initiate of High Sorcery (Lunitari)", "Lunitari spells", 2, 1, names = "Color Spray,Disguise Self,Feather Fall,Longstrider"),
    )),
    Feat("Initiate of High Sorcery (Solinari)", picks = listOf(
        pick("Initiate of High Sorcery (Solinari)", "Cantrip", 1, 0, "Wizard"),
        pick("Initiate of High Sorcery (Solinari)", "Solinari spells", 2, 1, names = "Comprehend Languages,Detect Evil and Good,Protection from Evil and Good,Shield"),
    )),
    Feat("Divinely Favored", listOf("Augury"), listOf(
        pick("Divinely Favored", "Cantrip", 1, 0, "Cleric"),
        pick("Divinely Favored", "1st level if Evil", 1, 1, "Warlock"),
        pick("Divinely Favored", "1st level if Good", 1, 1, "Cleric"),
        pick("Divinely Favored", "1st level if Neutral", 1, 1, "Druid"),
    )),
    Feat("Call of the Pack Kanine", listOf("Thunderclap")),
    Feat("Cartomancer", listOf("Prestidigitation")),
    Feat("Seasonal Power", listOf("Druidcraft")),
    Feat("Telekinetic", listOf("Mage Hand")),
    Feat("Svirfneblin Magic", listOf("Blindness/Deafness", "Blur", "Disguise Self")),
    Feat("Scion of the Outer Planes", picks = listOf(pick("Scion of the Outer Planes", "Planar cantrip", 1, 0,
        names = "Minor Illusion,Chill Touch,Sacred Flame,Guidance,Mage Hand"))),
    Feat("Rune Shaper", listOf("Comprehend Languages"), listOf(pick("Rune Shaper", "Rune spells (up to your proficiency bonus)", 6, 1,
        names = "Fog Cloud,Inflict Wounds,Chromatic Orb,Disguise Self,Burning Hands,Speak with Animals,Armor of Agathys,Goodberry,Longstrider,Command,Entangle,Sanctuary,Thunderwave"))),
    Feat("Prodigy"), // scuola a scelta: elenco in fondo a Known
    Feat("Deep Trance", picks = listOf(pick("Deep Trance", "1st level", 1, 1, "Wizard"))),
    Feat("Fey Touched", listOf("Misty Step"), listOf(pick("Fey Touched", "1st level", 1, 1, school = "Divination,Enchantment"))),
    Feat("Shadow Touched", listOf("Invisibility"), listOf(pick("Shadow Touched", "1st level", 1, 1, school = "Illusion,Necromancy"))),
    Feat("Spell Sniper", picks = listOf(pick("Spell Sniper", "Attack cantrip", 1, 0,
        names = "Fire Bolt,Ray of Frost,Eldritch Blast,Chill Touch,Produce Flame,Shocking Grasp,Thorn Whip"))),
) + CASTER_LISTS.flatMap { c ->
    val mi = "Magic Initiate ($c)"; val rc = "Ritual Caster ($c)"
    listOf(
        Feat(mi, picks = listOf(pick(mi, "Cantrips", 2, 0, c), pick(mi, "1st level", 1, 1, c))),
        Feat(rc, picks = listOf(
            pick(rc, "Rituals", 2, 1, c, ritual = true),
            // rituali copiati in seguito nel libro: senza limite, di qualsiasi livello
            SpellPick("Feat", rc, 0, "Added rituals", UNLIMITED, 1, 9, c, ritual = true, auto = false),
        )),
    )
}).sortedBy { it.name }

fun featNamed(name: String): Feat? = FEATS.firstOrNull { it.name == name }

/** Talenti con una razza come prerequisito (se più di una, separate da virgola). */
private val FEAT_RACES: Map<String, String> = mapOf(
    "Aberrant Nature" to "Umidum", "Air Shaman" to "Elf (Avariel)", "Dao Heritage" to "Genasi (Earth)",
    "Deep Trance" to "Elf (High)", "Dendron Harvest" to "Dendron", "Djinn Heritage" to "Genasi (Air)",
    "Drow High Magic" to "Elf (Drow)", "Efreeti Heritage" to "Genasi (Fire)", "Firbolg Beast Magic" to "Firbolg",
    "Marid Heritage" to "Genasi (Water)", "Night Sky Dweller" to "Elf (Pallid)",
    "Prodigy" to "Half-Elf,Half-Orc,Human", "Raven Queen’s Favorite" to "Elf (Shadar-Kai)",
    "Sea Ferrier" to "Elf (Sea)", "Seasonal Power" to "Elf (Eladrin)", "Svirfneblin Magic" to "Gnome (Deep)",
    "Triton Deep Magic" to "Triton",
)

/** "Half-Elf" vale per tutte le discendenze Half-Elf. */
fun featAllowed(feat: String, race: String): Boolean {
    val req = FEAT_RACES[feat] ?: return true
    return req.split(",").any { it == race || (it == "Half-Elf" && race.startsWith("Half-Elf")) }
}
