# Launcher support

The home app is looked up on every update, so a change of launcher is noticed.

| Launcher | Provider id | How the count is sent | Confirmed by the launcher |
|---|---|---|---|
| Samsung | `samsung` | Broadcast, or content provider | Content provider only |
| Huawei | `huawei` | Content provider | Yes |
| Honor | `honor` | Content provider | Yes |
| OPPO, realme, OnePlus | `oppo` | Content provider | Only for some apps, see below |
| vivo | `vivo` | Broadcast | No |
| Sony | `sony` | Content provider, or broadcast | Content provider only |
| ASUS | `asus` | Broadcast | No |
| HTC | `htc` | Two broadcasts | No |
| ZUK | `zuk` | Content provider | Yes |
| ZTE | `zte` | Content provider | Yes |
| Nova, with its notifier app installed | `nova` | Content provider | Yes |
| Apex | `apex` | Broadcast | No |
| ADW | `adw` | Broadcast | No |
| Yandex | `yandex` | Content provider | Yes |
| EverythingMe | `everythingme` | Content provider | Yes |
| KISS, LaunchTime, LG, and any launcher that declares a receiver for `android.intent.action.BADGE_COUNT_UPDATE` | `standard` | Broadcast | No |

A content provider that gives no answer is reported as `Sent`, not `Applied`. The `oppo` provider reports `NotificationOnly` instead, for the reason below.

## OPPO, realme and OnePlus

Tested on a realme RMX3943 with Android 16:

- A count sent directly was ignored without an error, and no badge appeared.
- The count on a notification appeared as a number on the icon, and went away with the notification.
- "App icon badges" was off for the newly installed app. Until the user turns it on in Settings, under the app's notifications, no badge appears. Android does not report this switch to apps, so `findBlocker` cannot detect it. `openSettings` opens the right page.
- A fallback notification showed the count as a number on the icon, and later updates changed it without another alert.

OPPO and OnePlus phones use the same service, but have not been tested.

## Notifications only

Pixel Launcher, AOSP Launcher3, Xiaomi, Samsung versions without a badge service, and Nova without its notifier app.

## How far this is tested

Unit tests check the exact message for every provider against a simulated launcher. The broadcast and content provider paths were also run between separate apps on an Android 16 emulator. The only manufacturer launcher tested on a real phone is realme's. A manufacturer can limit badges to approved apps. Check the phones that matter to you.
