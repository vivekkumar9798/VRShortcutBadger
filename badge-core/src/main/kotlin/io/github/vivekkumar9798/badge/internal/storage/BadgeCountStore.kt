package io.github.vivekkumar9798.badge.internal.storage

import android.content.Context

internal class BadgeCountStore(context: Context) {

    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    val count: Int
        get() = preferences.getInt(KEY_COUNT, 0).coerceAtLeast(0)

    fun update(transform: (Int) -> Int): Boolean = synchronized(LOCK) {
        val old = count
        val new = transform(old).coerceAtLeast(0)
        if (new == old) return false
        preferences.edit().putInt(KEY_COUNT, new).apply()
        true
    }

    private companion object {
        const val FILE_NAME = "io.github.vivekkumar9798.badge"
        const val KEY_COUNT = "count"
        val LOCK = Any()
    }
}
