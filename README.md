# VRShortcutBadger

Unread counts for Android: on the launcher icon, in XML layouts and in Jetpack Compose. Written in Kotlin, for Android 7 (API 24) and newer.

| Module | What it gives you | Dependencies |
|---|---|---|
| `badge-core` | `BadgeManager`: saves the count and sends it to the launcher | Kotlin standard library only |
| `badge-xml` | `BadgeView`: a count badge for ConstraintLayout | `badge-core` |
| `badge-compose` | `CountBadge` and `rememberBadgeState()` | `badge-core`, Compose Foundation |

<p align="center"><img src="docs/screenshots/demo.gif" width="280" alt="Changing the count in the XML sample, sending a notification, then seeing the same count in the Compose sample" /></p>

| XML | Compose | Dark theme |
|:---:|:---:|:---:|
| <img src="docs/screenshots/xml.png" width="220" alt="XML sample with a count of 3 on the app icon" /> | <img src="docs/screenshots/compose.png" width="220" alt="Compose sample showing the same count" /> | <img src="docs/screenshots/dark.png" width="220" alt="Compose sample in the dark theme" /> |

## What launchers allow

Android has no public API for putting a number on an app icon. Each launcher decides.

- **Some launchers take a count directly.** This library supports the ones in [docs/LAUNCHERS.md](docs/LAUNCHERS.md).
- **Others, including Pixel, only show badges for notifications,** and often a dot instead of a number. For these, put the count on your notification as shown below.
- **The rest show nothing.**

Every update returns a result that says which of these happened.

## Install

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}

// app/build.gradle.kts
dependencies {
    implementation("com.github.vivekkumar9798.VRShortcutBadger:badge-core:1.0.0")
    implementation("com.github.vivekkumar9798.VRShortcutBadger:badge-xml:1.0.0")
    implementation("com.github.vivekkumar9798.VRShortcutBadger:badge-compose:1.0.0")
}
```

`badge-xml` and `badge-compose` already include `badge-core`, so add only what you use.

| Module | Kotlin | compileSdk |
|---|---|---|
| `badge-core`, `badge-xml` | 2.1 or newer | 34 or newer |
| `badge-compose` | a version that supports Compose BOM 2026.12.00 | 37.1 or newer, required by that Compose version |

## Launcher icon

```kotlin
BadgeManager.setCountAsync(context, 5)
BadgeManager.incrementAsync(context)
BadgeManager.decrementAsync(context, by = 2)
BadgeManager.clearAsync(context)

val count = BadgeManager.getCount(context)
```

Some launchers are slow to answer, so use the `Async` functions on the main thread. On a background thread you can use `setCount`, `increment`, `decrement`, `clear` and `refresh`, which return the result directly.

Launchers can forget a count after a restart, an app update or a change of home app. Send it again when your app starts:

```kotlin
class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        BadgeManager.refreshAsync(this)
    }
}
```

### Results

```kotlin
BadgeManager.setCountAsync(context, 5) { result ->
    when (result) {
        is BadgeResult.Applied -> Unit
        is BadgeResult.Sent -> Unit
        is BadgeResult.NotificationOnly -> postNotificationWithCount()
        is BadgeResult.Unsupported -> Log.i("Badge", "Not supported: ${result.reason}")
        is BadgeResult.Failed -> Log.w("Badge", "Failed", result.cause)
    }
}
```

| Result | Meaning |
|---|---|
| `Applied` | The launcher accepted the count |
| `Sent` | The count was sent, but this launcher does not confirm it |
| `NotificationOnly` | This launcher shows your badge only through a notification |
| `Unsupported` | No launcher icon, no default home app, or an unknown launcher |
| `Failed` | The launcher or the device returned an error, which is in `cause` |

`BadgeManager.checkSupport(context)` tells you what to expect without changing the badge. Some launchers ignore counts from apps they have not approved, which only shows in the result of an update.

### Count on a notification

```kotlin
val notification = NotificationCompat.Builder(context, channelId)
    .setSmallIcon(R.drawable.ic_message)
    .setContentTitle("New message")
    .build()

