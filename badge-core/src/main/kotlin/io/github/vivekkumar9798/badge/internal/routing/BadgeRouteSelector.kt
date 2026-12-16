package io.github.vivekkumar9798.badge.internal.routing

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Build
import io.github.vivekkumar9798.badge.internal.launcher.LauncherCatalog
import io.github.vivekkumar9798.badge.internal.launcher.StandardBadgeProvider
import io.github.vivekkumar9798.badge.model.UnsupportedReason
import io.github.vivekkumar9798.badge.provider.BadgeProvider

internal class BadgeRouteSelector(private val customProviders: List<BadgeProvider>) {

    fun select(context: Context): BadgeRoute {
        val home = findHomeApp(context)
        val launcher = home?.activityInfo?.packageName?.takeUnless { it == SYSTEM_CHOOSER_PACKAGE }
        val activity = context.packageManager.getLaunchIntentForPackage(context.packageName)?.component
            ?: return BadgeRoute.Unsupported(UnsupportedReason.NO_LAUNCHER_ACTIVITY, launcher)
        if (launcher == null) return BadgeRoute.Unsupported(UnsupportedReason.NO_DEFAULT_LAUNCHER, null)

        val provider = findByPackage(context, launcher)
            ?: findByManufacturer(context, launcher, home)
            ?: StandardBadgeProvider.takeIf { it.isUsable(context, launcher) }

        return when {
            provider != null -> BadgeRoute.Direct(provider, activity, launcher)
            LauncherCatalog.isNotificationOnly(launcher) -> BadgeRoute.NotificationOnly(launcher)
            else -> BadgeRoute.Unsupported(UnsupportedReason.LAUNCHER_NOT_SUPPORTED, launcher)
        }
    }

    private fun findHomeApp(context: Context): ResolveInfo? = context.packageManager.resolveActivity(
        Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
        PackageManager.MATCH_DEFAULT_ONLY,
    )

    private fun findByPackage(context: Context, launcher: String): BadgeProvider? =
        (customProviders + LauncherCatalog.providers).firstOrNull { it.handles(launcher) && it.isUsable(context, launcher) }

    private fun findByManufacturer(context: Context, launcher: String, home: ResolveInfo): BadgeProvider? =
        LauncherCatalog.providerForManufacturer(Build.MANUFACTURER)
            ?.takeIf { home.isSystemApp() && it.isUsable(context, launcher) }

    private fun BadgeProvider.handles(launcher: String): Boolean =
        runCatching { launcher in launcherPackages }.getOrDefault(false)

    private fun BadgeProvider.isUsable(context: Context, launcher: String): Boolean =
        runCatching { isAvailable(context, launcher) }.getOrDefault(false)

    private fun ResolveInfo.isSystemApp(): Boolean =
        activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM != 0

    private companion object {
        const val SYSTEM_CHOOSER_PACKAGE = "android"
    }
}
