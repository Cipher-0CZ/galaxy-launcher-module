package com.galaxyos.launcher.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PinningTest {

    @Test
    fun addAppendsInOrder() {
        assertEquals(listOf("a", "b"), Pinning.add(listOf("a"), "b"))
    }

    @Test
    fun addExistingKeyChangesNothing() {
        assertEquals(listOf("a", "b"), Pinning.add(listOf("a", "b"), "a"))
    }

    @Test
    fun addToFullListReturnsNull() {
        val full = (1..Pinning.MAX_PINNED).map { "k$it" }
        assertNull(Pinning.add(full, "new"))
    }

    @Test
    fun existingKeyStillAcceptedWhenFull() {
        val full = (1..Pinning.MAX_PINNED).map { "k$it" }
        assertEquals(full, Pinning.add(full, "k1"))
    }

    @Test
    fun removeDropsKey() {
        assertEquals(listOf("a", "c"), Pinning.remove(listOf("a", "b", "c"), "b"))
    }

    @Test
    fun encodeDecodeRoundTrip() {
        val keys = listOf("com.x/com.x.Main", "com.y/com.y.Home")
        assertEquals(keys, Pinning.decode(Pinning.encode(keys)))
    }

    @Test
    fun decodeHandlesNullAndEmpty() {
        assertEquals(emptyList<String>(), Pinning.decode(null))
        assertEquals(emptyList<String>(), Pinning.decode(""))
    }
}
