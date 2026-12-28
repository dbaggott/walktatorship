Get this pull request ready: repair what it was sent back for, or do what the person asks. Keep what it is for.
If a person only says that it is fine as it is, or accepts everything that was found, change nothing and begin your answer with "Go on".
If `docs/style-guide/STYLE_RULES.md` exists, follow it on every UI change.

**Not ready yet**, says review-changes: The reviewer's own repair wasn't taken: it changes .factory/core/dashboard.py, which is part of what decides whether the work is good



The reviewer's own repair wasn't taken: it changes .factory/core/dashboard.py, which is part of what decides whether the work is good

This is what it wanted to change:

```diff
diff --git a/.factory/core/dashboard.py b/.factory/core/dashboard.py
index 998f7e3..1f110a5 100644
--- a/.factory/core/dashboard.py
+++ b/.factory/core/dashboard.py
@@ -71,7 +71,7 @@ def gather(github=True):
             graph(what)["month"].append({"at": r["landed"], "title": title, "value": round(value, 2)})
     for size in ("day", "week"):
         for date, row in records.averages(size):
-            graph(row)[size].append({"at": date, "title": f"{size.title()} of {date}: the average of {row['n']}", "value": round(row["sum"] / row["n"], 2)})
+            graph(row)[size].append({"at": date, "title": f"{size.title()} of {date}: the average of {row['n']}", "value": round(row["sum"] / row["n"], 4)})
     for new, old, verdict in records.compared():
         graph({**new, "of": "number", "agent": ""}).update(verdict=verdict, was=old["value"])
     worse = [g for g in graphs.values() if g.get("verdict") == "worse"]
```

You are in a checkout of your own. Nobody is watching and nobody can answer, so decide for yourself, and don't ask.
If `changelog.d/README.md` exists, follow it on every change to the product.
Commit your work. Don't push: a script checks it and lands it after you.
If you can't sensibly go on without something only a person can give, commit nothing and say what you need.
People would rather see something than read about it. When it is about what they see, make a picture if you can, and put it in `.git/show`: what changed, or what you need them to decide, such as the choices beside each other. Show only what matters, at normal size rather than double, and no two that show the same. Name each file after what it shows. Never commit it.
End with two or three plain sentences for a person who doesn't read code: what they will notice, and anything you assumed that they might want otherwise. Leave out how it was done.
When something needs a person, say in a sentence or two why, and end with this JSON. A script lays it out for them. Leave it out when nothing does:
{"decisions": [{"name": "two to five words", "problem": "what goes wrong for them, in one to three sentences", "options": [{"what": "what would be done", "pros": "one short phrase", "cons": "one short phrase"}]}]}
Each thing to decide is one entry. Give at most three options that really differ, and the one you recommend first. Give none when there is nothing to choose, only something for them to do.
Every option has a real downside, also the one you recommend. If you can't name one, there is nothing to decide, so don't ask about it.
They don't read code: write what they would notice, without the names of files and functions, unless it is a file they have to touch.
To accept a problem as it is can be an option, if you say what could happen.
They answer by number and letter. `1A, 2B` is the first option of the first decision and the second of the second, as the factory's last question numbered them. `all recommended` is A everywhere. What they leave out isn't decided: say so, and don't choose for them. If nothing they chose needs a change, make none and begin your answer with "Go on".

---

What was asked for:

# Factory: measure the app's download size and blocking check, and notice slow growth (#48)

This is about the factory, not the app.

I want the factory to measure the app each time something lands, so that we see when it gets bigger or slower. Two probes to start with, `measure-it` turned on, and a comparison that notices slow growth.

## Probe 1: download size

Build the release APK and give its size in MB. Lower is better, and a difference within 0.1 MB counts as none. It has to work without the signing key: an unsigned APK is fine.

The app was 25.37 MB in v0.1.0 and 25.69 MB in v1.3.0.

## Probe 2: the blocking check with a long history

With blocking on and the screen on, `BlockService` loads the whole ledger and works out the balance every second, on the main thread. Walks that aren't deleted are kept forever, so this gets slower the longer someone uses the app.

Time `LedgerStore.load()` and `balance()` together, on a made-up ledger. Give two numbers in milliseconds, lower is better:

- with 10 walks
- with two years of walks, at two a day

Take the median of many runs, after a warm-up. Run the probe several times on the factory's machine, and set the noise from how much the numbers differ. They come from a computer and not a phone, so they show whether it gets slower, not how long it takes on a phone. Say so in the names or the group.

A pull request that changes `.factory` can't change the app's files, so keep the timing code with the probe and have the probe put it in the checkout it measures.

## Turn on `measure-it`

Leave `speed-it-up` off for now. I'll turn it on once the numbers look steady.

## Compare with a week ago, not the last release

`compared()` in `.factory/core/records.py` compares the newest version with the last release. Here a release follows a change to the app within minutes, so whatever got worse soon becomes what the next version is compared with, and slow growth is never noticed.

Compare the newest measured version with the newest one that landed at least 7 days before it, on the same machine. Until there is one that old, compare with the first that was measured. Change the words on the dashboard and in `speed-it-up` that say "since the last release" to match.

Turned down: comparing with the best value ever, because something we wanted that made the app a bit bigger would then count as worse forever.

## Not now

Startup time, dropped frames, memory and battery. They need a phone or an emulator, and the factory's machine has neither.

## The factory said

Once this lands, the factory will measure the app each time something lands: download size (25.69 MB today, matching your figure) and the blocking check (about 0.016 ms with 10 walks and 2 ms with two years of walks, on this computer). The dashboard and the release advice now compare with a week earlier, so slow growth shows up; `.git/show/dashboard-numbers.png` shows how that looks, using a made-up history.

I assumed a timing change under 0.25 ms for two years of walks, or 0.003 ms for 10, is just chance, and I ran the two measurements directly rather than through a full factory run.

It is built. It goes into `main` once it has passed the checks.



![dashboard numbers](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261228-131148-build-feature-30012/shown-1.png)

---

The pull request for it:

# Factory: measure the app's download size and blocking check, and notice slow growth (#54)

Once this lands, the factory will measure the app each time something lands: download size (25.69 MB today, matching your figure) and the blocking check (about 0.016 ms with 10 walks and 2 ms with two years of walks, on this computer). The dashboard and the release advice now compare with a week earlier, so slow growth shows up; `.git/show/dashboard-numbers.png` shows how that looks, using a made-up history.

I assumed a timing change under 0.25 ms for two years of walks, or 0.003 ms for 10, is just chance, and I ran the two measurements directly rather than through a full factory run.

Closes #48.

![dashboard numbers](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261228-131148-build-feature-30012/shown-1.png)

## The factory said

**Not ready yet**, says review-changes: The reviewer's own repair wasn't taken: it changes .factory/core/records.py, which is part of what decides whether the work is good

## The factory said

The download size now counts a change of exactly 0.1 MB as no change, as you asked. Before, a rise from 25.69 to 25.79 MB could show as "worse" because of a tiny rounding error, while anything more than 0.1 MB still counts.

The app itself is unchanged. I checked the comparison with a few sample sizes, but didn't do a full factory run or run the download and speed measurements again.

## The factory said

**Not ready yet**, says review-changes: The reviewer's own repair wasn't taken: it changes .factory/core/dashboard.py, which is part of what decides whether the work is good
