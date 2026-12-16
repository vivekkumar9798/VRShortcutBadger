package io.github.vivekkumar9798.badge.internal.launcher

import io.github.vivekkumar9798.badge.provider.BadgeProvider
import java.util.Locale

internal object LauncherCatalog {

    val providers: List<BadgeProvider> = listOf(
        SamsungBadgeProvider,
        HuaweiBadgeProvider,
        HonorBadgeProvider,
        OppoBadgeProvider,
        VivoBadgeProvider,
        SonyBadgeProvider,
        AsusBadgeProvider,
        HtcBadgeProvider,
        ZukBadgeProvider,
        NovaBadgeProvider,
        ApexBadgeProvider,
        AdwBadgeProvider,
        YandexBadgeProvider,
        EverythingMeBadgeProvider,
        StandardBadgeProvider,
    )

    private val providersByManufacturer: Map<String, BadgeProvider> = mapOf(
        "oppo" to OppoBadgeProvider,
        "realme" to OppoBadgeProvider,
        "oneplus" to OppoBadgeProvider,
        "vivo" to VivoBadgeProvider,
        "zte" to ZteBadgeProvider,
        "zuk" to ZukBadgeProvider,
    )

    private val notificationOnlyLaunchers = setOf(
        "com.google.android.apps.nexuslauncher",
        "com.android.launcher3",
        "com.miui.home",
        "com.mi.android.globallauncher",
        "com.sec.android.app.launcher",
        "com.teslacoilsw.launcher",
    )

    fun providerForManufacturer(manufacturer: String): BadgeProvider? =
        providersByManufacturer[manufacturer.lowercase(Locale.ROOT)]

    fun isNotificationOnly(launcherPackage: String): Boolean = launcherPackage in notificationOnlyLaunchers
}
