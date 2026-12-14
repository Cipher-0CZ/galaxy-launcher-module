package com.galaxyos.launcher.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppSearchTest {

    private fun app(label: String) = AppEntry(
        key = "pkg/$label",
        label = label,
        packageName = "pkg",
        className = label,
    )

    private fun labels(apps: List<AppEntry>) = apps.map { it.label }

    // Input is alphabetical, as the data layer provides it.
    private val apps = listOf("Calendar", "Camera", "Clock", "Google Calendar", "Notes of Calm").map(::app)

    @Test
    fun blankQueryKeepsOrder() {
        assertEquals(labels(apps), labels(AppSearch.filter(apps, "   ")))
    }

    @Test
    fun prefixBeforeWordStart() {
        assertEquals(
            listOf("Calendar", "Camera", "Google Calendar", "Notes of Calm"),
            labels(AppSearch.filter(apps, "ca")),
        )
    }

    @Test
    fun midWordMatchIsLast() {
        assertEquals(
            listOf("Calendar", "Google Calendar"),
            labels(AppSearch.filter(apps, "lend")),
        )
    }

    @Test
    fun exactMatchBeatsPrefix() {
        val list = listOf("Clock Pro", "Clock").map(::app)
        assertEquals(listOf("Clock", "Clock Pro"), labels(AppSearch.filter(list, "clock")))
    }

    @Test
    fun caseInsensitive() {
        assertEquals(listOf("Camera"), labels(AppSearch.filter(apps, "CAM")))
    }

    @Test
    fun noMatchGivesEmptyList() {
        assertTrue(AppSearch.filter(apps, "zzz").isEmpty())
    }
}
