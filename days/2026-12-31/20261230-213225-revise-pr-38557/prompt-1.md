Get this pull request ready: repair what it was sent back for, or do what the person asks. Keep what it is for.
If a person only says that it is fine as it is, or accepts everything that was found, change nothing and begin your answer with "Go on".
If `docs/style-guide/STYLE_RULES.md` exists, follow it on every UI change.

**Not ready yet**, says merge-pr: quick, app, ci-required failed on GitHub, and it doesn't merge this: gh: Required status check "ci-required" is failing. (HTTP 405)



quick, app, ci-required failed on GitHub, and it doesn't merge this: gh: Required status check "ci-required" is failing. (HTTP 405)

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

# Ranks: hold back a promotion until the balance has stayed up for 3 days, with a "Not yet" stamp (#174)

I don't want people advancing ranks if they are not ready. The requirements only measure walking, so someone can walk enough, use up every minute, and still be promoted to a rank where walking earns less. All seven promotions can also be had within days, while living off minutes earned at easier ranks.

**The new requirement**
- To be granted a rank, the balance must also have stayed at 15 minutes or more for all of the last 3 days (72 hours), and all of that time must be since the current rank was granted. For a Subject, that is since they started.
- It is the lowest point that counts, not an average. It doesn't matter whether minutes were used or ran out, and minutes from rations count like any others.
- So each rank is held for at least 3 days. Ranks already granted stay.

**It isn't advertised**
- The application on Home looks as it does now, with the same three requirements, and Apply can always be pressed.
- Nobody is told that there is such a requirement until it holds them back, and the numbers are never given: not in the app, the README or the changelog.

**When the walking is done but the balance isn't there**
- After the affidavit, the application is stamped "Not yet" in place of "Denied". Nothing flashes red, since everything on the form is met.
- Then a message comes, and stays until it is closed:

  > **Good progress. Not yet ready.**
  > Your walking is in order, but the Walktatorship does not think you are ready for a higher rank. Walk a little more, use the phone a little less, and apply again in a few days.

- On Ranks, that rank shows "Not yet" where it would show "Denied", until it is granted or a later application is denied.
- If the walking isn't done either, it is Denied as now, with no such message.

**After the update**
The app keeps no history of the balance yet, so it starts with the update. Everyone then waits up to 3 days for their next promotion, and gets the same message if they apply before.

**Turned down**
- A higher threshold, such as 60 minutes: easy for a Subject and nearly impossible for a Distinguished Strider, who earns 45 minutes from a 30 minute walk, which last 2 days.
- An average balance: the hours asleep hide a drop to zero each evening.
- 7 days instead of 3: one bad evening would cost a week.

## The factory said

If you apply with the walking done before your balance has held up long enough, the application is now stamped a gray "Not yet" with your message, and Ranks shows "Not yet" for that rank; everyone's waiting period starts with the update. I kept the same sound as "Denied", gave the message an "Understood" button, and worded the release note without revealing the rule: "the Walktatorship now takes a closer look before it grants a promotion." The pictures show the stamp, the message and the Ranks card.

It is built. It goes into `main` once it has passed the checks.



![message after the stamp](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-31/20261230-212209-build-feature-1509/shown-1.png)

![not yet on ranks](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-31/20261230-212209-build-feature-1509/shown-2.png)

![not yet stamp on application](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-31/20261230-212209-build-feature-1509/shown-3.png)

---

The pull request for it:

# Ranks: hold back a promotion until the balance has stayed up for 3 days, with a "Not yet" stamp (#176)

If you apply with the walking done before your balance has held up long enough, the application is now stamped a gray "Not yet" with your message, and Ranks shows "Not yet" for that rank; everyone's waiting period starts with the update. I kept the same sound as "Denied", gave the message an "Understood" button, and worded the release note without revealing the rule: "the Walktatorship now takes a closer look before it grants a promotion." The pictures show the stamp, the message and the Ranks card.

Closes #174.

![message after the stamp](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-31/20261230-212209-build-feature-1509/shown-1.png)

![not yet on ranks](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-31/20261230-212209-build-feature-1509/shown-2.png)

![not yet stamp on application](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-31/20261230-212209-build-feature-1509/shown-3.png)

## The factory said

**Not ready yet**, says merge-pr: quick, app, ci-required failed on GitHub, and it doesn't merge this: gh: Required status check "ci-required" is failing. (HTTP 405)
