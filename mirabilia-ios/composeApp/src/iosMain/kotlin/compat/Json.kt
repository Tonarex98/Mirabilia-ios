package org.json

/** Sostituto minimo di org.json (incluso in Android, assente su iOS). */
class JSONException(message: String) : RuntimeException(message)

class JSONObject() {
    internal val map = LinkedHashMap<String, Any?>()

    constructor(text: String) : this() {
        val v = JsonParser(text).parse() as? JSONObject ?: throw JSONException("Not a JSON object")
        map.putAll(v.map)
    }

    constructor(source: Map<*, *>) : this() {
        source.forEach { (k, v) -> map[k.toString()] = wrap(v) }
    }

    fun put(key: String, value: Any?): JSONObject {
        if (value == null) map.remove(key) else map[key] = wrap(value)
        return this
    }

    fun has(key: String) = map.containsKey(key)
    fun keys(): Iterator<String> = map.keys.iterator()
    fun length() = map.size
    fun opt(key: String): Any? = map[key]
    fun optString(key: String, def: String = ""): String = map[key]?.toString() ?: def
    fun optInt(key: String, def: Int = 0): Int = toInt(map[key]) ?: def
    fun optBoolean(key: String, def: Boolean = false): Boolean = toBool(map[key]) ?: def
    fun optJSONArray(key: String): JSONArray? = map[key] as? JSONArray
    fun optJSONObject(key: String): JSONObject? = map[key] as? JSONObject
    private fun need(key: String): Any = map[key] ?: throw JSONException("No value for $key")
    fun getString(key: String): String = need(key).toString()
    fun getInt(key: String): Int = toInt(need(key)) ?: throw JSONException("$key is not a number")
    fun getJSONArray(key: String): JSONArray = need(key) as? JSONArray ?: throw JSONException("$key is not an array")
    fun getJSONObject(key: String): JSONObject = need(key) as? JSONObject ?: throw JSONException("$key is not an object")

    override fun toString(): String = StringBuilder().also { write(it, this, 0, 0) }.toString()
    fun toString(indent: Int): String = StringBuilder().also { write(it, this, indent, 0) }.toString()
}

class JSONArray() {
    internal val list = ArrayList<Any?>()

    constructor(text: String) : this() {
        val v = JsonParser(text).parse() as? JSONArray ?: throw JSONException("Not a JSON array")
        list.addAll(v.list)
    }

    constructor(source: Collection<*>) : this() {
        source.forEach { list.add(wrap(it)) }
    }

    fun put(value: Any?): JSONArray {
        list.add(wrap(value))
        return this
    }

    fun length() = list.size
    fun opt(i: Int): Any? = list.getOrNull(i)
    private fun need(i: Int): Any = list.getOrNull(i) ?: throw JSONException("No value at $i")
    fun getString(i: Int): String = need(i).toString()
    fun optString(i: Int, def: String = ""): String = opt(i)?.toString() ?: def
    fun optInt(i: Int, def: Int = 0): Int = toInt(opt(i)) ?: def
    fun getJSONObject(i: Int): JSONObject = need(i) as? JSONObject ?: throw JSONException("Item $i is not an object")
    fun getJSONArray(i: Int): JSONArray = need(i) as? JSONArray ?: throw JSONException("Item $i is not an array")

    override fun toString(): String = StringBuilder().also { write(it, this, 0, 0) }.toString()
    fun toString(indent: Int): String = StringBuilder().also { write(it, this, indent, 0) }.toString()
}

private fun wrap(v: Any?): Any? = when (v) {
    is Map<*, *> -> JSONObject(v)
    is Collection<*> -> JSONArray(v)
    else -> v
}

private fun toInt(v: Any?): Int? = when (v) {
    is Number -> v.toInt()
    is String -> v.toDoubleOrNull()?.toInt()
    else -> null
}

private fun toBool(v: Any?): Boolean? = when (v) {
    is Boolean -> v
    "true" -> true
    "false" -> false
    else -> null
}

