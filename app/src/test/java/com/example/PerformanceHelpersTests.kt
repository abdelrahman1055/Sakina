package com.example

import com.example.ui.components.SakinaPaging
import com.example.ui.components.nextPageCount
import com.example.util.ExpiringCache
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The two small helpers behind paging and the in-memory caches. */
class PerformanceHelpersTests {

    @Test
    fun paging_starts_at_twenty_and_grows_by_one_page() {
        assertEquals(20, SakinaPaging.pageSize)
        assertEquals(40, nextPageCount(20, 500))
        assertEquals(60, nextPageCount(40, 500))
    }

    @Test
    fun paging_stops_at_a_hundred_rows() {
        assertEquals(100, nextPageCount(80, 500))
        assertEquals(100, nextPageCount(100, 500))
    }

    @Test
    fun paging_never_goes_past_the_number_of_rows() {
        assertEquals(25, nextPageCount(20, 25))
        assertEquals(3, nextPageCount(0, 3))
    }

    @Test
    fun cache_computes_once_for_the_same_key() {
        var calls = 0
        val cache = ExpiringCache<String, Int>(ttlMillis = 1_000L, clock = { 0L })
        assertEquals(1, cache.getOrPut("a") { calls++; 1 })
        assertEquals(1, cache.getOrPut("a") { calls++; 2 })
        assertEquals(1, calls)
    }

    @Test
    fun cache_computes_again_when_the_data_changed() {
        var calls = 0
        val cache = ExpiringCache<String, Int>(ttlMillis = 1_000L, clock = { 0L })
        cache.getOrPut("data-v1") { calls++; 1 }
        assertEquals(2, cache.getOrPut("data-v2") { calls++; 2 })
        assertEquals(2, calls)
    }

    @Test
    fun cache_expires_after_its_time_limit() {
        var now = 0L
        var calls = 0
        val cache = ExpiringCache<String, Int>(ttlMillis = 1_000L, clock = { now })
        cache.getOrPut("a") { calls++; 1 }
        now = 900L
        assertEquals(1, cache.getOrPut("a") { calls++; 2 })
        assertEquals(1, calls)
        now = 2_100L
        assertEquals(3, cache.getOrPut("a") { calls++; 3 })
        assertEquals(2, calls)
    }

    @Test
    fun cache_keeps_at_most_the_configured_number_of_entries() {
        val cache = ExpiringCache<Int, Int>(ttlMillis = 10_000L, maxEntries = 2, clock = { 0L })
        cache.getOrPut(1) { 1 }
        cache.getOrPut(2) { 2 }
        cache.getOrPut(3) { 3 }
        assertEquals(2, cache.size())
        var recomputed = false
        cache.getOrPut(1) { recomputed = true; 1 }
        assertTrue(recomputed)
    }
}
