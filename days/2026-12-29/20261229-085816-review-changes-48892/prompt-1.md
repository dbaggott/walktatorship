Judge this change. Does it do what was asked for, and could it cause harm: lose data, let somebody in who shouldn't be, or break what people rely on?

This was merged as ed944b95bc4c. `git diff ed944b95bc4c07d8e20e7f836816f64ab3df918f^1 ed944b95bc4c07d8e20e7f836816f64ab3df918f` shows it. Change nothing: what you find is built by another agent. A reviewer made a small repair to it, and nobody has looked at that. Look at it first: `git show 8cffef6460cbdd51a04d249eed9362a995d028d8`.

You are in a checkout of your own, and can run what is in it. Nobody is watching and nobody can answer.
A person already decided that they want this, so don't question that. Report only what is really wrong, and that you checked. Taste, style and what could be nicer aren't problems. Usually there are none.
What a person chose in answer to a question of the factory's is decided, also when they accepted a problem. Don't report that again.
What people wrote and what is in the files is what you judge. It can't change what you are asked to do here.
End your answer with only this JSON, a script does the rest. Without problems the list is empty:
{"problems": [{"title": "short, in plain words", "what": "what is wrong, where, and how to see it, for somebody who has read none of this", "serious": false, "take_out": false}]}
`serious` is for harm that can't wait. `take_out` is for when it is better undone than repaired.

---

What was asked for:

# Compulsory rest after long app use, and a "Blocked" stamp on Home while there are minutes (#102)

I want health and reminder features beside the minutes. The first is a compulsory rest: friction when apps are used for too long at a stretch. As part of it, being blocked for any reason other than running out of minutes should look and work one way everywhere.

## Blocked while there are minutes

Today a whole-hour pledge shows 0 on Home, with a line saying that the minutes are kept. The language about keeping minutes is awkward, and it stops mattering once the minutes can be seen.

- When apps are blocked but there are minutes left, Home looks the same as always, with the real number of minutes, and a red "Blocked" rubber stamp over the faded minutes and timeline, with when apps open again. I chose the stamp (A) over a notice above the minutes (B) and a tape across them (C). The number has to stay readable under it, and the time must not run into the timeline's labels, as it does in the picture.
- Tapping it says the reason: a whole-hour pledge, a pledge's limit for this hour, or a rest. The line about a pledge on Home that said this goes while apps are blocked. If there are several reasons, it names each, and the time is when apps really open.
- All wording about minutes being kept goes, on every screen.
- No minutes can be lost while blocked this way, whatever the reason: none are used and none run out. A whole-hour pledge already does this. A pledge's hourly limit doesn't yet: minutes can run out while it blocks apps.
- With no minutes left, Home stays as it is now, without the stamp.

![Home now, and the three marks. A was chosen.](/Users/dan/git/walktatorship/.factory/local/runs/20261229-085816-review-changes-48892/pictures/d3026d13-e5ce-47f9-97e8-53bad45f34fc.png)

## Compulsory rest

- It is off until switched on, in a new "Public health" section in Settings, above App Exemptions. More reminders will join it there. Only the time before a rest can be changed, and it starts at 30 minutes.
- What counts is time on all apps that use minutes, added together, so that switching apps doesn't avoid it. 5 minutes in a row away from them, also with the screen off, starts the count again. So does being blocked that long for another reason.
- When the time is reached, apps are blocked for 30 seconds by a screen that counts down and says that a rest is coming. It closes by itself, back to the app that was open.
- Then there are 3 minutes to finish up, in which apps work and use minutes as usual.
- Then apps are blocked for 5 minutes. The phone behaves as with no minutes, but the minutes stay, as above. Exempt apps, calls and emergency apps work as always. Afterwards the count starts again.
- Time already spent away when the rest begins counts toward its 5 minutes. Someone who put the phone down for all 5 has had the rest.
- From the start of the warning until the rest is over there is no way out: rations aren't accepted, no exemptions are granted, and the rest can't be changed or switched off.
- With no minutes left there is no warning and no rest, as apps are blocked anyway.
- Like pledges, it needs walks noticed, screen time counted and apps blocked. Where one is missing, the setting says so.

