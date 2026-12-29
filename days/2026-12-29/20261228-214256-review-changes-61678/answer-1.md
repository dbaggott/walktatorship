The change does what was asked, and I found no way it loses data, lets somebody in who shouldn't be, or breaks something people rely on. I made no commits. The unit tests (`testDebugUnitTest`) pass, but I haven't tried it on a phone or emulator.

I checked these by reading the code:

- **Rations:** the calculation matches your table, and a pledge can't pay out twice. An ended pledge is settled before a new one replaces it.
- **Hourly limit:** hours are counted from when the pledge is made and unused minutes don't carry over. While the limit blocks apps, rations are refused, including on the blocked-app screen. App Exemptions can't be added during a pledge.
- **Existing sacrifices:** one already running when the app updates carries on as before.
- **Saved data:** the new pledge record is written and read back, and existing data loads unchanged.

{"problems": []}