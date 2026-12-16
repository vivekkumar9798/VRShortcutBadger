package io.github.vivekkumar9798.badge

import android.app.Notification
import android.content.Context
import android.os.Handler
import android.os.Looper
import io.github.vivekkumar9798.badge.internal.notification.BadgeBlockerFinder
import io.github.vivekkumar9798.badge.internal.notification.BadgeSettingsLauncher
import io.github.vivekkumar9798.badge.internal.notification.FallbackNotifier
import io.github.vivekkumar9798.badge.internal.notification.applyCount
import io.github.vivekkumar9798.badge.internal.routing.BadgeRoute
import io.github.vivekkumar9798.badge.internal.routing.BadgeRouteSelector
import io.github.vivekkumar9798.badge.internal.storage.BadgeCountStore
import io.github.vivekkumar9798.badge.listener.BadgeCountListener
import io.github.vivekkumar9798.badge.listener.BadgeResultCallback
import io.github.vivekkumar9798.badge.model.BadgeBlocker
import io.github.vivekkumar9798.badge.model.BadgeNotification
import io.github.vivekkumar9798.badge.model.BadgeResult
import io.github.vivekkumar9798.badge.model.BadgeSupport
import io.github.vivekkumar9798.badge.model.SupportLevel
import io.github.vivekkumar9798.badge.provider.BadgeProvider
import io.github.vivekkumar9798.badge.provider.BadgeRequest
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

public object BadgeManager {

    private val customProviders = CopyOnWriteArrayList<BadgeProvider>()
    private val routeSelector = BadgeRouteSelector(customProviders)
    private val listeners = CopyOnWriteArrayList<BadgeCountListener>()
    private val mainHandler by lazy { Handler(Looper.getMainLooper()) }
    private val deliveryLock = Any()
    private val executor: ExecutorService by lazy {
        Executors.newSingleThreadExecutor { task ->
            Thread(task, "BadgeManager").apply { isDaemon = true }
        }
    }

    public fun getCount(context: Context): Int = runCatching { BadgeCountStore(context).total }.getOrDefault(0)

    public fun getCount(context: Context, source: String): Int =
        runCatching { BadgeCountStore(context).count(source) }.getOrDefault(0)

    public fun setCount(context: Context, count: Int): BadgeResult = update(context) { it.replaceAll(count) }

    public fun setCount(context: Context, count: Int, source: String): BadgeResult =
        update(context) { store -> store.update(source) { count } }

    public fun setCount(
        context: Context,
        count: Int,
        fallbackNotification: BadgeNotification,
        source: String? = null,
    ): BadgeResult = update(context, fallbackNotification) { it.set(source, count) }

    public fun increment(context: Context, by: Int = 1): BadgeResult =
        update(context) { store -> store.update(null) { add(it, by) } }

    public fun increment(context: Context, by: Int = 1, source: String): BadgeResult =
        update(context) { store -> store.update(source) { add(it, by) } }

    public fun increment(
        context: Context,
        by: Int = 1,
        fallbackNotification: BadgeNotification,
        source: String? = null,
    ): BadgeResult = update(context, fallbackNotification) { store -> store.update(source) { add(it, by) } }

    public fun decrement(context: Context, by: Int = 1): BadgeResult =
        update(context) { store -> store.update(null) { subtract(it, by) } }

    public fun decrement(context: Context, by: Int = 1, source: String): BadgeResult =
        update(context) { store -> store.update(source) { subtract(it, by) } }

    public fun clear(context: Context): BadgeResult = setCount(context, 0)

    public fun clear(context: Context, source: String): BadgeResult = setCount(context, 0, source)

    public fun refresh(context: Context): BadgeResult = deliver(context, null)

    public fun refreshAsync(context: Context, callback: BadgeResultCallback? = null) {
        updateAsync(context, callback) { false }
    }

    public fun setCountAsync(context: Context, count: Int, callback: BadgeResultCallback? = null) {
        updateAsync(context, callback) { it.replaceAll(count) }
    }

    public fun setCountAsync(context: Context, count: Int, source: String, callback: BadgeResultCallback? = null) {
        updateAsync(context, callback) { store -> store.update(source) { count } }
    }

    public fun setCountAsync(
        context: Context,
        count: Int,
        fallbackNotification: BadgeNotification,
        source: String? = null,
        callback: BadgeResultCallback? = null,
    ) {
        updateAsync(context, callback, fallbackNotification) { it.set(source, count) }
    }

    public fun incrementAsync(context: Context, by: Int = 1, callback: BadgeResultCallback? = null) {
        updateAsync(context, callback) { store -> store.update(null) { add(it, by) } }
    }

    public fun incrementAsync(
        context: Context,
        by: Int = 1,
        source: String,
        callback: BadgeResultCallback? = null,
    ) {
        updateAsync(context, callback) { store -> store.update(source) { add(it, by) } }
    }

