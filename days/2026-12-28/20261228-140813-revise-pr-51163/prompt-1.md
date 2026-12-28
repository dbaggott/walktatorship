Get this pull request ready: repair what it was sent back for, or do what the person asks. Keep what it is for.
If a person only says that it is fine as it is, or accepts everything that was found, change nothing and begin your answer with "Go on".
If `docs/style-guide/STYLE_RULES.md` exists, follow it on every UI change.

**Not ready yet**, says review-changes: The reviewer's own repair wasn't taken: It conflicts with work that landed meanwhile. Merge `refs/remotes/origin/main`, keep what both sides meant to do, and commit.



The reviewer's own repair wasn't taken: It conflicts with work that landed meanwhile. Merge `refs/remotes/origin/main`, keep what both sides meant to do, and commit.

This is what it wanted to change:

```diff
diff --git a/app/src/main/kotlin/app/dnbg/walktatorship/Walks.kt b/app/src/main/kotlin/app/dnbg/walktatorship/Walks.kt
index 00bd773..cc52dfa 100644
--- a/app/src/main/kotlin/app/dnbg/walktatorship/Walks.kt
+++ b/app/src/main/kotlin/app/dnbg/walktatorship/Walks.kt
@@ -46,7 +46,8 @@ fun Walks(ledger: Ledger, steps: Steps, now: Instant, delete: (Long) -> Unit) {
         .sortedWith(compareBy<Walk> { it.endedAt }.thenBy { it.id }).reversed()
     val (months, weeks) = ledger.summaries.partition { it.monthly }
     // The two parts of a week that is in two months are shown as one.
-    val summaries = weeks.groupBy { weekOf(it.from) }.map { (_, parts) -> parts.total() }
+    // It is named after its Monday, also when only its later part has walks.
+    val summaries = weeks.groupBy { weekOf(it.from) }.map { (monday, parts) -> parts.total().copy(from = monday) }
         .sortedByDescending { it.from } + months.sortedByDescending { it.from }
     val rows: List<Pair<Any, @Composable (Modifier) -> Unit>> = buildList {
         starting?.let { add("starting" to { modifier -> StartingRow(it, now, modifier) }) }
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

# record of Walks shows in progress (#63)

The record of Walks show most recent at the top, including an entry for in progress Walks. The in progress walk can disappear if the sustained movement threshold is not met.

For Walks over six months old, they should be combined into a calendar week summary. For Walks over 36 months old  they should aggregate into months. This is to prevent data bloat. Push back if the numbers don't seem correct.

## The factory said

In Walks, a walk now appears at the top as soon as you start moving, marked "Counts once it reaches 5 min", and disappears if you stop before that. Walks over six months old become one line per week, and over 36 months one line per month, showing the number of walks, minutes, steps and minutes earned. There's a picture in `.git/show/walks-record.png` with made-up walks.

Your numbers work, so I kept them, but the saving is small: at three walks a day, six months of single walks is only about 100 KB, and switching from weeks to months at 36 months saves just a few KB a year. You could drop the monthly step if you'd rather keep it simple.

I assumed weeks run Monday to Sunday, and that a week is combined only once all of it is over six months old. The single walks are then gone for good and can't be seen or deleted individually.

It is built. It goes into `main` once it has passed the checks.



![walks record](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261228-140128-build-feature-46351/shown-1.png)

---

The pull request for it:

# record of Walks shows in progress (#64)

In Walks, a walk now appears at the top as soon as you start moving, marked "Counts once it reaches 5 min", and disappears if you stop before that. Walks over six months old become one line per week, and over 36 months one line per month, showing the number of walks, minutes, steps and minutes earned. There's a picture in `.git/show/walks-record.png` with made-up walks.

Your numbers work, so I kept them, but the saving is small: at three walks a day, six months of single walks is only about 100 KB, and switching from weeks to months at 36 months saves just a few KB a year. You could drop the monthly step if you'd rather keep it simple.

I assumed weeks run Monday to Sunday, and that a week is combined only once all of it is over six months old. The single walks are then gone for good and can't be seen or deleted individually.

Closes #63.

![walks record](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261228-140128-build-feature-46351/shown-1.png)

## The factory said

**Not ready yet**, says review-changes: The reviewer's own repair wasn't taken: It conflicts with work that landed meanwhile. Merge `refs/remotes/origin/main`, keep what both sides meant to do, and commit.
