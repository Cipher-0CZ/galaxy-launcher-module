package com.galaxyos.launcher.domain

/** Pure rules for the pinned list shown on Home. */
object Pinning {
    const val MAX_PINNED = 6

    /** Returns the new list, or null when [key] is new and the list is already full. */
    fun add(current: List<String>, key: String, max: Int = MAX_PINNED): List<String>? = when {
        key in current -> current
        current.size >= max -> null
        else -> current + key
    }

    fun remove(current: List<String>, key: String): List<String> = current - key

    // Component keys never contain a newline, so it is a safe separator.
    fun encode(keys: List<String>): String = keys.joinToString("\n")

    fun decode(raw: String?): List<String> =
        raw?.split('\n')?.filter { it.isNotBlank() } ?: emptyList()
}
