I found no problems that need to go back: the change does what was asked, and I saw no risk of losing data, letting anyone in, or breaking what people rely on.

**What I ran**
- **Blocking check:** I ran the probe three times. It gave 0.0145–0.0154 ms for 10 walks and 2.02–2.15 ms for two years of walks, both within the chosen noise levels. The checkout was clean afterwards.
- **Download size:** the release APK built without a signing key and measured 25.72 MB.
- **Week-ago comparison:** on a made-up history, it picked the newest version that landed at least 7 days earlier, or the first one while none was that old.

I didn't run a full factory measurement or open the dashboard in a browser. I checked the pruning of old records and the other changed code by reading it.

**Changes beyond the literal request**
`speed-it-up` now decides differently whether a worse number is news. Without that, a number that stays worse for a week would wake it after every landing. The dashboard also shows four decimals for very small values, so the millisecond timings are readable. Both follow from what was asked.

**One small fix, committed as `67d34ed`**
A size difference of exactly 0.10 MB was often reported as worse or better because of floating-point rounding, for example 25.52 to 25.62. The request says differences within 0.1 MB count as none. The fix is one line in `.factory/core/records.py`.

{"problems": []}