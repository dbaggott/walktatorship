# Compulsory rest after long app use, and a "Blocked" stamp on Home while there are minutes (#102)

I want health and reminder features beside the minutes. The first is a compulsory rest: friction when apps are used for too long at a stretch. As part of it, being blocked for any reason other than running out of minutes should look and work one way everywhere.

## Blocked while there are minutes

Today a whole-hour pledge shows 0 on Home, with a line saying that the minutes are kept. The language about keeping minutes is awkward, and it stops mattering once the minutes can be seen.

- When apps are blocked but there are minutes left, Home looks the same as always, with the real number of minutes, and a red "Blocked" rubber stamp over the faded minutes and timeline, with when apps open again. I chose the stamp (A) over a notice above the minutes (B) and a tape across them (C). The number has to stay readable under it, and the time must not run into the timeline's labels, as it does in the picture.
- Tapping it says the reason: a whole-hour pledge, a pledge's limit for this hour, or a rest. The line about a pledge on Home that said this goes while apps are blocked. If there are several reasons, it names each, and the time is when apps really open.
- All wording about minutes being kept goes, on every screen.
- No minutes can be lost while blocked this way, whatever the reason: none are used and none run out. A whole-hour pledge already does this. A pledge's hourly limit doesn't yet: minutes can run out while it blocks apps.
- With no minutes left, Home stays as it is now, without the stamp.

![Home now, and the three marks. A was chosen.](/Users/dan/git/walktatorship/.factory/local/runs/20261229-080015-build-feature-29658/pictures/d3026d13-e5ce-47f9-97e8-53bad45f34fc.png)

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

![The warning, the rest, the reason on Home, and the setting](/Users/dan/git/walktatorship/.factory/local/runs/20261229-080015-build-feature-29658/pictures/df5e3caf-67c1-4453-9692-fa50994df143.png)

The pictures are rough, with made-up data. Their words can be improved.