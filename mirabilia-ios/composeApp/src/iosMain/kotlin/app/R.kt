package it.vittorio.mirabilaspell

/** Elenco delle immagini (sostituisce la classe R di Android). L'id 0 significa "assente". */
object R {
    object drawable {
        private val names = listOf(
            "ic_cls_artificer",
            "ic_cls_barbarian",
            "ic_cls_bard",
            "ic_cls_cleric",
            "ic_cls_d20",
            "ic_cls_dnd",
            "ic_cls_druid",
            "ic_cls_fighter",
            "ic_cls_monk",
            "ic_cls_paladin",
            "ic_cls_ranger",
            "ic_cls_rogue",
            "ic_cls_sorcerer",
            "ic_cls_warlock",
            "ic_cls_wizard",
            "ic_launcher_foreground",
            "stat_060_0_a",
            "stat_060_0_t",
            "stat_061_0_a",
            "stat_061_0_t",
            "stat_101_0_a",
            "stat_101_0_t",
            "stat_111_0_a",
            "stat_111_0_t",
            "stat_296_0_a",
            "stat_296_0_t",
            "stat_520_0_a",
            "stat_520_0_t",
            "stat_536_0_a",
            "stat_536_0_t",
            "stat_537_0_a",
            "stat_537_0_t",
            "stat_538_0_a",
            "stat_538_0_t",
            "stat_539_0_a",
            "stat_539_0_t",
            "stat_540_0_a",
            "stat_540_0_t",
            "stat_541_0_a",
            "stat_541_0_t",
            "stat_542_0_a",
            "stat_542_0_t",
            "stat_543_0_a",
            "stat_543_0_t",
            "stat_546_0_a",
            "stat_546_0_t",
            "stat_547_0_a",
            "stat_547_0_t",
            "stat_548_0_a",
            "stat_548_0_t",
        )
        const val ic_cls_artificer = 1
        const val ic_cls_barbarian = 2
        const val ic_cls_bard = 3
        const val ic_cls_cleric = 4
        const val ic_cls_d20 = 5
        const val ic_cls_dnd = 6
        const val ic_cls_druid = 7
        const val ic_cls_fighter = 8
        const val ic_cls_monk = 9
        const val ic_cls_paladin = 10
        const val ic_cls_ranger = 11
        const val ic_cls_rogue = 12
        const val ic_cls_sorcerer = 13
        const val ic_cls_warlock = 14
        const val ic_cls_wizard = 15
        fun id(name: String) = names.indexOf(name) + 1
        fun name(id: Int) = names[id - 1]
    }
}
