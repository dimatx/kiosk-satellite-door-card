# Door card for Kiosk Satellite

<p align="center">
  <img src="docs/door-readme-hero.png" width="800" alt="Door cards showing closed, unlocked and unknown states">
</p>

**Know every door and lock without walking the house.**

One card tells you what is open, unlocked or unreadable, and lets you lock up from the same screen. Tap for the affected doors; no hunting through entity lists. **Requires Kiosk Satellite 2026.12.10 or newer.**

## Highlights

- **Spot problems instantly.** Green means closed and locked; red means a door is open or a lock is unlocked or jammed.
- **Never trust a missing reading.** Unknown or unavailable sensors show amber, not green.
- **Lock up in one tap.** Confirmed **Lock all** covers every eligible lock ([details](docs/lock-all.md)).
- **Cover the whole house.** Track up to 24 doors, each with a sensor, a lock, or both.

## Install

[![Install in Kiosk Satellite](https://kiosksatellite.com/img/badges/plugin-add.svg)](https://kiosksatellite.com/redirect/plugin/?repository=dimatx/kiosk-satellite-door-card)

Or add `https://github.com/dimatx/kiosk-satellite-door-card` under **Settings → Plugin Manager → Add plugin**. Enable **Door card** on each kiosk.

## Set up

1. In the dashboard editor, choose **Add card → Door**.
2. Set **Show** to **Doors**, **Locks** or **Doors and locks**.
3. Add up to 24 doors: a name plus an open/close sensor, a lock, or both.
4. Choose whether green and red states color the whole card or only the icon.

**Card title** is optional; blank uses the mode name. The popup header is **Door**.

## What it shows

| State | Appearance |
| --- | --- |
| All closed and locked | Green: **All closed**, **All locked** or **All clear** |
| Door open, or lock unlocked or jammed | Red alert |
| Reading missing, unknown or unavailable | Amber warning |
| Lock locking or unlocking | Transitional status |

Alerts outrank warnings. The summary lists as many issue names as fit, then a count such as **Garage, Patio +2** (2026.12.11+; 2026.12.10 shows the full list, ellipsized). Tap the card for the affected doors, alerts first; tap a row for Home Assistant details. Rows with no sensor or lock show as not configured.

**Lock all** appears in the popup, and on wide cards, when a lock is eligible. See [Lock all](docs/lock-all.md).

## Layout

| Card width | Shows |
| --- | --- |
| 1 column | Icon |
| 2 columns | Icon and issue count |
| 3 columns | Compact status |
| Wider | First affected door |

The title is hidden on one-row cards and at one or two columns. Use **Size** in the editor to adjust.

## Privacy

Private by design: the card uses your kiosk's Home Assistant connection for state and lock commands and sends no data elsewhere.

## Development

- **Test:** set `KS_PLUGIN_SDK` to the [plugin SDK](https://github.com/jxlarrea/kiosk-satellite-plugins) checkout, then run `python tests/test_package.py` and `node --test tests/test_appearance.js`.
- **Build:** `python tools/build.py <path-to-this-repo>` from the SDK.
- **Release:** publish a `vX.Y.Z` release and the **Release** workflow attaches the assets. Never upload them by hand.
- **More:** [Issues](https://github.com/dimatx/kiosk-satellite-door-card/issues).

## More Kiosk Satellite plugins

- [Navigation bar](https://github.com/dimatx/kiosk-satellite-navbar) — navigation for pages, menus and camera views
- [Action bar](https://github.com/dimatx/kiosk-satellite-action-bar) — controls for lights, shades, locks and more
- [Live notifications](https://github.com/dimatx/kiosk-satellite-live-notifications) — rotating entity updates on dashboards and screensavers
- [Uptime card](https://github.com/dimatx/kiosk-satellite-uptime-card) — monitor status at a glance
- [Leak card](https://github.com/dimatx/ks-leak-card) — leak and battery status at a glance
- [Vehicle card](https://github.com/dimatx/kiosk-satellite-vehicle-card) — battery, charging and controls for your car
- [Battery card](https://github.com/dimatx/kiosk-satellite-battery-card) — low and critical batteries at a glance
- [Days until card](https://github.com/dimatx/ks-days-until-card) — countdown to your next event

## License

MIT. See [LICENSE](LICENSE).
