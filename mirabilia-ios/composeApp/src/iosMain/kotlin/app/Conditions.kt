package it.vittorio.mirabilaspell

// Condizioni della versione personalizzata (Homebrewery) fornita dall'utente.
data class Condition(val name: String, val text: String)

val CONDITIONS: List<Condition> = listOf(
    Condition("Blinded", "A blinded creature can't see and automatically fails any ability check that requires sight.\nAttack rolls against the creature have advantage, and the creature's attack rolls have disadvantage."),
    Condition("Charmed", "A charmed creature can't attack the charmer or target the charmer with harmful abilities or magical effects.\nThe charmer has advantage on any ability check to interact socially with the creature."),
    Condition("Deafened", "A deafened creature can't hear and automatically fails any ability check that requires hearing."),
    Condition("Exhaustion", "Some special abilities and environmental hazards, such as starvation and the long-term effects of freezing or scorching temperatures, can lead to a special condition called exhaustion. Exhaustion is measured in six levels. An effect can give a creature one or more levels of exhaustion, as specified in the effect's description.\n\nLevel 1: Disadvantage on ability checks\nLevel 2: Speed halved\nLevel 3: Disadvantage on attack rolls, saving throws and your saves DCs are reduced by 3\nLevel 4: Hit point maximum halved and your saves DCs are reduced by 4\nLevel 5: Speed reduced to 0 and your saves DCs are reduced by 5\nLevel 6: Death"),
    Condition("Frightened", "A frightened creature has disadvantage on ability checks and attack rolls while the source of its fear is within line of sight.\nThe creature can't willingly move closer to the source of its fear."),
    Condition("Grappled", "A grappled creature's speed becomes 0, and it can't benefit from any bonus to its speed.\nThe condition ends if the grappler is incapacitated.\nThe condition also ends if an effect removes the grappled creature from the reach of the grappler or grappling effect."),
    Condition("Incapacitated", "An incapacitated creature can't take actions or reactions."),
    Condition("Invisible", "An invisible creature is impossible to see without the aid of magic or a special sense. For the purpose of hiding, the creature is heavily obscured. The creature's location can be detected by any noise it makes or any tracks it leaves.\nAttack rolls against the creature have disadvantage, and the creature's attack rolls have advantage."),
    Condition("Paralyzed", "A paralyzed creature is incapacitated and can't move or speak.\nThe creature automatically fails Strength and Dexterity saving throws.\nAttack rolls against the creature have advantage.\nAny attack that hits the creature is a critical hit if the attacker is within 5 feet of the creature."),
    Condition("Petrified", "A petrified creature is transformed, along with any nonmagical object it is wearing or carrying, into a solid inanimate substance (usually stone). Its weight increases by a factor of ten, and it ceases aging.\nThe creature is incapacitated, can't move or speak, and is unaware of its surroundings.\nAttack rolls against the creature have advantage.\nThe creature automatically fails Strength and Dexterity saving throws.\nThe creature has resistance to all damage.\nThe creature is immune to poison and disease, although a poison or disease already in its system is suspended, not neutralized."),
    Condition("Poisoned", "A poisoned creature has disadvantage on attack rolls and ability checks."),
    Condition("Prone", "A prone creature's only movement option is to crawl, unless it stands up and thereby ends the condition.\nThe creature has disadvantage on attack rolls.\nAn attack roll against the creature has advantage if the attacker is within 5 feet of the creature. Otherwise, the attack roll has disadvantage."),
    Condition("Restrained", "A restrained creature's speed becomes 0, and it can't benefit from any bonus to its speed.\nAttack rolls against the creature have advantage, and the creature's attack rolls have disadvantage.\nThe creature has disadvantage on Dexterity saving throws."),
    Condition("Stunned", "A stunned creature is incapacitated, can't move, and can speak only falteringly.\nThe creature automatically fails Strength and Dexterity saving throws.\nAttack rolls against the creature have advantage."),
    Condition("Unconscious", "An unconscious creature is incapacitated, can't move or speak, and is unaware of its surroundings.\nThe creature drops whatever it's holding and falls prone.\nThe creature automatically fails Strength and Dexterity saving throws.\nAttack rolls against the creature have advantage.\nAny attack that hits the creature is a critical hit if the attacker is within 5 feet of the creature."),
)

/**
 * Condizioni citate nel testo di una spell (parola intera, senza distinguere maiuscole),
 * più quelle citate a loro volta nel testo delle condizioni trovate.
 */
fun conditionsIn(text: String): List<Condition> {
    val found = mutableListOf<Condition>()
    val queue = ArrayDeque<String>()
    queue.add(text)
    while (queue.isNotEmpty()) {
        val t = queue.removeFirst()
        for (c in CONDITIONS) {
            if (c !in found && Regex("\\b" + c.name + "\\b", RegexOption.IGNORE_CASE).containsMatchIn(t)) {
                found.add(c)
                queue.add(c.text)
            }
        }
    }
    return found
}