notificationManager.notify(1, BadgeManager.applyToNotification(context, notification))
```

The notification channel must allow badges (`setShowBadge(true)`), and Android 13 and newer need the `POST_NOTIFICATIONS` permission. Launchers add up the numbers of all your notifications, so put the total on only one of them.

## XML

```xml
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content">

    <ImageView
        android:id="@+id/bell"
        android:layout_width="32dp"
        android:layout_height="32dp"
        android:contentDescription="@string/notifications"
        android:src="@drawable/ic_bell"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <io.github.vivekkumar9798.badge.xml.BadgeView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        app:cbFollowSavedCount="true"
        app:layout_constraintBottom_toTopOf="@id/bell"
        app:layout_constraintEnd_toEndOf="@id/bell"
        app:layout_constraintStart_toEndOf="@id/bell"
        app:layout_constraintTop_toTopOf="@id/bell" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

With `cbFollowSavedCount`, the badge always shows the same count as the launcher icon. Without it, set the count yourself with `badgeView.count = 3`, or update both with `badgeView.setCountAndUpdateLauncher(3)`.

| Attribute | Default | Effect |
|---|---|---|
| `cbCount` | 0 | The count to show |
| `cbMaxCount` | 99 | Higher counts show as "99+" |
| `cbColor`, `cbTextColor` | red, white | Colours |
| `cbTextSize` | 11sp | Text size |
| `cbDotOnly` | false | A small dot without a number |
| `cbHideWhenZero` | true | Takes no space while the count is 0 |
| `cbFollowSavedCount` | false | Follows the saved count |

## Compose

```kotlin
@Composable
fun InboxIcon() {
    val badge = rememberBadgeState()

    BadgedBox(badge = { CountBadge(count = badge.count) }) {
        IconButton(onClick = { badge.clear() }) {
            Icon(painterResource(R.drawable.ic_inbox), contentDescription = "Inbox")
        }
    }
}
```

`rememberBadgeState()` follows the saved count wherever it changes, and its `setCount`, `increment`, `decrement` and `clear` functions also update the launcher. `CountBadge` works without it for counts that belong only to your app.

## Support another launcher

```kotlin
class MyLauncherBadgeProvider : BadgeProvider {
    override val id = "my-launcher"
    override val launcherPackages = setOf("com.example.launcher")

    override fun apply(context: Context, request: BadgeRequest): BadgeResult {
        context.sendBroadcast(
            Intent("com.example.launcher.SET_BADGE")
                .setPackage(request.launcherPackage)
                .putExtra("count", request.count),
        )
        return BadgeResult.Sent(id)
    }
}

BadgeManager.registerProvider(MyLauncherBadgeProvider())
```

Register it in `Application.onCreate`, before the first update. Your providers are tried before the built-in ones. If yours uses a content provider, add its authority to `<queries>` in your manifest.

## Good to know

- **Badge setting:** some phones, such as realme, turn off "App icon badges" for new apps. The user has to turn it on in the app's notification settings.
- **Backup:** Android can copy the saved count to a new phone. To prevent that, exclude the preferences file `io.github.vivekkumar9798.badge.xml` from backup, as the sample does.
- **Before the first unlock:** after a restart, the count cannot be read until the user unlocks the phone. Updates return `Failed` and `getCount` returns 0.
- **Several processes:** update the count from one process only.
- **Permissions:** `badge-core` adds launcher-specific permissions to your manifest. The user never sees a prompt for them. Remove any you do not want with `tools:node="remove"`.

## Build and test

```bash
./gradlew build
./gradlew connectedDebugAndroidTest
```

The `app` module is a sample with an XML screen and a Compose screen that share one count. See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for how the code is organised.

## Publish a version

1. Set `LIBRARY_VERSION` in `gradle.properties`.
2. Push the commit and a Git tag with the same version, for example `1.0.0`.
3. Open the project on [jitpack.io](https://jitpack.io) and request that version.

To try it locally first, run `./gradlew publishToMavenLocal`.

## License

Apache License 2.0. See [LICENSE](LICENSE).
