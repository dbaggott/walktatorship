I found no real problems. The change does what issue #3 asked for, and I saw nothing that would lose data, let anyone in or break existing behaviour. The unit and screen tests pass when run through `mise` with `./gradlew test --offline`. I didn't try it on a phone or emulator.

- **Counting:** the soonest-expiring minutes are used first, each walk expires on its own clock, and you can't use more than you have. Changing the 2 or the 48 leaves existing walks as they were.
- **Keeping data:** the ledger is written to private storage on the phone before each action returns. A test recreates the screen and finds everything still there, though nothing tests an actual phone restart.
- **Separation:** the counting rules have no Android code in them and have their own tests, as requested.

{"problems": []}