# Door card for Kiosk Satellite

A template-only dashboard card for **Kiosk Satellite 2026.12.10 or newer**. Pair door contacts with locks, see which doors need attention, and lock eligible doors from the card's own popup. No Java code, plugin commands, or manually added popup is required.

> **Preview:** Rendering and popup behavior have been checked on a display. Confirmation was checked using a non-locking test action; actual lock commands have not been tested. Do not rely on this preview for security.

## Install and set up

[![Install in Kiosk Satellite](https://kiosksatellite.com/img/badges/plugin-add.svg)](https://kiosksatellite.com/redirect/plugin/?repository=dimatx/ks-door-card)

1. Install using the button above, or paste `https://github.com/dimatx/ks-door-card` into **Settings → Plugin Manager → Add plugin**. Enable **Door card** on each kiosk that will show it.
2. In the native dashboard editor, choose **Add card → Door**.
3. In the card settings, add up to **24 doors**. Give each a short name (for example, **Front**) and select its open/close sensor, lock, or both. Each card keeps its own door list with the dashboard.
4. Tap the card to open its **Doors** popup. It lists doors needing attention and scrolls when needed.

Rows without a sensor and lock are flagged as not configured. The card uses the kiosk's existing Home Assistant connection.

## What the card shows

| Door or entity state | Card |
| --- | --- |
| A contact reports `on` | **Open**: alert. |
| A lock reports `unlocked` or `jammed` | **Unlocked** or **Jammed**: alert. Jammed locks are treated as alerts, not unknown. |
| A contact or lock is missing, unknown, unavailable, or reports an unrecognized state | Warning. |
| A lock is `locking` or `unlocking` | Transitional; not shown as unknown. |
| Contacts report `off` and locks report `locked` | **All clear**. |
| No doors are configured | Prompts you to add doors; never shows all-clear. |

Alerts take priority in the card summary, which shows one issue and a count of the others. Open the popup to see every door needing attention, including unknown and unavailable readings.

## Lock all and safety

**Lock all** appears when at least one lock reports `unlocked` and its configured contact does not report open. Tapping it asks for confirmation before sending `lock.lock`. Jammed, unknown, unavailable, and transitional locks are not targeted.

An unlocked lock is excluded when its contact reports open. If a door has no contact configured, or the contact is unknown or unavailable, the card cannot confirm whether that door is open; verify its state before locking. Home Assistant reporting a successful service call does not prove a lock physically moved.

## Layout

The card fits its content by default, and its popup scrolls for long lists. Use the dashboard's **Size** settings to adjust the card's columns or choose a fixed height.

## Building

For a local developer ZIP, run `python tools/build.py <path-to-ks-door-card>` from a checkout of the [Kiosk Satellite plugin SDK](https://github.com/jxlarrea/kiosk-satellite-plugins).

Set `KS_PLUGIN_SDK` to that SDK checkout and run `python tests/test_package.py` from this repository to validate the manifest and built package.

## License

MIT. See [LICENSE](LICENSE).
