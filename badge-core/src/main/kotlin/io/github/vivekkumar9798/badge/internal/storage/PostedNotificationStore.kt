package io.github.vivekkumar9798.badge.internal.storage

import android.content.Context
import io.github.vivekkumar9798.badge.internal.notification.NotificationKey

internal class PostedNotificationStore(context: Context) {

    private val preferences = context.getSharedPreferences(BadgeCountStore.FILE_NAME, Context.MODE_PRIVATE)

    var key: NotificationKey?
        get() = if (preferences.contains(KEY_ID)) {
            NotificationKey(preferences.getInt(KEY_ID, 0), preferences.getString(KEY_TAG, null))
        } else {
            null
        }
        set(value) {
            preferences.edit().apply {
                if (value == null) {
                    remove(KEY_ID)
                    remove(KEY_TAG)
                } else {
                    putInt(KEY_ID, value.id)
                    putString(KEY_TAG, value.tag)
                }
            }.apply()
        }

    private companion object {
        const val KEY_ID = "notification_id"
        const val KEY_TAG = "notification_tag"
    }
}
