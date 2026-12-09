# Door card for Kiosk Satellite

An experimental native dashboard card for Home Assistant door contacts and locks. It brings open doors and unlocked locks together in one two-row summary and a concise details popup.

> **Preview only:** The display and confirmation flow were tried on Kiosk Satellite 2026.12.8. Real lock commands have not been tested. Do not rely on this prototype for security or production lock control.

## What it shows

Configure up to 24 named doors, each with a `binary_sensor`, a `lock`, or both. The card uses the kiosk's existing Home Assistant connection.

| State | Summary |
| --- | --- |
| Any door is open or any lock is unlocked | Red; shows up to two issues and a count of the remainder. An open door is not also listed as unlocked. |
| No known open or unlocked door, but a reading is unknown or unavailable | Amber. |
| All configured readings are healthy | Green, **All clear**. |
| Configuration or Home Assistant monitoring is unavailable | Amber, with a reason. |

Red takes precedence over amber. The popup still shows unknown and unavailable readings alongside open and unlocked doors. It lists only doors needing attention, three at a time; Previous and Next appear when needed.

## Preview setup

Requires Kiosk Satellite **2026.12.8 or newer**, a configured Home Assistant connection, and permission to install plugins.

1. Download the preview ZIP from [Releases](https://github.com/dimatx/ks-door-card/releases) and install it from ZIP in **Settings > Plugin Manager**. Enable **Door card**.
2. In the plugin settings, add each door's name and its contact, lock, or both. Do not select an entity more than once.
3. In the native dashboard editor, add a **Door** card. Its default size is 12 columns by 2 rows.
4. Add a native **Popup** with the link `#doors`. Inside it, add one **Door details** card, normally 12 columns by 6 rows. Tapping the Door card opens that popup.

The door list belongs to the plugin, not to an individual dashboard card. Plugin settings are per kiosk; review fleet synchronization before using them on multiple displays.

## Lock all and safety

**Lock all** asks for a second confirmation in the popup. After confirmation the plugin rechecks each configured lock and sends `lock.lock` only to those reporting `unlocked`, including locks on open doors. Unknown, unavailable, and transitional locks are skipped. A service response is not proof that a lock moved; the display continues to follow Home Assistant.

Confirmation expires after 30 seconds. **Cancel** clears it; closing the popup alone leaves it pending until expiry. The plugin also exposes request, confirm, and cancel commands, and a confirm command only acts while a request is pending. Actions use the Home Assistant account configured in Kiosk Satellite.

The card cannot detect a sensor that silently stops reporting while still presenting an old state, or guarantee a lock's physical state. Whether an open door's bolt can extend depends on the lock.

## SDK feedback

This prototype currently needs plugin-wide paired settings, a manually added popup, and plugin commands for in-popup confirmation and pagination. Repeatable paired-entity settings on individual cards, plugin-owned native detail popups, and a native confirmation action would make setup and interaction simpler.

## Build and checks

Build with the [Kiosk Satellite plugin SDK](https://github.com/jxlarrea/kiosk-satellite-plugins), Python, a JDK, and the Android SDK:

```text
python <sdk-path>\tools\build.py <path-to-ks-door-card>
python <path-to-ks-door-card>\tests\run.py
```

The build produces a developer ZIP, manifest, and SHA-256 checksum under `dist/`. The tests use a fake host and never operate real locks. Release assets are previews, not a Community Plugins submission.

## License

MIT. See [LICENSE](LICENSE).
