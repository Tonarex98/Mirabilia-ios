package it.vittorio.mirabilaspell

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Una spell concessa da una sottoclasse (o da una feature di classe) a un certo livello di classe. */
data class GrantedSpell(val id: String, val name: String, val level: Int, val variant: String?)

data class Subclass(
    val cls: String,
    val name: String,
    val grants: List<GrantedSpell>,
    val variantLabel: String,          // es. "Lunar phase" (vuoto se la sottoclasse non ha varianti)
    val variants: List<String>,        // es. Full Moon / New Moon / Crescent Moon
    val classExtra: List<String>,      // liste di classe aggiuntive mostrate nella scheda Class (es. Cleric)
    val classSpells: List<String>,     // singole spell aggiunte alla scheda Class (es. Wish)
    val classOnly: List<String>?,      // se presente, la scheda Class mostra SOLO queste spell
)

data class ClassGrants(val source: String, val grants: List<GrantedSpell>)

class SubclassData(context: Context) {
    val subclasses: List<Subclass>
    val classGrants: Map<String, List<ClassGrants>>

    init {
        var subs = emptyList<Subclass>()
        var cg = emptyMap<String, List<ClassGrants>>()
        try {
            val text = context.readRaw("subclasses")
            val root = JSONObject(text)
            subs = root.getJSONArray("subclasses").objects().map { o ->
                Subclass(
                    cls = o.getString("cls"),
                    name = o.getString("name"),
                    grants = grants(o.optJSONArray("grants")),
                    variantLabel = o.optString("variantLabel", ""),
                    variants = strings(o.optJSONArray("variants")),
                    classExtra = strings(o.optJSONArray("classExtra")),
                    classSpells = strings(o.optJSONArray("classSpells")),
                    classOnly = if (o.has("classOnly")) strings(o.optJSONArray("classOnly")) else null,
                )
            }
            val g = root.optJSONObject("classGrants")
            if (g != null) {
                cg = g.keys().asSequence().associateWith { k ->
                    g.getJSONArray(k).objects().map { o -> ClassGrants(o.getString("source"), grants(o.optJSONArray("grants"))) }
                }
            }
        } catch (e: Exception) {
        }
        subclasses = subs
        classGrants = cg
    }

    private fun JSONArray.objects(): List<JSONObject> = (0 until length()).map { getJSONObject(it) }
    private fun strings(a: JSONArray?): List<String> = if (a == null) emptyList() else (0 until a.length()).map { a.getString(it) }
    private fun grants(a: JSONArray?): List<GrantedSpell> = a?.objects()?.map {
        GrantedSpell(it.getString("id"), it.getString("name"), it.getInt("level"), it.optString("variant", "").ifBlank { null })
    } ?: emptyList()

    fun namesFor(cls: String): List<String> = subclasses.filter { it.cls == cls }.map { it.name }

    fun find(cls: String, name: String): Subclass? = subclasses.firstOrNull { it.cls == cls && it.name == name }

    fun of(c: GameChar): Subclass? = find(c.cls, c.subclass)

    /** Variante attiva (fase lunare, divinità...): quella scelta, altrimenti la prima. */
    fun variantOf(c: GameChar, sub: Subclass?): String? =
        if (sub == null || sub.variants.isEmpty()) null
        else if (c.variant in sub.variants) c.variant else sub.variants.first()

    /** Spell concesse dalle classi/sottoclassi del personaggio (anche multiclasse): id spell -> "Classe (Sottoclasse)". */
    fun granted(c: GameChar): Map<String, String> {
        val out = LinkedHashMap<String, String>()
        for (v in c.entries()) {
            val sub = of(v)
            if (sub != null) {
                val variant = variantOf(v, sub)
                sub.grants.filter { it.level <= v.level && it.id !in c.hidden && (it.variant == null || it.variant == variant) }
                    .forEach { out.putIfAbsent(it.id, "${v.cls} (${sub.name})") }
            }
            classGrants[v.cls]?.forEach { cg ->
                cg.grants.filter { it.level <= v.level && it.id !in c.hidden }
                    .forEach { out.putIfAbsent(it.id, "${v.cls} (${cg.source})") }
            }
        }
        // Spell a scelta di classe/sottoclasse
        c.activePicks().forEach { p ->
            c.picks[p.key].orEmpty().filter { it !in c.hidden }.forEach {
                val old = out[it]
                // la provenienza Spell-Storing Item va indicata anche se la spell è già concessa da altro
                if (old == null) out[it] = p.source else if (p.title == SPELL_STORING) out[it] = "$old, ${p.source}"
            }
        }
        c.feats.forEach { name ->
            featNamed(name)?.fixed?.map(::spellId)?.filter { it !in c.hidden }?.forEach { out.putIfAbsent(it, name) }
        }
        c.warlockGrants().filter { it.first !in c.hidden }.forEach { out.putIfAbsent(it.first, it.second) }
        // Razza: conta il livello totale del personaggio
        raceNamed(c.species)?.let { r ->
            val total = c.totalLevel()
            r.grants.filter { it.level <= total && it.id !in c.hidden }.forEach { out.putIfAbsent(it.id, r.name) }
            if (r.needsChoice && c.speciesSpell.isNotBlank() && c.speciesSpell !in c.hidden) out.putIfAbsent(c.speciesSpell, r.name)
        }
        return out
    }

    /** Spell mostrate nella scheda "Class": unione delle liste di tutte le classi del personaggio. */
    fun classTab(c: GameChar, all: List<Spell>): List<Spell> {
        val ids = LinkedHashSet<String>()
        for (v in c.entries()) {
            if (v.cls.isBlank()) continue
            val sub = of(v)
            val only = sub?.classOnly
            if (only != null) { ids.addAll(only); continue }
            val lists = setOf(spellListClass(v)) + (sub?.classExtra ?: emptyList())
            val extra = (sub?.classSpells ?: emptyList()).toSet()
            all.filter { s -> s.classes.any { it in lists } || s.id in extra }.forEach { ids.add(it.id) }
        }
        return all.filter { it.id in ids }
    }
}

/** Fighter/Rogue lanciano incantesimi solo come Eldritch Knight / Arcane Trickster (o senza sottoclasse scelta). */
fun castsAsThird(cls: String, sub: String): Boolean =
    isThirdCaster(cls) && (sub.isBlank() || sub == defaultSubclassFor(cls))

private fun <K, V> MutableMap<K, V>.putIfAbsent(key: K, value: V) {
    if (key !in this) this[key] = value
}
