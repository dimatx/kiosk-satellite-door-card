# Door card for Kiosk Satellite

<p align="center">
  <img src="docs/door-readme-hero.png" width="800" alt="Door cards showing all doors closed, an unlocked garage, and an unknown patio contact.">
</p>

See your doors and locks at a glance on your **Kiosk Satellite** dashboard. Tap the card for details or lock eligible doors with confirmation.

**Requires Kiosk Satellite 2026.12.10 or newer.**

## Install

[![Install in Kiosk Satellite](https://kiosksatellite.com/img/badges/plugin-add.svg)](https://kiosksatellite.com/redirect/plugin/?repository=dimatx/kiosk-satellite-door-card)

Use the button above, or add `https://github.com/dimatx/kiosk-satellite-door-card` under **Settings → Plugin Manager → Add plugin**. Enable **Door card** on each kiosk that will show it.

The card uses your kiosk's Home Assistant connection for state and lock commands; it sends no data elsewhere.

## Set up your card

1. In the dashboard editor, choose **Add card → Door**.
2. Under **Show**, choose **Doors**, **Locks**, or **Doors and locks**. Add separate cards if you prefer to see doors and locks side by side.
3. Add up to **24 doors**. Give each a name and select its open/close sensor, lock, or both. Each card has its own list.
4. Choose whether all-clear and alert states color the entire card or only the icon. Full-card color is the default.

Set **Card title** to name a card for its contents, such as **Windows** or **Gates**. Leave it blank to use the selected mode's name. The popup header remains **Details**.

**Doors** shows contact sensors; **Locks** shows locks; **Doors and locks** shows both together. Rows with neither a sensor nor a lock are marked as not configured.

## At a glance

| State | Appearance |
| --- | --- |
| All monitored doors are closed and locks are locked | Green: **All closed**, **All locked**, or **All clear**. |
| A monitored door is open or a lock is unlocked or jammed | Red alert. |
| A reading is missing, unknown, unavailable, or unrecognized | Amber warning. |
| A lock is locking or unlocking | Transitional status, rather than all-clear. |

Alerts take priority over warnings. On Kiosk Satellite 2026.12.11 or newer, the summary shows as many issue names as fit, followed by a count such as **Garage, Patio +2**. On 2026.12.10, the full list is shown and may be truncated with an ellipsis. Compact cards continue to show an issue count. Tap the card to see the relevant doors, with alerts and warnings first, then tap a row for its Home Assistant details. In combined mode, the popup shows each door's configured contact and lock together.

If several doors share an alarm-zone sensor, select it for each door. An open zone appears on each mapped row; it does not identify which door is open.

## Lock all

In **Locks** and **Doors and locks** modes, **Lock all** appears in the popup when a lock is eligible. On wide, multi-row cards it also appears on the card. Confirming sends `lock.lock` to eligible unlocked locks.

Locks are excluded when their contact reports open; jammed, unknown, unavailable, and transitional locks are also excluded. A missing, unknown, or unavailable contact does not confirm a door is closed, so verify it before locking. When doors share a sensor, an open zone excludes every mapped lock. A successful Home Assistant service call does not prove a lock physically moved.

## Layout

The card fits its content by default. Use **Size** in the dashboard editor to adjust its width or height. At one column it shows an icon; at two it adds an issue count; at three it shows a compact status. Wider cards show the first affected door. The title is hidden on one-row cards and at one or two columns. The popup scrolls for long lists.

## Building and releasing

For a local developer ZIP, run `python tools/build.py <path-to-kiosk-satellite-door-card>` from a checkout of the [Kiosk Satellite plugin SDK](https://github.com/jxlarrea/kiosk-satellite-plugins).

Set `KS_PLUGIN_SDK` to that SDK checkout and run `python tests/test_package.py` from this repository to validate the manifest and built package.

Run `node --test tests/test_appearance.js` to check the summary's appearance and wording.

For repository installs, publish a stable release tagged `vX.Y.Z`. The **Release** workflow builds the tagged source and attaches the manifest, ZIP and SHA-256 checksum. Once it succeeds, run the SDK's [Community Plugins check](https://github.com/jxlarrea/kiosk-satellite-plugins#submit-your-plugin) before submitting to the directory.

For help or bug reports, use [GitHub Issues](https://github.com/dimatx/kiosk-satellite-door-card/issues).

## More Kiosk Satellite plugins

- [Navigation bar](https://github.com/dimatx/kiosk-satellite-navbar) — navigation for pages, menus and camera views.
- [Action bar](https://github.com/dimatx/kiosk-satellite-action-bar) — controls for lights, shades, locks and more.
- [Live notifications](https://github.com/dimatx/kiosk-satellite-live-notifications) — rotating entity updates on dashboards and screensavers.
- [Leak card](https://github.com/dimatx/ks-leak-card) — leak and battery status at a glance.

## License

MIT. See [LICENSE](LICENSE).
