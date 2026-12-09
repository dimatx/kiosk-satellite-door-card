# Door card for Kiosk Satellite

A native dashboard card for Home Assistant door contacts and locks. It is template-only: no Java plugin code or commands are used.

Requires Kiosk Satellite **2026.12.10 or newer**.

## What it shows

Configure up to 24 named doors, each with a `binary_sensor`, a `lock`, or both. The card uses the kiosk's existing Home Assistant connection.

| State | Summary |
| --- | --- |
| Any door is open | Alert; open doors are listed. |
| Any lock is unlocked or jammed | Alert. |
| A contact or lock reading is unknown or unavailable | Warning. |
| Locking and unlocking are transitional states | Neither unknown nor an alert. |
| All configured readings are healthy | Green, **All clear**. |

Jammed locks are alerts. The popup lists each door needing attention and can scroll when its content is taller than the screen.

## Preview setup

Requires a configured Home Assistant connection and permission to install plugins.

1. Download the preview ZIP from [Releases](https://github.com/dimatx/ks-door-card/releases) and install it from ZIP in **Settings > Plugin Manager**. Enable **Door card**.
2. In the native dashboard editor, add a **Door** card.
3. Open the card settings and add each door's name, contact sensor, and lock. Each card keeps its own rows, synchronized with the dashboard.

Tapping the card opens its built-in Doors popup. No separate Popup card or `#doors` link is needed.

## Lock all and safety

**Lock all** asks for confirmation in the popup. It sends `lock.lock` to every lock currently reporting `unlocked`, including an unlocked lock whose door is open. Unknown, unavailable, jammed, and transitional locks are not targeted.

## License

MIT. See [LICENSE](LICENSE).