private fun write(out: StringBuilder, v: Any?, indent: Int, depth: Int) {
    fun newline(d: Int) {
        if (indent > 0) {
            out.append('\n')
            repeat(indent * d) { out.append(' ') }
        }
    }
    when (v) {
        null -> out.append("null")
        is String -> quote(out, v)
        is JSONObject -> {
            out.append('{')
            var first = true
            for ((k, x) in v.map) {
                if (!first) out.append(',')
                first = false
                newline(depth + 1)
                quote(out, k)
                out.append(if (indent > 0) ": " else ":")
                write(out, x, indent, depth + 1)
            }
            if (!first) newline(depth)
            out.append('}')
        }
        is JSONArray -> {
            out.append('[')
            v.list.forEachIndexed { i, x ->
                if (i > 0) out.append(',')
                newline(depth + 1)
                write(out, x, indent, depth + 1)
            }
            if (v.list.isNotEmpty()) newline(depth)
            out.append(']')
        }
        else -> out.append(v.toString())
    }
}

private fun quote(out: StringBuilder, s: String) {
    out.append('"')
    for (c in s) when (c) {
        '"' -> out.append("\\\"")
        '\\' -> out.append("\\\\")
        '\n' -> out.append("\\n")
        '\r' -> out.append("\\r")
        '\t' -> out.append("\\t")
        else -> if (c < ' ') out.append("\\u").append(c.code.toString(16).padStart(4, '0')) else out.append(c)
    }
    out.append('"')
}

private class JsonParser(private val s: String) {
    private var i = 0

    fun parse(): Any? {
        if (s.startsWith('\uFEFF')) i = 1
        val v = value(0)
        skip()
        if (i < s.length) fail("Unexpected content")
        return v
    }

    private fun fail(m: String): Nothing = throw JSONException("$m at character $i")
    private fun skip() { while (i < s.length && s[i].isWhitespace()) i++ }

    private fun expect(c: Char) {
        skip()
        if (i >= s.length || s[i] != c) fail("Expected $c")
        i++
    }

    private fun closes(c: Char): Boolean {
        skip()
        if (i < s.length && s[i] == c) { i++; return true }
        return false
    }

    private fun value(depth: Int): Any? {
        if (depth > 200) fail("Too deeply nested")
        skip()
        if (i >= s.length) fail("Unexpected end")
        return when (s[i]) {
            '{' -> {
                i++
                val o = JSONObject()
                if (!closes('}')) {
                    do {
                        skip()
                        val k = string()
                        expect(':')
                        val v = value(depth + 1)
                        if (v != null) o.map[k] = v
                    } while (closes(','))
                    expect('}')
                }
                o
            }
            '[' -> {
                i++
                val a = JSONArray()
                if (!closes(']')) {
                    do { a.list.add(value(depth + 1)) } while (closes(','))
                    expect(']')
                }
                a
            }
            '"' -> string()
            else -> literal()
        }
    }

    private fun string(): String {
        if (i >= s.length || s[i] != '"') fail("Expected a string")
        i++
        val b = StringBuilder()
        while (i < s.length) {
            val c = s[i++]
            if (c == '"') return b.toString()
            if (c != '\\') { b.append(c); continue }
            if (i >= s.length) break
            when (val e = s[i++]) {
                'n' -> b.append('\n')
                'r' -> b.append('\r')
                't' -> b.append('\t')
                'b' -> b.append('\b')
                'f' -> b.append('\u000C')
                'u' -> {
                    if (i + 4 > s.length) fail("Bad escape")
                    b.append(s.substring(i, i + 4).toInt(16).toChar())
                    i += 4
                }
                else -> b.append(e)
            }
        }
        fail("Unterminated string")
    }

    private fun literal(): Any? {
        val start = i
        while (i < s.length && s[i] !in ",]}" && !s[i].isWhitespace()) i++
        val t = s.substring(start, i)
        return when (t) {
            "true" -> true
            "false" -> false
            "null" -> null
            else -> t.toIntOrNull() ?: t.toLongOrNull() ?: t.toDoubleOrNull() ?: fail("Bad value")
        }
    }
}
