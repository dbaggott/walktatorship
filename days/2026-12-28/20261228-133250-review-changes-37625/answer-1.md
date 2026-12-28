I found no real problems: the change does what was asked, and I saw nothing that would lose data, let anyone in, or break what people rely on.

**Checked by running:**
- **Download size probe:** it builds an unsigned release APK without the signing key and reported 25.72 MB in this checkout.
- **Blocking check probe:** it reported 0.0163 ms with 10 walks and 2.25 ms with two years of walks, in line with the figures given.
- **Week-ago comparison:** on sample data it uses the first measurement until one is at least 7 days older, then the newest one that old.
- **0.1 MB noise:** a difference of exactly 0.1 MB counts as none, and 0.11 MB counts as worse.

**Checked by reading:**
- **Old records:** pruning keeps every row from the current comparison point onward.
- **Factory settings:** only `measure-it` is turned on, and `speed-it-up` stays off.
- **Scope:** all changes are under `.factory`, and the small extras support the request (finer display of small timings and the rounding fix).

I didn't do a full factory run, so the probes haven't been tried inside its sandbox. I didn't open the dashboard either. I changed and committed nothing.

{"problems": []}