    public fun incrementAsync(
        context: Context,
        by: Int = 1,
        fallbackNotification: BadgeNotification,
        source: String? = null,
        callback: BadgeResultCallback? = null,
    ) {
        updateAsync(context, callback, fallbackNotification) { store -> store.update(source) { add(it, by) } }
    }

    public fun decrementAsync(context: Context, by: Int = 1, callback: BadgeResultCallback? = null) {
        updateAsync(context, callback) { store -> store.update(null) { subtract(it, by) } }
    }

    public fun decrementAsync(
        context: Context,
        by: Int = 1,
        source: String,
        callback: BadgeResultCallback? = null,
    ) {
        updateAsync(context, callback) { store -> store.update(source) { subtract(it, by) } }
    }

    public fun clearAsync(context: Context, callback: BadgeResultCallback? = null) {
        setCountAsync(context, 0, callback)
    }

    public fun clearAsync(context: Context, source: String, callback: BadgeResultCallback? = null) {
        setCountAsync(context, 0, source, callback)
    }

    public fun findBlocker(context: Context, channelId: String): BadgeBlocker? =
        runCatching { BadgeBlockerFinder(context).find(channelId) }.getOrNull()

    public fun openSettings(context: Context, channelId: String? = null): Boolean =
        BadgeSettingsLauncher(context).open(channelId)

    public fun checkSupport(context: Context): BadgeSupport {
        val route = runCatching { routeSelector.select(context) }.getOrNull()
        return BadgeSupport(
            level = when (route) {
                is BadgeRoute.Direct -> SupportLevel.DIRECT
                is BadgeRoute.NotificationOnly -> SupportLevel.NOTIFICATION_ONLY
                is BadgeRoute.Unsupported, null -> SupportLevel.UNSUPPORTED
            },
            launcherPackage = route?.launcherPackage,
            providerId = (route as? BadgeRoute.Direct)?.provider?.id,
        )
    }

    public fun applyToNotification(
        context: Context,
        notification: Notification,
        count: Int = getCount(context),
    ): Notification = notification.applyCount(count)

    public fun registerProvider(provider: BadgeProvider) {
        customProviders.addIfAbsent(provider)
    }

    public fun unregisterProvider(provider: BadgeProvider) {
        customProviders.remove(provider)
    }

    public fun addCountListener(listener: BadgeCountListener) {
        listeners.addIfAbsent(listener)
    }

    public fun removeCountListener(listener: BadgeCountListener) {
        listeners.remove(listener)
    }

    private fun update(
        context: Context,
        fallback: BadgeNotification? = null,
        change: (BadgeCountStore) -> Boolean,
    ): BadgeResult = save(context, change) ?: deliver(context, fallback)

    private fun updateAsync(
        context: Context,
        callback: BadgeResultCallback?,
        fallback: BadgeNotification? = null,
        change: (BadgeCountStore) -> Boolean,
    ) {
        val appContext = context.applicationContext ?: context
        val failure = save(appContext, change)
        executor.execute {
            val result = failure ?: deliver(appContext, fallback)
            if (callback != null) mainHandler.post { callback.onBadgeResult(result) }
        }
    }

    private fun save(context: Context, change: (BadgeCountStore) -> Boolean): BadgeResult.Failed? {
        val changed = runCatching { change(BadgeCountStore(context)) }
            .getOrElse { return BadgeResult.Failed(null, it) }
        if (!changed) return null
        onMainThread {
            val latest = getCount(context)
            listeners.forEach { it.onBadgeCountChanged(latest) }
        }
        return null
    }

    private fun deliver(context: Context, fallback: BadgeNotification?): BadgeResult = synchronized(deliveryLock) {
        val count = runCatching { BadgeCountStore(context).total }.getOrElse { return BadgeResult.Failed(null, it) }
        val result = sendToLauncher(context, count)
        runCatching { FallbackNotifier(context).complete(result, count, fallback) }.getOrDefault(result)
    }

    private fun sendToLauncher(context: Context, count: Int): BadgeResult {
        val route = runCatching { routeSelector.select(context) }
            .getOrElse { return BadgeResult.Failed(null, it) }
        return when (route) {
            is BadgeRoute.NotificationOnly -> BadgeResult.NotificationOnly(route.launcherPackage)
            is BadgeRoute.Unsupported -> BadgeResult.Unsupported(route.reason)
            is BadgeRoute.Direct -> runCatching {
                route.provider.apply(context, BadgeRequest(route.activity, count, route.launcherPackage))
            }.getOrElse { BadgeResult.Failed(route.provider.id, it) }
        }
    }

    private fun BadgeCountStore.set(source: String?, count: Int): Boolean =
        if (source == null) replaceAll(count) else update(source) { count }

    private fun onMainThread(action: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) action() else mainHandler.post(action)
    }

    private fun add(count: Int, by: Int): Int = (count.toLong() + by).coerceIn(0, Int.MAX_VALUE.toLong()).toInt()

    private fun subtract(count: Int, by: Int): Int = (count.toLong() - by).coerceIn(0, Int.MAX_VALUE.toLong()).toInt()
}
