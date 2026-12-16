# Launcher support

The home app is looked up on every update, so a change of launcher is noticed.

| Launcher | Provider id | How the count is sent | Confirmed by the launcher |
|---|---|---|---|
| Samsung | `samsung` | Broadcast, or content provider | Content provider only |
| Huawei | `huawei` | Content provider | Yes |
| Honor | `honor` | Content provider | Yes |
| OPPO, realme, OnePlus | `oppo` | Content provider | Yes |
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

A content provider that gives no answer is reported as `Sent`, not `Applied`.

## Notifications only

Pixel Launcher, AOSP Launcher3, Xiaomi, Samsung versions without a badge service, and Nova without its notifier app.

## How far this is tested

Unit tests check the exact message for every provider against a simulated launcher. The broadcast and content provider paths were also run between separate apps on an Android 16 emulator. Manufacturer launchers themselves have not been tested on real devices, and a manufacturer can limit badges to approved apps. Check the phones that matter to you.
