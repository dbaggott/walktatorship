The change does what was asked. I found one small problem, a gap the reviewer's repair left open. I found nothing that loses saved data or lets anyone in who shouldn't be.

**The repair (743142c):** it's correct for "Start" and "Move up". A walk begun in the same minute as either press now counts as after it. A side effect is that a challenge can be up to 59 seconds shorter, which doesn't matter. The repair didn't cover "Give up", where the same minute rounding still goes the wrong way (below).

**The merged change:**
- The level numbers, goals, challenges, coupons and starting gift match the request.
- Walks and minutes saved before the update are still read.
- The existing unit tests pass. I reproduced the "Give up" case with an extra test in a scratch copy, and changed nothing in the checkout.
- I didn't try it on a phone or compare the screens with your drawings.

One thing I noticed but couldn't confirm, so I haven't listed it: if a phone delivered steps more than 3 minutes after a challenge's time ended, the challenge could be marked failed before they were counted. Whether that happens depends on the phone's step sensor.

{"problems": [{"title": "A walk started right after Give up still gets the challenge's numbers", "what": "The app has challenges that, while going on, lower what a walked minute earns or how long minutes last. Walks are timed from the start of a whole minute. `giveUp` in app/src/main/kotlin/app/dnbg/walktatorship/counting/Levels.kt ends the challenge at the exact second of the press, so a walk that begins in that same minute is treated as starting before the press and keeps the challenge's numbers for its whole length. Commit 743142c fixed this rounding for Start and Move up but not for Give up. Reproduced in a unit test at level 8: give up at 10:00:10, then count a 60-minute walk starting in minute 10:00. After Half pay it earns 30 minutes instead of 60. After Use it today its minutes last 12 hours instead of 2 days. The likely fix is to round the give-up time down to the minute as `takeOn` and `moveUp` do, with a test.", "serious": false, "take_out": false}]}