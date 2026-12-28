I found no problems, and I made no changes or commits.

The change does what #31 asked:

- **Give up:** the give-up time is now rounded down to the whole minute, as Start and Move up already are. A walk starting in that minute gets the level's usual earnings and lifetime. A challenge that has already reached its end time still keeps that end time.
- **First start:** the same rounding now applies to the start of level 1, so a walk begun in that minute counts toward its goals. The starting minutes and coupon are unaffected.
- **Harm:** I found no path to lost data or changed access. Existing walks, minutes and saved level dates aren't rewritten.

I couldn't run the tests because this checkout has no Android SDK. I checked the two new tests against the code by reading them, and they should pass, but that isn't a test run.

{"problems": []}