# Door card for Kiosk Satellite

<p align="center">
  <img src="docs/door-readme-hero.png" width="800" alt="Door cards showing all doors closed, an unlocked garage, and an unknown patio contact.">
</p>

A native dashboard card for **Kiosk Satellite 2026.12.10 or newer**. See open doors, unlocked locks, or both at a glance. Tap for details and lock eligible doors with confirmation. No Home Assistant group, template helper, or manually added popup is required.

> **Safety:** Confirmation was checked using a non-locking test action; actual lock commands have not been tested. Do not rely on this card for security.

## Install and set up

[![Install in Kiosk Satellite](https://kiosksatellite.com/img/badges/plugin-add.svg)](https://kiosksatellite.com/redirect/plugin/?repository=dimatx/ks-door-card)

1. Install using the button above, or paste `https://github.com/dimatx/ks-door-card` into **Settings → Plugin Manager → Add plugin**. Enable **Door card** on each kiosk that will show it.
2. In the native dashboard editor, choose **Add card → Door**.
3. Choose **Show**: **Doors**, **Locks**, or **Doors and locks** (the default, preserving the original combined card).
4. Choose how to show an all-clear state and an open, unlocked, or jammed alert: color the entire card (the defaults) or only the icon. These choices apply to all three modes. Missing and unknown readings remain amber.
5. In the card settings, add up to **24 doors**. Give each a short name (for example, **Front**) and select its open/close sensor, lock, or both. Each card keeps its own door list with the dashboard. Doors ignores lock-only rows; Locks ignores contact-only rows.
6. Tap the card to open its **Doors** popup. It lists relevant states and scrolls when needed.

Rows without a sensor and lock are flagged as not configured. The card reads states and sends confirmed lock actions through the kiosk's existing Home Assistant connection; it sends no data to another service.

## What the card shows

| Door or entity state | Card |
| --- | --- |
| A contact reports `on` | **Open**: alert in Doors and Doors and locks. |
| A lock reports `unlocked` | Alert in Locks and Doors and locks. |
| A lock reports `jammed` | Alert in Locks and Doors and locks. |
| A relevant contact or lock is missing, unknown, unavailable, or reports an unrecognized state | Warning. |
| A lock is `locking` or `unlocking` | Shown as transitional in Locks and Doors and locks, not as locked. |
| Relevant contacts report `off` and locks report `locked` | **All closed**, **All locked**, or **All clear**, with a green full-card or icon-only background as configured. |
| No doors are configured | Prompts you to add doors; never shows all-clear. |

Alerts take priority in the card summary, which shows one issue and a count of the others. Tap the card to see all relevant configured doors and locks: alerts and incomplete readings appear first, followed by transitional and healthy states. A door configured with both a contact and a lock appears once, with both states in the combined view. Tap a row to open its Home Assistant details.

An alert can use a red full-card or icon-only background as configured. If an alert and an incomplete reading occur together, the alert appearance takes priority.

The summary omits **open** and **unlocked** to save space. The popup shows the states; warnings, jammed locks and transitions remain explicit on the card.

If several doors share an alarm-zone sensor, select that sensor for each door. Its state will appear on each row and count as an alert for each mapped door. An open zone means at least one door is open; it does not identify which one.

## Lock all and safety

**Lock all** appears in the popup for Locks and Doors and locks when at least one lock reports `unlocked` and its configured contact does not report open. It also appears on the card when it is at least nine columns wide and more than one row tall. Tapping either button asks for confirmation before sending `lock.lock`. Jammed, unknown, unavailable, and transitional locks are not targeted.

An unlocked lock is excluded when its contact reports open. If a door has no contact configured, or the contact is unknown or unavailable, the card cannot confirm whether that door is open; verify its state before locking. Home Assistant reporting a successful service call does not prove a lock physically moved.

When doors share a zone sensor, an open zone excludes every mapped lock from **Lock all**. An unknown or unavailable zone does not confirm that its doors are closed.

## Layout

The card fits its content by default, and its popup scrolls for long lists. Use the dashboard's **Size** settings to adjust the card's columns or choose a fixed height. At one column it shows an icon; at two it adds an issue count; at three it shows a compact status instead of a door name. Wider cards show the first affected door. **Lock all** remains available in the popup at every size.

## Building and releasing

For a local developer ZIP, run `python tools/build.py <path-to-ks-door-card>` from a checkout of the [Kiosk Satellite plugin SDK](https://github.com/jxlarrea/kiosk-satellite-plugins).

Set `KS_PLUGIN_SDK` to that SDK checkout and run `python tests/test_package.py` from this repository to validate the manifest and built package.

Run `node --test tests/test_appearance.js` to check the summary's appearance and wording.

For repository installs, publish a stable release tagged `vX.Y.Z`. The **Release** workflow builds the tagged source and attaches the manifest, ZIP and SHA-256 checksum. Once it succeeds, run the SDK's [Community Plugins check](https://github.com/jxlarrea/kiosk-satellite-plugins#submit-your-plugin) before submitting to the directory.

For help or bug reports, use [GitHub Issues](https://github.com/dimatx/ks-door-card/issues).

## License

MIT. See [LICENSE](LICENSE).
