# SELinux policy — placeholder

No custom sepolicy yet. Sleek Launcher runs as a normal/privileged app
and shouldn't need new domains for v1.

Add policy here only when a DayDreamOS system component genuinely needs
it (e.g. a future system-level edge-lighting service), and wire it in via
`BOARD_SEPOLICY_DIRS` in the device BoardConfig. Rules:

- SELinux stays **enforcing** (LineageOS charter requirement); never ship
  permissive to make denials go away.
- Write narrow rules from real `avc: denied` logs (`audit2allow` as a
  starting point, then tighten by hand).
- Document every rule: what component, why, what breaks without it.
