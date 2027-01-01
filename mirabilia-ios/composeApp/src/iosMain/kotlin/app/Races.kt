package it.vittorio.mirabilaspell

/** Razze del manuale: "Nome|livello:Spell,Spell;...". "?" = scegli un cantrip dall'elenco, "*Classe" = cantrip dalla lista di quella classe. */
private val RACE_DATA = """
Aarakocra|3:Gust of Wind
Aasimar|1:Light
Autognome
Aracnidas
Brattoli
Bugbear
Centaur
Changeling
Chrovis|1:Guidance,True Strike;3:Augury
Dendron|1:Druidcraft
Dhampir
Dragonborn (Chromatic)
Dragonborn (Draconblood)|1:Thaumaturgy
Dragonborn (Gem)
Dragonborn (Metallic)
Dragonborn (Ravenite)
Dwarf
Dwarf (Duergar)|3:Enlarge/Reduce;5:Invisibility
Elf (Astral)|?Dancing Lights,Light,Sacred Flame
Elf (Avariel)
Elf (Drow)|1:Dancing Lights;3:Faerie Fire;5:Darkness
Elf (Eladrin)
Elf (High)|*Wizard|3:Detect Magic;5:Misty Step
Elf (Pallid)|1:Light;3:Sleep;5:Invisibility
Elf (Sea)
Elf (Shadar-Kai)
Elf (Wood)|1:Druidcraft;3:Longstrider;5:Pass Without Trace
Fairy|1:Druidcraft;3:Faerie Fire;5:Enlarge/Reduce
Firbolg|1:Detect Magic,Disguise Self
Genasi (Air)|1:Gust,Shocking Grasp;3:Feather Fall;5:Levitate
Genasi (Earth)|1:Blade Ward,Mold Earth;5:Pass Without Trace
Genasi (Fire)|1:Control Flames,Produce Flame;3:Burning Hands;5:Flame Blade
Genasi (Water)|1:Shape Water,Acid Splash;3:Create or Destroy Water;5:Water Walk
Giff
Githyanki|1:Mage Hand;3:Jump;5:Misty Step
Githzerai|1:Mage Hand;3:Shield;5:Detect Thoughts
Gnome (Deep)|3:Disguise Self;5:Nondetection
Gnome (Forest)|1:Minor Illusion;3:Blur
Gnome (Rock)
Goblin
Goliath
Grippli
Grung
Hadozee
Half-Elf (Astral)
Half-Elf (Avariel)
Half-Elf (Drow)
Half-Elf (Eladrin)
Half-Elf (High)|*Wizard
Half-Elf (Pallid)
Half-Elf (Sea)
Half-Elf (Shadar-Kai)
Half-Elf (Wood)
Half-Orc
Harengon
Hexblood|1:Disguise Self,Hex
Hobgoblin
Human
Humoth
Kalashtar|1:Vicious Mockery
Kanine
Kender
Kenku
Kobold|*Sorcerer
Leonin
Lizardfolk
Loxodon
Minotaur
Orc
Owlin|1:Detect Magic
Plasmoid
Reborn
Satyr
Shifter
Simic Hybrid
Tabaxi
Thri-kreen
Tiefling (Chthonic)|1:Thaumaturgy;3:False Life;5:Ray of Enfeeblement
Tiefling (Demonic)|1:Thaumaturgy;3:Cause Fear;5:Crown of Madness
Tiefling (Diabolic)|1:Thaumaturgy;3:Hellish Rebuke;5:Darkness
Tiefling (Yugoloth)|1:Thaumaturgy;3:Charm Person;5:Misty Step
Tortle
Triton|1:Fog Cloud;3:Gust of Wind;5:Wall of Water
Umidum|1:Sleep
Vedalken
Verdan
Warforged
Yuan-ti|1:Poison Spray,Animal Friendship;3:Suggestion
Custom Lineage
"""

data class Race(
    val name: String,
    val grants: List<GrantedSpell>,
    val choices: List<String>,   // id dei cantrip tra cui scegliere
    val choiceList: String,      // classe da cui scegliere il cantrip (vuoto se nessuna)
) {
    val needsChoice: Boolean get() = choices.isNotEmpty() || choiceList.isNotEmpty()
    fun options(all: List<Spell>): List<Spell> =
        if (choiceList.isNotEmpty()) all.filter { it.level == 0 && choiceList in it.classes }
        else choices.mapNotNull { id -> all.firstOrNull { it.id == id } }
}

internal fun spellId(name: String) = "mir-" + name.lowercase().replace(Regex("[^a-z0-9]+"), "-")

val RACES: List<Race> = RACE_DATA.trim().lines().map { line ->
    val parts = line.trim().split("|")
    var choices = emptyList<String>()
    var list = ""
    val grants = mutableListOf<GrantedSpell>()
    parts.drop(1).forEach { p ->
        when {
            p.startsWith("?") -> choices = p.drop(1).split(",").map(::spellId)
            p.startsWith("*") -> list = p.drop(1)
            else -> p.split(";").forEach { group ->
                val (lvl, names) = group.split(":")
                names.split(",").forEach { grants += GrantedSpell(spellId(it), it, lvl.toInt(), null) }
            }
        }
    }
    Race(parts[0], grants, choices, list)
}

fun raceNamed(name: String): Race? = RACES.firstOrNull { it.name == name }
