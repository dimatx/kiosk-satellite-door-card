# Lock all

In **Locks** and **Doors and locks** modes, **Lock all** appears in the popup when a lock is eligible. On wide, multi-row cards it also appears on the card. Confirming sends `lock.lock` to each eligible unlocked lock.

## Excluded locks

- Locks whose contact reports open.
- Locks that are jammed, unknown, unavailable or transitional.
- Locks whose contact is missing, unknown or unavailable: closed isn't confirmed, so verify the door first.
- Every mapped lock, when doors share a sensor and the zone is open.

A successful Home Assistant service call doesn't prove a lock moved.

## Shared alarm-zone sensors

Select the sensor for each door. An open zone appears on each mapped row; it doesn't show which door is open.
