package io.github.vivekkumar9798.badge.internal.storage

import android.content.Context

internal class BadgeCountStore(context: Context) {

    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    val total: Int
        get() = preferences.all.entries
            .filter { it.key == KEY_COUNT || it.key.startsWith(SOURCE_PREFIX) }
            .sumOf { ((it.value as? Int) ?: 0).coerceAtLeast(0).toLong() }
            .coerceAtMost(Int.MAX_VALUE.toLong())
            .toInt()

    fun count(source: String?): Int = preferences.getInt(keyOf(source), 0).coerceAtLeast(0)

    fun replaceAll(count: Int): Boolean = synchronized(LOCK) {
        val sources = preferences.all.keys.filter { it.startsWith(SOURCE_PREFIX) }
        val new = count.coerceAtLeast(0)
        if (sources.isEmpty() && new == count(null)) return false
        preferences.edit().apply {
            sources.forEach(::remove)
            putInt(KEY_COUNT, new)
        }.apply()
        true
    }

    fun update(source: String?, transform: (Int) -> Int): Boolean = synchronized(LOCK) {
        val old = count(source)
        val new = transform(old).coerceAtLeast(0)
        if (new == old) return false
        preferences.edit().apply {
            if (new == 0) remove(keyOf(source)) else putInt(keyOf(source), new)
        }.apply()
        true
    }

    private fun keyOf(source: String?): String = if (source == null) KEY_COUNT else SOURCE_PREFIX + source

    internal companion object {
        const val FILE_NAME = "io.github.vivekkumar9798.badge"
        private const val KEY_COUNT = "count"
        private const val SOURCE_PREFIX = "source:"
        private val LOCK = Any()
    }
}
