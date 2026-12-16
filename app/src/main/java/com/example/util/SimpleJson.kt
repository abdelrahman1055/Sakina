package com.example.util

/**
 * Lightweight, 100% pure-Kotlin JSON parser and serializer that runs identically on Android
 * devices and pure JVM unit tests without depending on Android SDK framework stubs.
 */
object SimpleJson {

    class JsonObj(private val map: Map<String, Any?>) {
        fun has(key: String): Boolean = map.containsKey(key) && map[key] != null
        fun optObj(key: String): JsonObj? = (map[key] as? Map<*, *>)?.let { JsonObj(castMap(it)) }
        fun obj(key: String): JsonObj = optObj(key) ?: error("Missing JSON object '$key'")
        fun optArr(key: String): JsonArr? = (map[key] as? List<*>)?.let { JsonArr(it) }
        fun arr(key: String): JsonArr = optArr(key) ?: error("Missing JSON array '$key'")
        fun optStr(key: String, default: String = ""): String =
            (map[key] as? String) ?: default
        fun str(key: String): String =
            (map[key] as? String) ?: error("Missing JSON string '$key'")
        fun optInt(key: String, default: Int = 0): Int =
            (map[key] as? Number)?.toInt() ?: default
        fun int(key: String): Int =
            (map[key] as? Number)?.toInt() ?: error("Missing JSON int '$key'")
        fun optBool(key: String, default: Boolean = false): Boolean =
            (map[key] as? Boolean) ?: default

        @Suppress("UNCHECKED_CAST")
        private fun castMap(raw: Map<*, *>): Map<String, Any?> = raw as Map<String, Any?>
    }

    class JsonArr(private val list: List<Any?>) {
        val length: Int get() = list.size

        @Suppress("UNCHECKED_CAST")
        fun obj(index: Int): JsonObj = JsonObj(list[index] as Map<String, Any?>)
        fun int(index: Int): Int = (list[index] as Number).toInt()
        fun optInt(index: Int, default: Int = 0): Int =
            (list.getOrNull(index) as? Number)?.toInt() ?: default
    }

    fun parseObject(json: String): JsonObj {
        val parser = Parser(json)
        parser.skipWhitespace()
        val value = parser.readObject()
        return JsonObj(value)
    }

    fun stringifyFlatObject(entries: List<Pair<String, Any?>>): String {
        val sb = StringBuilder()
        sb.append("{\n")
        entries.forEachIndexed { idx, (k, v) ->
            sb.append("  ").append(quote(k)).append(": ")
            when (v) {
                null -> sb.append("null")
                is Number, is Boolean -> sb.append(v.toString())
                else -> sb.append(quote(v.toString()))
            }
            if (idx < entries.lastIndex) sb.append(',')
            sb.append('\n')
        }
        sb.append('}')
        return sb.toString()
    }

    private fun quote(s: String): String {
        val out = StringBuilder(s.length + 2)
        out.append('"')
        for (c in s) {
            when (c) {
                '"' -> out.append("\\\"")
                '\\' -> out.append("\\\\")
                '\b' -> out.append("\\b")
                '\u000C' -> out.append("\\f")
                '\n' -> out.append("\\n")
                '\r' -> out.append("\\r")
                '\t' -> out.append("\\t")
                else -> {
                    if (c.code < 0x20) {
                        out.append("\\u").append(c.code.toString(16).padStart(4, '0'))
                    } else {
                        out.append(c)
                    }
                }
            }
        }
        out.append('"')
        return out.toString()
    }

    private class Parser(private val src: String) {
        private var pos = 0

        fun skipWhitespace() {
            while (pos < src.length && src[pos].isWhitespace()) pos++
        }

        private fun readValue(): Any? {
            skipWhitespace()
            if (pos >= src.length) error("Unexpected end of JSON")
            return when (val ch = src[pos]) {
                '{' -> readObject()
                '[' -> readArray()
                '"' -> readString()
                't' -> { expect("true"); true }
                'f' -> { expect("false"); false }
                'n' -> { expect("null"); null }
                '-', in '0'..'9' -> readNumber()
                else -> error("Unexpected char '$ch' at $pos")
            }
        }

        fun readObject(): Map<String, Any?> {
            skipWhitespace()
            require(pos < src.length && src[pos] == '{') { "Expected '{' at $pos" }
            pos++
            val map = LinkedHashMap<String, Any?>()
            skipWhitespace()
            if (pos < src.length && src[pos] == '}') {
                pos++
                return map
            }
            while (true) {
                skipWhitespace()
                val key = readString()
                skipWhitespace()
                require(pos < src.length && src[pos] == ':') { "Expected ':' at $pos" }
                pos++
                val value = readValue()
                map[key] = value
                skipWhitespace()
                if (pos >= src.length) error("Unterminated object")
                when (src[pos]) {
                    ',' -> pos++
                    '}' -> { pos++; return map }
                    else -> error("Expected ',' or '}' at $pos")
                }
            }
        }

        private fun readArray(): List<Any?> {
            pos++ // skip '['
            val list = ArrayList<Any?>()
            skipWhitespace()
            if (pos < src.length && src[pos] == ']') {
                pos++
                return list
            }
            while (true) {
                list.add(readValue())
                skipWhitespace()
                if (pos >= src.length) error("Unterminated array")
                when (src[pos]) {
                    ',' -> pos++
                    ']' -> { pos++; return list }
                    else -> error("Expected ',' or ']' at $pos")
                }
            }
        }

        private fun readString(): String {
            skipWhitespace()
            require(pos < src.length && src[pos] == '"') { "Expected '\"' at $pos" }
            pos++
            val sb = StringBuilder()
            while (pos < src.length) {
                val c = src[pos++]
                if (c == '"') return sb.toString()
                if (c == '\\') {
                    if (pos >= src.length) error("Unterminated escape")
                    when (val esc = src[pos++]) {
                        '"' -> sb.append('"')
                        '\\' -> sb.append('\\')
                        '/' -> sb.append('/')
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> {
                            val hex = src.substring(pos, pos + 4)
                            pos += 4
                            sb.append(hex.toInt(16).toChar())
                        }
                        else -> sb.append(esc)
                    }
                } else {
                    sb.append(c)
                }
            }
            error("Unterminated string")
        }

        private fun readNumber(): Number {
            val start = pos
            if (src[pos] == '-') pos++
            while (pos < src.length && src[pos].isDigit()) pos++
            var isFloat = false
            if (pos < src.length && src[pos] == '.') {
                isFloat = true
                pos++
                while (pos < src.length && src[pos].isDigit()) pos++
            }
            if (pos < src.length && (src[pos] == 'e' || src[pos] == 'E')) {
                isFloat = true
                pos++
                if (pos < src.length && (src[pos] == '+' || src[pos] == '-')) pos++
                while (pos < src.length && src[pos].isDigit()) pos++
            }
            val token = src.substring(start, pos)
            return if (isFloat) token.toDouble() else token.toLong()
        }

        private fun expect(literal: String) {
            if (!src.startsWith(literal, pos)) error("Expected '$literal' at $pos")
            pos += literal.length
        }
    }
}
