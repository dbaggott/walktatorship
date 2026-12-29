I'm finishing up: I ran the tests and measured all eight rank names on the simulated 360 dp screen, then removed my temporary test.

The change does what was asked, and I found no harm in it. It only alters Home's layout spacing, so it touches no stored data or access rules.

- **Spacing:** the laurel's layout box now sits 10 dp from the edge of the box and 9 dp from the rank. The badge keeps its size.
- **One line:** all eight rank names fit on one line. "Distinguished Strider" and its arrow end at 324 dp, where the content limit is 326 dp.
- **Minutes:** four-digit minutes still sit beside their words.
- **Tests:** the unit tests pass. The test's change from 6 to 7 permits is a correct fix, because Distinguished Strider is the seventh rank.

I didn't check this on a real phone, and I didn't open the before-and-after picture.

{"problems": []}