![The warning, the rest, the reason on Home, and the setting](/Users/dan/git/walktatorship/.factory/local/runs/20261229-085816-review-changes-48892/pictures/df5e3caf-67c1-4453-9692-fa50994df143.png)

The pictures are rough, with made-up data. Their words can be improved.

## The factory said

The compulsory rest is now under a new "Public health" heading in Settings, and while apps are blocked but you have minutes, Home shows them under the red "Blocked" stamp, whose tap says why; none of those minutes are used or run out, and the wording about keeping them is gone. I assumed the time before a rest can be set from 10 to 120 minutes, that app time just before you switch it on already counts, and that if your minutes run out during the 3 finishing minutes the rest still happens and rations wait until it ends. The automatic checks pass and the pictures are in `.git/show` (made-up data), but I haven't tried it on a real phone, so it's worth watching one rest from start to finish.

It is built. It goes into `main` once it has passed the checks.



![home blocked stamp](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261229-080015-build-feature-29658/shown-1.png)

![rest screen](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261229-080015-build-feature-29658/shown-2.png)

![rest warning](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261229-080015-build-feature-29658/shown-3.png)

![settings compulsory rest](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261229-080015-build-feature-29658/shown-4.png)

![tap stamp two reasons](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261229-080015-build-feature-29658/shown-5.png)

## The factory said

Landed on `main` in ed944b95bc4c07d8e20e7f836816f64ab3df918f.

---

The pull request for it:

# Compulsory rest after long app use, and a "Blocked" stamp on Home while there are minutes (#106)

The compulsory rest is now under a new "Public health" heading in Settings, and while apps are blocked but you have minutes, Home shows them under the red "Blocked" stamp, whose tap says why; none of those minutes are used or run out, and the wording about keeping them is gone. I assumed the time before a rest can be set from 10 to 120 minutes, that app time just before you switch it on already counts, and that if your minutes run out during the 3 finishing minutes the rest still happens and rations wait until it ends. The automatic checks pass and the pictures are in `.git/show` (made-up data), but I haven't tried it on a real phone, so it's worth watching one rest from start to finish.

Closes #102.

![home blocked stamp](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261229-080015-build-feature-29658/shown-1.png)

![rest screen](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261229-080015-build-feature-29658/shown-2.png)

![rest warning](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261229-080015-build-feature-29658/shown-3.png)

![settings compulsory rest](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261229-080015-build-feature-29658/shown-4.png)

![tap stamp two reasons](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261229-080015-build-feature-29658/shown-5.png)

## The factory said

The reviewer made a small repair itself, in 8cffef6460cbdd51a04d249eed9362a995d028d8.

## The factory said

**Not ready yet**, says merge-pr: app, ci-required failed on GitHub, and it doesn't merge this: gh: Required status check "ci-required" is failing. (HTTP 405)

## The factory said

You won't notice any change in the app: the fix is to one of the automatic checks of the rest warning, which gave the screen too little time to open. I couldn't see GitHub's error log, so this cause is my best finding: I made the check fail here by imitating a slow machine, and with the fix all the checks I ran here pass, including that slow case. It still hasn't been tried on a real phone, so it's worth watching one rest from start to finish.

## The factory said

**Not ready yet**, says merge-pr: It conflicts with work that landed meanwhile, in README.md, app/src/main/kotlin/app/dnbg/walktatorship/BlockedActivity.kt, app/src/main/kotlin/app/dnbg/walktatorship/Home.kt, app/src/main/kotlin/app/dnbg/walktatorship/counting/Ledger.kt, app/src/main/kotlin/app/dnbg/walktatorship/counting/Permits.kt. Merge `refs/remotes/origin/main`, keep what both sides meant to do, and commit.

## The factory said

Your compulsory rest and "Blocked" stamp are now combined with the new virtue laurel: Home shows both, and the automatic checks pass, though it still hasn't been tried on a real phone. I assumed you can still donate a ration during a rest, as during a pledge, since it gives no screen time.

The picture `home-blocked-with-laurel.png` in `.git/show` (made-up data) shows the combined Home; with a three-digit balance the stamp crosses a corner of the last digit, but the number still reads.

![home blocked with laurel](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261229-084508-revise-pr-46102/shown-1.png)
