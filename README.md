<div align="center">

<img src="assets/icon.png" width="96" alt="Door card">

# Door card for Kiosk Satellite

### Know every door and lock without walking the house.

<p>
<a href="https://github.com/jxlarrea/kiosk-satellite"><img src="https://img.shields.io/badge/Kiosk%20Satellite-2026.12.10%2B-41BDF5.svg" alt="Kiosk Satellite 2026.12.10 or newer"></a>
<a href="https://github.com/dimatx/kiosk-satellite-door-card/releases/latest"><img src="https://img.shields.io/github/v/release/dimatx/kiosk-satellite-door-card?label=Release&color=e2702f" alt="The latest release"></a>
<a href="https://github.com/dimatx/kiosk-satellite-door-card/blob/main/LICENSE"><img src="https://img.shields.io/badge/License-MIT-green.svg" alt="MIT license"></a>
</p>

A [Kiosk Satellite](https://github.com/jxlarrea/kiosk-satellite) dashboard card that shows what is open, unlocked or unreadable, and lets you lock up from the same screen.

<p>
<a href="https://kiosksatellite.com/redirect/plugin/?repository=dimatx/kiosk-satellite-door-card"><img src="https://kiosksatellite.com/img/badges/plugin-add.svg" alt="Install in Kiosk Satellite"></a>
</p>

<p>
<a href="https://github.com/dimatx/kiosk-satellite-door-card#get-started">Get started</a> &middot;
<a href="https://github.com/dimatx/kiosk-satellite-door-card#what-it-shows">What it shows</a> &middot;
<a href="https://github.com/dimatx/kiosk-satellite-door-card#layout">Layout</a> &middot;
<a href="https://github.com/dimatx/kiosk-satellite-door-card/releases">Changelog</a> &middot;
<a href="https://github.com/dimatx/kiosk-satellite-door-card#contributing">Contributing</a>
</p>

<p>
<img src="docs/door-readme-hero.png" alt="Door cards showing closed, unlocked and unknown states" width="800">
</p>

</div>

## Features

- **Spot problems instantly.** Green means closed and locked; red means a door is open or a lock is unlocked or jammed.
- **Never trust a missing reading.** Unknown or unavailable sensors show amber, not green.
- **Lock up in one tap.** A confirmed **Lock all** covers every eligible lock ([details](docs/lock-all.md)).
- **Cover the whole house.** Track up to 24 doors, each with a sensor, a lock, or both.

Also built in:

- 🚪 **Three modes.** Show doors, locks, or both on one card.
- 🎨 **Your choice of color.** Green and red tint the whole card or only the icon.
- 🔎 **Tap for detail.** The popup lists affected doors, alerts first, and each row opens Home Assistant details.
- 📐 **Fits any size.** The card adapts from a single icon to a full status line.

<details>
<summary><b>Every feature in detail</b></summary>

- **Clear states.** All closed and locked reads green as **All closed**, **All locked** or **All clear**. An open door or an unlocked or jammed lock raises a red alert. A missing, unknown or unavailable reading shows an amber warning. A lock that is locking or unlocking shows a transitional status.
- **Alerts first.** Alerts outrank warnings. The summary lists as many issue names as fit, then a count such as **Garage, Patio +2** (2026.12.11+; 2026.12.10 shows the full list, ellipsized).
- **Tap for the affected doors.** The popup lists them with alerts first; tap a row for Home Assistant details. Rows with no sensor or lock show as not configured.
- **Lock all.** Appears in the popup, and on wide cards, when a lock is eligible. See [Lock all](docs/lock-all.md).
- **Up to 24 doors.** Each has a name plus an open/close sensor, a lock, or both.
- **Show mode.** Choose **Doors**, **Locks** or **Doors and locks**.
- **Color control.** Choose whether green and red states color the whole card or only the icon.
- **Titles.** **Card title** is optional; blank uses the mode name. The popup header is **Door**.
- **Responsive layout.** The card shows more as it gets wider; see [Layout](#layout).

</details>

## Get started

You need Kiosk Satellite **2026.12.10** or newer, and Home Assistant door sensors, locks, or both.

1. **Install it** with the badge above, or add `https://github.com/dimatx/kiosk-satellite-door-card` under **Settings → Plugin Manager → Add plugin**.
2. **Turn it on.** Enable **Door card** on each kiosk.
3. **Add the card.** In the dashboard editor, choose **Add card → Door**.
4. **Set what it shows.** Set **Show** to **Doors**, **Locks** or **Doors and locks**, then add up to 24 doors: a name plus an open/close sensor, a lock, or both.
5. **Pick the color.** Choose whether green and red states color the whole card or only the icon.

## What it shows

| State | Appearance |
| --- | --- |
| All closed and locked | Green: **All closed**, **All locked** or **All clear** |
| Door open, or lock unlocked or jammed | Red alert |
| Reading missing, unknown or unavailable | Amber warning |
| Lock locking or unlocking | Transitional status |

Alerts outrank warnings. Tap the card for the affected doors, alerts first; tap a row for Home Assistant details. **Lock all** appears in the popup, and on wide cards, when a lock is eligible. See [Lock all](docs/lock-all.md).

## Layout

| Card width | Shows |
| --- | --- |
| 1 column | Icon |
| 2 columns | Icon and issue count |
| 3 columns | Compact status |
| Wider | First affected door |

The title is hidden on one-row cards and at one or two columns. Use **Size** in the editor to adjust.

## Where data goes

The card uses your kiosk's Home Assistant connection for state and lock commands. It sends no data anywhere else.

## Contributing

- **Test:** set `KS_PLUGIN_SDK` to the [plugin SDK](https://github.com/jxlarrea/kiosk-satellite-plugins) checkout, then run `python tests/test_package.py` and `node --test tests/test_appearance.js`.
- **Build:** `python tools/build.py <path-to-this-repo>` from the SDK.
- **Release:** publish a `vX.Y.Z` release and the **Release** workflow attaches the assets. Never upload them by hand.
- **More:** see the [releases](https://github.com/dimatx/kiosk-satellite-door-card/releases) for the changelog, and open [Issues](https://github.com/dimatx/kiosk-satellite-door-card/issues) for bugs and ideas.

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
