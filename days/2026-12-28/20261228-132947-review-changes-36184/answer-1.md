The change does what was asked, and I found no way for it to lose data, let anyone in or break something people rely on.

- **Probes:** both run in this checkout. The download size came out at 25.72 MB with an unsigned APK. The blocking check took 0.0154 ms with 10 walks and 2.45 ms with two years of walks.
- **Week-ago comparison:** `baseline` picked the right row in a few sample date sequences. The records it needs are still kept when old days are removed.
- **One repair, committed (86b7731):** the day and week averages in `.factory/core/dashboard.py` were rounded to 2 decimals, which would have shown the 10-walk timing as 0.02 ms. They now keep 4 decimals. I only checked that the file still parses; I didn't draw the dashboard.

I didn't do a full factory run or repeat the timing probe to re-check its noise limits.

{"problems": []}