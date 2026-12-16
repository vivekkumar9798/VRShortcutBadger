package io.github.vivekkumar9798.badge.sample

import android.app.Application
import io.github.vivekkumar9798.badge.BadgeManager
import io.github.vivekkumar9798.badge.sample.notification.BadgeNotifier

class SampleApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        BadgeNotifier(this).createChannel()
        BadgeManager.refreshAsync(this)
    }
}
