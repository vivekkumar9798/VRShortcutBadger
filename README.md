<p align="center"><img src="docs/images/banner.svg" width="100%" alt="VRShortcutBadger: an app icon whose unread badge counts 1, 2, 3, 99+" /></p>

<p align="center">
  <a href="https://jitpack.io/#vivekkumar9798/VRShortcutBadger"><img src="https://jitpack.io/v/vivekkumar9798/VRShortcutBadger.svg" alt="Latest version on JitPack" /></a>
  <a href="https://github.com/vivekkumar9798/VRShortcutBadger/actions/workflows/ci.yml"><img src="https://github.com/vivekkumar9798/VRShortcutBadger/actions/workflows/ci.yml/badge.svg?branch=main" alt="CI status" /></a>
  <img src="https://img.shields.io/badge/Android-7%2B-0B5A60" alt="Android 7 and newer" />
  <img src="https://img.shields.io/badge/Kotlin-2.1%2B-0B5A60" alt="Kotlin 2.1 and newer" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-Apache%202.0-0B5A60" alt="Apache 2.0 license" /></a>
</p>

<p align="center">
  <a href="#quick-start">Quick start</a> |
  <a href="#which-launchers-work">Launchers</a> |
  <a href="#xml">XML</a> |
  <a href="#compose">Compose</a> |
  <a href="#badge-from-a-notification">Notifications</a> |
  <a href="#separate-counts">Separate counts</a> |
  <a href="#good-to-know">Good to know</a>
</p>

Save one unread count and show it everywhere: on the launcher icon, in XML layouts and in Jetpack Compose. When a phone cannot show the badge, the library tells you why.

## See it in action

| XML | Compose | Dark theme | On a realme phone |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/xml.gif" width="170" alt="Tapping plus three times in the XML sample, then sending a notification" /> | <img src="docs/screenshots/compose.gif" width="170" alt="Adding 100 in the Compose sample shows 99+, and Clear removes the badge" /> | <img src="docs/screenshots/dark.png" width="170" alt="Compose sample in the dark theme" /> | <img src="docs/screenshots/realme.png" width="130" alt="The sample app icon on a realme launcher with a badge showing 4" /> |
| Add to the count, then send a notification | Counts above 99 show as 99+ | The sample follows the system theme | The launcher's own badge, from a notification |

## Quick start

**1. Add JitPack** to `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

**2. Add the module you need** to `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.github.vivekkumar9798.VRShortcutBadger:badge-core:1.1.0")
    implementation("com.github.vivekkumar9798.VRShortcutBadger:badge-xml:1.1.0")
    implementation("com.github.vivekkumar9798.VRShortcutBadger:badge-compose:1.1.0")
}
```

**3. Set the count:**

```kotlin
BadgeManager.setCountAsync(context, 5)
```

### Pick a module

`badge-xml` and `badge-compose` already include `badge-core`.

| Module | Use it for | AAR size | Kotlin | compileSdk |
|---|---|---|---|---|
| `badge-core` | The launcher icon. Needs only the Kotlin standard library | 96 KB | 2.1+ | 34+ |
| `badge-xml` | `BadgeView` in your layouts | 10 KB | 2.1+ | 34+ |
| `badge-compose` | `CountBadge` and `rememberBadgeState()` | 18 KB | One that supports Compose BOM 2026.12.00 | 37.1+ |

## Which launchers work

Android has no public API for putting a number on an app icon, so each launcher decides.

| | Launchers |
|---|---|
| **Take a count directly** | Samsung, Huawei, Honor, vivo, Sony, ASUS, HTC, ZUK, ZTE, Nova (with its notifier app), Apex, ADW, Yandex, EverythingMe, KISS, LaunchTime, LG |
| **Need a notification** | Pixel, AOSP Launcher3, Xiaomi, realme. OPPO and OnePlus are expected to behave like realme |
| **Show nothing** | Launchers without a known badge service |

> [!IMPORTANT]
> realme is the only manufacturer launcher tested on a real phone so far. The others are checked against simulated launchers. See [docs/LAUNCHERS.md](docs/LAUNCHERS.md) for the details, and test the phones that matter to you.

This is what happens on every update:

```mermaid
flowchart LR
    A["setCountAsync(5)"] --> B[Save the count]
    B --> C[BadgeView and Compose update]
    B --> D{What does the home app support?}
    D -->|Direct count| E[Applied or Sent]
    D -->|Notifications only| F[NotificationOnly]
    D -->|Nothing known| G[Unsupported]
    F --> H{Fallback notification given?}
    H -->|Yes| I[Posted with the count]
    H -->|No| J[Your app decides]
