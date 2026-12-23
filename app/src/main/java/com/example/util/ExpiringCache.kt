package com.example.util

/**
 * A small in-memory cache with a time limit.
 *
 * The caller builds the key from the data the value was computed from, so a change in that data
 * asks for a different key and a stale value is never served. The time limit is the second
 * guard: an entry nobody has asked for since [ttlMillis] is dropped, and the map keeps at most
 * [maxEntries] values so a long session cannot grow it without end.
 */
class ExpiringCache<K, V>(
    private val ttlMillis: Long,
    private val maxEntries: Int = 8,
    private val clock: () -> Long = { System.currentTimeMillis() }
) {
    private class Entry<V>(val value: V, val storedAt: Long)

    private val entries = LinkedHashMap<K, Entry<V>>()

    @Synchronized
    fun getOrPut(key: K, compute: () -> V): V {
        val now = clock()
        val existing = entries[key]
        if (existing != null && now - existing.storedAt <= ttlMillis) {
            return existing.value
        }
        entries.remove(key)
        val value = compute()
        entries[key] = Entry(value, now)
        trim(now)
        return value
    }

    @Synchronized
    fun clear() {
        entries.clear()
    }

    @Synchronized
    fun size(): Int = entries.size

    private fun trim(now: Long) {
        val iterator = entries.entries.iterator()
        while (iterator.hasNext()) {
            if (now - iterator.next().value.storedAt > ttlMillis) iterator.remove()
        }
        while (entries.size > maxEntries) {
            val oldest = entries.keys.firstOrNull() ?: break
            entries.remove(oldest)
        }
    }
}
