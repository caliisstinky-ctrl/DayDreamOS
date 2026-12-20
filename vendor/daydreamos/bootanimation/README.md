# Boot animation — placeholder

Drop `bootanimation.zip` here (dark background, pink DayDreamOS wordmark /
brain logo animation), then enable the `PRODUCT_COPY_FILES` line in
`../config/common.mk`.

Format reminders:

- Zip containing `desc.txt` + frame folders (`part0/`, `part1/`, ...)
- Frames are PNGs at device resolution (Pixel 6: 1080x2400); keep the zip
  small — store method, no compression, per Android convention
  (`zip -0 -r bootanimation.zip desc.txt part0 part1`)
- `desc.txt` first line: `1080 2400 30` (width height fps), then part
  lines like `p 1 0 part0` / `p 0 0 part1`
- Test by pushing to `/product/media/bootanimation.zip` on a rooted
  device before baking into a build
