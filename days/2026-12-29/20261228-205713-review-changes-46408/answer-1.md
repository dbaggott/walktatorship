The change does what was asked, and I found no way for it to lose data, let anyone in or break what people rely on.

I fixed and committed one small bug (`4a4cc3c`). In Ranks, tapping the first rank would have left out the first week's walks once they had been rolled into a weekly total, about six months later. That total is dated by its Monday, which can fall before the day the app was started.

After the fix, the debug build, unit tests and lint all passed. I didn't check the screens on a phone or compare the pictures.

{"problems": []}