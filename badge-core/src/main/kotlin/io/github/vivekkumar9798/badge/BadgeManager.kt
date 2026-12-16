package io.github.vivekkumar9798.badge

import android.app.Notification
import android.content.Context
import android.os.Handler
import android.os.Looper
import io.github.vivekkumar9798.badge.internal.routing.BadgeRoute
import io.github.vivekkumar9798.badge.internal.routing.BadgeRouteSelector
import io.github.vivekkumar9798.badge.internal.storage.BadgeCountStore
import io.github.vivekkumar9798.badge.listener.BadgeCountListener
import io.github.vivekkumar9798.badge.listener.BadgeResultCallback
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

    public fun getCount(context: Context): Int = runCatching { BadgeCountStore(context).count }.getOrDefault(0)

    public fun setCount(context: Context, count: Int): BadgeResult = update(context) { count }

    public fun increment(context: Context, by: Int = 1): BadgeResult = update(context) { add(it, by) }

    public fun decrement(context: Context, by: Int = 1): BadgeResult = update(context) { subtract(it, by) }

    public fun clear(context: Context): BadgeResult = setCount(context, 0)

    public fun refresh(context: Context): BadgeResult = deliver(context)

    public fun refreshAsync(context: Context, callback: BadgeResultCallback? = null) {
        updateAsync(context, callback) { it }
    }

    public fun setCountAsync(context: Context, count: Int, callback: BadgeResultCallback? = null) {
        updateAsync(context, callback) { count }
    }

    public fun incrementAsync(context: Context, by: Int = 1, callback: BadgeResultCallback? = null) {
        updateAsync(context, callback) { add(it, by) }
    }

    public fun decrementAsync(context: Context, by: Int = 1, callback: BadgeResultCallback? = null) {
        updateAsync(context, callback) { subtract(it, by) }
    }

    public fun clearAsync(context: Context, callback: BadgeResultCallback? = null) {
        setCountAsync(context, 0, callback)
    }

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
    ): Notification {
        val safeCount = count.coerceAtLeast(0)
        notification.number = safeCount
        runCatching {
            val extra = Notification::class.java.getDeclaredField("extraNotification").get(notification)
            extra?.javaClass?.getDeclaredMethod("setMessageCount", Int::class.javaPrimitiveType)?.invoke(extra, safeCount)
        }
        return notification
    }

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

    private fun update(context: Context, transform: (Int) -> Int): BadgeResult =
        save(context, transform) ?: deliver(context)

    private fun updateAsync(context: Context, callback: BadgeResultCallback?, transform: (Int) -> Int) {
        val appContext = context.applicationContext ?: context
        val failure = save(appContext, transform)
        executor.execute {
            val result = failure ?: deliver(appContext)
            if (callback != null) mainHandler.post { callback.onBadgeResult(result) }
        }
    }

    private fun save(context: Context, transform: (Int) -> Int): BadgeResult.Failed? {
        val changed = runCatching { BadgeCountStore(context).update(transform) }
            .getOrElse { return BadgeResult.Failed(null, it) }
        if (!changed) return null
        onMainThread {
            val latest = getCount(context)
            listeners.forEach { it.onBadgeCountChanged(latest) }
        }
        return null
    }

    private fun deliver(context: Context): BadgeResult = synchronized(deliveryLock) {
        val count = runCatching { BadgeCountStore(context).count }.getOrElse { return BadgeResult.Failed(null, it) }
        val route = runCatching { routeSelector.select(context) }
            .getOrElse { return BadgeResult.Failed(null, it) }
        when (route) {
            is BadgeRoute.NotificationOnly -> BadgeResult.NotificationOnly(route.launcherPackage)
            is BadgeRoute.Unsupported -> BadgeResult.Unsupported(route.reason)
            is BadgeRoute.Direct -> runCatching {
                route.provider.apply(context, BadgeRequest(route.activity, count, route.launcherPackage))
            }.getOrElse { BadgeResult.Failed(route.provider.id, it) }
        }
    }

    private fun onMainThread(action: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) action() else mainHandler.post(action)
    }

    private fun add(count: Int, by: Int): Int = (count.toLong() + by).coerceIn(0, Int.MAX_VALUE.toLong()).toInt()

    private fun subtract(count: Int, by: Int): Int = (count.toLong() - by).coerceIn(0, Int.MAX_VALUE.toLong()).toInt()
}
