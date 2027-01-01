package it.vittorio.mirabilaspell

/** Pact Boon e invocazioni del Warlock che danno incantesimi. */
val PACT_BOONS = listOf("Pact of the Blade", "Pact of the Chain", "Pact of the Tome", "Pact of the Talisman")

data class Invocation(val name: String, val level: Int, val spell: String = "", val pact: String = "")

val INVOCATIONS: List<Invocation> = listOf(
    "Armor of Shadows:2:Mage Armor", "Ascendant Step:9:Levitate", "Beast Speech:2:Speak with Animals",
    "Bewitching Whispers:7:Compulsion", "Book of Ancient Secrets:3::Tome", "Chains of Carceri:15:Hold Monster:Chain",
    "Dreadful Word:7:Confusion", "Eldritch Sight:2:Detect Magic", "Far Scribe:5:Sending:Tome", "Fiendish Vigor:2:False Life",
    "Gift of the Depths:5:Water Breathing", "Mask of Many Faces:2:Disguise Self", "Master of Myriad Forms:15:Alter Self",
    "Minions of Chaos:9:Conjure Elemental", "Mire the Mind:5:Slow", "Misty Visions:2:Silent Image", "Otherworldly Leap:9:Jump",
    "Sculptor of Flesh:7:Polymorph", "Shroud of Shadow:15:Invisibility", "Sign of Ill Omen:5:Bestow Curse",
    "Thief of Five Fates:2:Bane", "Trickster’s Escape:7:Freedom of Movement", "Undying Servitude:5:Animate Dead",
    "Visions of Distant Realms:15:Arcane Eye", "Whispers of the Grave:9:Speak with Dead",
).map { val p = it.split(":"); Invocation(p[0], p[1].toInt(), p[2], p.getOrNull(3)?.let { x -> "Pact of the $x" } ?: "") }

fun GameChar.warlockLevel(): Int = entries().filter { it.cls == "Warlock" }.sumOf { it.level }

fun GameChar.availableInvocations(): List<Invocation> {
    val lv = warlockLevel()
    return INVOCATIONS.filter { lv >= it.level && (it.pact.isEmpty() || it.pact == pact) }
}

/** Incantesimi fissi da Pact Boon e invocazioni: id spell -> provenienza. */
fun GameChar.warlockGrants(): List<Pair<String, String>> {
    val lv = warlockLevel()
    val boon = if (lv >= 3 && pact == "Pact of the Chain") listOf(spellId("Find Familiar") to "Warlock ($pact)") else emptyList()
    val adept = raceChoices["group:Feat:Eldritch Adept"].orEmpty()
    val fromFeat = if ("Eldritch Adept" !in feats) emptyList() else
        INVOCATIONS.filter { it.name == adept && it.spell.isNotEmpty() }.map { spellId(it.spell) to "Eldritch Adept (${it.name})" }
    return fromFeat + boon + availableInvocations().filter { it.name in invocations && it.spell.isNotEmpty() }
        .map { spellId(it.spell) to "Warlock (${it.name})" }
}
