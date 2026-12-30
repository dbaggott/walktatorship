The change does what was asked, and I found no way it could lose data, let someone in or break anything. It only changes the layout of the rank cards, adds tests and adds a changelog line. I made no commits.

- **Checks:** `assembleDebug`, `testDebugUnitTest`, `lintDebug` and the changelog check all pass. I didn't run the signed release build.
- **Layout:** I rendered the current and a locked card at 360 dp with temporary tests, which I removed afterwards. Across text sizes of 1×, 1.3× and 2× (not every card at every size), the ones I looked at showed nothing overlapping or cut off, including the Granted and Denied stamps.
- **Not tested:** this was all simulated, not on a real phone.

{"problems": []}