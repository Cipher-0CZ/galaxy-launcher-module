package com.galaxyos.launcher.domain

/**
 * Ranks apps for a typed query. Case-insensitive. Rank order:
 * exact label, label prefix, start of any word in the label, anywhere in the label.
 * Within a rank, the incoming (alphabetical) order is kept.
 * Not handled yet: accent folding (e.g. "e" matching "é").
 */
object AppSearch {
    private val wordSeparators = charArrayOf(' ', '-', '_', '.', '/')

    fun filter(apps: List<AppEntry>, query: String): List<AppEntry> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return apps
        return apps
            .mapNotNull { app -> rank(app.label.lowercase(), q)?.let { it to app } }
            .sortedBy { it.first }
            .map { it.second }
    }

    private fun rank(label: String, q: String): Int? = when {
        label == q -> 0
        label.startsWith(q) -> 1
        label.split(*wordSeparators).any { it.startsWith(q) } -> 2
        label.contains(q) -> 3
        else -> null
    }
}
