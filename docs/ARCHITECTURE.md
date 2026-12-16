# Architecture

## Goals

- One API that reports honestly what happened to a count.
- The same count in the launcher, XML and Compose.
- No exception from a launcher, storage or the system reaches the app.

Posting notifications is left to the app, because only the app knows their content.

## Modules

```
app            sample
badge-xml      -> badge-core
badge-compose  -> badge-core
badge-core     Kotlin standard library only
```

## badge-core

| Package | Contents |
|---|---|
| `badge` | `BadgeManager`, the entry point |
| `badge.model` | `BadgeResult`, `BadgeSupport`, `SupportLevel`, `UnsupportedReason` |
| `badge.listener` | `BadgeCountListener`, `BadgeResultCallback` |
| `badge.formatter` | `BadgeCountFormatter`, used by both badges |
| `badge.provider` | `BadgeProvider` and `BadgeRequest`, for adding launchers |
| `badge.internal.launcher` | One provider per launcher, and `LauncherCatalog` |
| `badge.internal.launcher.base` | Shared broadcast, provider call and provider insert logic |
| `badge.internal.messaging` | Broadcast and content provider helpers |
| `badge.internal.routing` | Chooses how to reach the current home app |
| `badge.internal.storage` | The saved count |

## An update

1. `BadgeCountStore` changes the saved count in one locked step.
2. Listeners are called on the main thread if the count changed.
3. `BadgeRouteSelector` finds the home app and picks a route: custom providers first, then built-in ones by package, then by manufacturer, then the standard broadcast.
4. The provider sends the saved count, read again at that moment. Overlapping updates therefore always end on the latest count.

A manufacturer's badge service is used only when the home app is a system app. Otherwise the count would go to a launcher the user does not see.

Broadcasts always name the launcher's package. This keeps the count private and gets past the Android 8 limit on implicit broadcasts. The `<queries>` in the manifest make launchers visible on Android 11 and newer.

## Compatibility

The project builds with the latest stable tools. The libraries are compiled at Kotlin language level 2.2 with the matching standard library, so apps on Kotlin 2.1 and newer can use them. `badge-core` and `badge-xml` use no AndroidX library, so they need only compileSdk 34.
