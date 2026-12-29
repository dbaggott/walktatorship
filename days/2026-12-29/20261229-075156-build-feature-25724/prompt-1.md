Build what this asks for.
If `docs/style-guide/STYLE_RULES.md` exists, follow it on every UI change.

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

# Keep every walk for good, with its time zone, and each day's steps (#99)

I want every walk kept for good, so that reports on old walks stay as good as those on recent ones, and the app still opens quickly. How data is stored grew ad hoc. Today walks over six months old are added up by week, and those over 36 months by month, and the single walks are thrown away. That loses their day, time of day and length, so Attendance, Hours and Longest could never look further back than about six months.

Nothing has been lost yet: the first walks would be added up around 28 June 2027. This has to be in place before then.

## What it should do

**Every walk is kept**

- No walk is ever replaced by a total. Only deleting a walk takes it away.
- The recent walks, about the last 100 days, stay where they are saved now, in what the app reads when it opens. Home looks back 90 days at most, so opening the app, Home, blocking and the counting rules need nothing else.
- Older walks move to a database on the phone, with Android's built-in SQLite, so no new library. Only Reports reads it, without holding up the screen.
- A walk that can still change or still has minutes left doesn't move.
- If the app or phone stops halfway through a move, no walk is lost and none counts twice. The numbers that tell walks apart are never used again, also when there are no recent walks left. Today they start over then.

**Reports looks the same**

- The list still shows weeks for walks over six months old and months for those over 36, but these are now worked out from the single walks when shown.
- With all walks there, a week or month with a promotion in it is split correctly between the two ranks.
- A walk whose steps weren't kept no longer hides the steps of its whole week or month: the total is of those that were kept.

**A walk keeps the time zone it was walked in**

- Today, walks move to another hour or even another day when I travel. In Reports and in Home's meters, a walk should stay on the day and at the time it was where I walked it.
- Walks saved before this have no time zone, so they go by the phone's, as now.
- What counts toward a rank or a challenge stays as it is.

**Each day's steps are kept**

- Save the total steps of each calendar day, all of them and not only those on walks. Today they are forgotten after 24 hours and can't be got back.
- A day goes by the phone's time zone when the steps were taken. Today's total goes up as steps come in, and steps reported late go to their own day, without counting twice.
- A day the app has no steps for is unknown, not 0.
- Nothing shows them yet. This is so that a later report can.

## The rest

- Updating the app keeps all walks, minutes, ranks and rations.
- Everything stays on the phone, and out of backups and transfers to a new phone, as now.
- The README says how long things are kept, so it changes too.

## What was measured

On an emulator on a Mac, with a release-like build and made-up walks, 3 a day. A real phone is slower.

| | Size | Read | Save or add one walk |
| --- | --- | --- | --- |
| As now, 90 days | 85 KB | 2.7 ms | 3.3 ms |
| As now, 6 months | 173 KB | 3.4 ms | 3.4 ms |
| As now, 10 years not added up | 3.5 MB | 88 ms | 57 ms |
| SQLite, 10 years, every walk | 0.5 MB | 3 to 6 ms | 2.5 ms |

Opening the app took as long with 10 walks as with six months of them.

## Turned down

- **Adding up old walks, as now**, or by day instead: it loses detail for good, and saves too little to be worth it.
- **Keeping every walk where they are now**: all of it is read when the app opens, and written again for every minute of screen time used.
