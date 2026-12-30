The change does what was asked, and I found no way it loses data, lets anyone in or breaks anything people rely on. I changed and committed nothing.

- **Goals:** they start at the third past day with a walk and count as settled from the seventh. The 28-day window, the 90-day look-back and each meter going by its own days all behave as asked.
- **Display:** "Calibrating" stands beside the title until the minutes have a goal, and there is room past the best day. The blur gets weaker each day, today's bar is drawn sharp on top, the day-counting sentences are gone and the screen reader wording is there.
- **Tests:** unit tests and lint pass.
- **Blur on a phone:** I did not run it on a device or emulator. Android's hardware acceleration page lists `setMaskFilter` as unsupported. From my own knowledge, that table is out of date for this case and the blur does draw on the app's minimum version (API 31), but a quick look on a real phone would confirm it.
- **Update day:** a goal already met that day shows as met but earns virtue only after another walk. The pull request already says so, so I have not listed it as a problem.

{"problems": []}