```

## Launcher icon

```kotlin
BadgeManager.setCountAsync(context, 5)
BadgeManager.incrementAsync(context)
BadgeManager.decrementAsync(context, by = 2)
BadgeManager.clearAsync(context)

val count = BadgeManager.getCount(context)
```

Some launchers are slow to answer, so use the `Async` functions on the main thread. On a background thread, `setCount`, `increment`, `decrement`, `clear` and `refresh` return the result directly.

> [!TIP]
> Launchers can forget a count after a restart, an app update or a change of home app. Call `BadgeManager.refreshAsync(this)` in `Application.onCreate` to send it again.

<details>
<summary><b>Handle the result</b></summary>

<br>

```kotlin
BadgeManager.setCountAsync(context, 5) { result ->
    when (result) {
        is BadgeResult.Applied -> Unit
        is BadgeResult.Sent -> Unit
        is BadgeResult.NotificationOnly -> Log.i("Badge", "Needs a notification")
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

</details>

## Badge from a notification

Pixel, Xiaomi, realme and some other launchers show a badge only for a notification. Pass one, and the library posts it when the launcher does not take the count:

```kotlin
val notification = NotificationCompat.Builder(context, "messages")
    .setSmallIcon(R.drawable.ic_message)
    .setContentTitle("New message")
    .build()

BadgeManager.incrementAsync(
    context,
    fallbackNotification = BadgeNotification(id = 1, notification = notification),
)
```

- **Launcher takes the count:** the notification is not posted.
- **Launcher needs a notification:** it is posted with the count, and the result is `Sent("notification")`.
- **Later updates** change its number without another sound. At 0 it is removed. If the user dismissed it, it stays away until you pass a new one.
- **Something blocks it:** nothing is posted and you get the launcher's own result. Find the reason as shown below.

Android 13 and newer need this permission. Add it to your manifest and ask the user for it first:

```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

> [!NOTE]
> If your app shows the notification on every phone anyway, post it yourself and add the count with `BadgeManager.applyToNotification(context, notification)`. Launchers add up the numbers of all your notifications, so put the total on only one of them.

### Find out why there is no badge

```kotlin
when (BadgeManager.findBlocker(context, channelId = "messages")) {
    BadgeBlocker.PERMISSION_MISSING -> askForNotificationPermission()
    BadgeBlocker.NOTIFICATIONS_OFF,
    BadgeBlocker.CHANNEL_OFF,
    BadgeBlocker.CHANNEL_BADGE_OFF -> BadgeManager.openSettings(context)
    BadgeBlocker.CHANNEL_MISSING -> createChannel()
    null -> Unit
}
```

`findBlocker` covers what Android reports to apps. Some phones have one more switch that apps cannot read, such as "App icon badges" on realme. `openSettings` opens the page where the user can turn it on.

## Separate counts

Give each part of your app its own count. The icon shows the total:

```kotlin
BadgeManager.setCountAsync(context, 3, source = "chat")
BadgeManager.setCountAsync(context, 2, source = "orders")
BadgeManager.clearAsync(context, source = "chat")

val chat = BadgeManager.getCount(context, source = "chat")
val total = BadgeManager.getCount(context)
```

| Without a source | Effect |
|---|---|
| `setCount`, `clear` | Replace the whole badge, including all sources |
| `increment`, `decrement` | Change only the part that has no source |

Show one source in XML with `app:cbSavedCountSource="chat"`, and in Compose with `rememberBadgeState("chat")`.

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
        android:layout_margin="12dp"
        android:contentDescription="@string/notifications"
        android:src="@drawable/ic_bell"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <io.github.vivekkumar9798.badge.xml.BadgeView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:translationX="6dp"
        android:translationY="-6dp"
        app:cbFollowSavedCount="true"
        app:layout_constraintEnd_toEndOf="@id/bell"
        app:layout_constraintTop_toTopOf="@id/bell" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

| You want | Do this |
|---|---|
| The same count as the launcher icon | `app:cbFollowSavedCount="true"` |
| A count only for this view | `badgeView.count = 3` |
| To set the view and the launcher together | `badgeView.setCountAndUpdateLauncher(3)` |

<details>
<summary><b>All XML attributes</b></summary>

<br>

| Attribute | Default | Effect |
|---|---|---|
| `cbCount` | 0 | The count to show |
| `cbMaxCount` | 99 | Higher counts show as "99+" |
| `cbColor`, `cbTextColor` | red, white | Colours |
| `cbTextSize` | 11sp | Text size |
| `cbDotOnly` | false | A small dot without a number |
| `cbHideWhenZero` | true | Takes no space while the count is 0 |
| `cbFollowSavedCount` | false | Follows the saved count |
| `cbSavedCountSource` | none | Follows only this source instead of the total |

</details>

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

`rememberBadgeState()` follows the saved count wherever it changes. Its `setCount`, `increment`, `decrement` and `clear` functions also update the launcher. `CountBadge` works without it for counts that belong only to your app.

<details>
<summary><b>CountBadge parameters</b></summary>

<br>

| Parameter | Default | Effect |
|---|---|---|
| `maxCount` | 99 | Higher counts show as "99+" |
| `dotOnly` | false | A small dot without a number |
| `hideWhenZero` | true | Shows nothing while the count is 0 |
| `containerColor`, `contentColor` | red, white | Colours |
| `textStyle` | 11sp, bold | Text style |

</details>

## Good to know

- **Badge setting:** some phones, such as realme, turn off "App icon badges" for new apps. The user has to turn it on in the app's notification settings.
- **Backup:** Android can copy the saved count to a new phone. To prevent that, exclude the preferences file `io.github.vivekkumar9798.badge.xml` from backup, as the sample does.
- **Before the first unlock:** after a restart, the count cannot be read until the user unlocks the phone. Updates return `Failed` and `getCount` returns 0.
- **Several processes:** update the count from one process only.
- **Permissions:** `badge-core` adds launcher-specific permissions to your manifest. The user never sees a prompt for them. Remove any you do not want with `tools:node="remove"`.

<details>
<summary><b>Support another launcher</b></summary>

<br>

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

</details>

<details>
<summary><b>Build, test and publish</b></summary>

<br>

```bash
./gradlew build
./gradlew connectedDebugAndroidTest
./gradlew publishToMavenLocal
```

GitHub Actions runs the same checks on every pull request and on `main`: the build, unit tests and lint, then device tests on Android 7 and Android 16. It also opens the optimised release app, to catch crashes that a debug build does not show.

The `app` module is the sample shown above. See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for how the code is organised.

To publish a version:

1. Set `LIBRARY_VERSION` in `gradle.properties`.
2. Push the commit and a Git tag with the same version, for example `1.0.0`.
3. Open the project on [jitpack.io](https://jitpack.io/#vivekkumar9798/VRShortcutBadger) and request that version.

</details>

## Contributing

Tried it on a phone that is not listed as tested? [Open an issue](https://github.com/vivekkumar9798/VRShortcutBadger/issues) with the phone model, Android version, launcher and the `BadgeResult` you got. It helps everyone who uses that phone.

## License

Apache License 2.0. See [LICENSE](LICENSE).
