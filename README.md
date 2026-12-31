# walktatorship

An Android app that makes you earn your screen time by going on walks.

Every minute of walking earns minutes of screen time, and they can be used for a limited time. Both numbers depend on your rank, which starts easy and gets harder with each new one. As a Subject, the first rank, a walk of 30 minutes earns 120 minutes, to use whenever you like in the next 5 days.

The app shows how many minutes are left, with no limit on how many can be collected, and a timeline with a bar for each walk, which slides left toward now until its minutes run out, and is then gone. What ran out isn't shown, so that nothing nudges anyone to use minutes up.

## Starting out

The first time the app is opened, an intro comes before anything else. It welcomes the new Subject, sends them outside for a walk, says [how it works](#rationed-apps), and has them tick the apps that they want to use less: social media, video, forums and streaming, and web browsers come first where they are on the phone, then all other apps. Nothing is ticked beforehand, and at least one has to be. It then asks for what the app needs, one at a time: noticing walks, usage access, and blocking. Each can be skipped, and the cards on Home still ask for what is missing. Before Android's settings open for usage access or for blocking, the app says what it will see, what it does with that and that it stays on the phone, and only agreeing opens them. Declining in the intro goes on as skipping does. An intro that is left halfway goes on where it was.

The app is made to look like official papers issued by the Walktatorship. It has five tabs: Home, with the rank and its lapel pin in a [laurel of virtue](#virtue), which open Ranks at that rank, the minutes remaining, the timeline, today's walking and the application for the next rank; Ranks, with the pins of the ranks passed in a row, where a tap on one gives its name and what is said of it, then the current rank with its virtue as a number, and the ranks to come; Rations, with the sheet of ration stamps and the challenges; Reports, with [charts of the walking](#reports) above each walk's times, steps and minutes earned and the date of each promotion, newest first; and Settings. It opens on the tab last looked at, and on Home when opened from one of its notifications. Times are written with AM and PM, or with 24 hours if the settings say so. The app is light or dark as the phone is, unless the settings say which: cream forms with green ink, or dark green ones with cream text and brass. Its sounds stay off when the phone is silenced or on vibrate, and nothing moves when the phone's animations are off.

Walks are noticed by the phone's step counter, also while the app is closed, and can't be added by hand. A minute with at least 50 steps is a walking minute. A walk counts from 5 of them, and then all of them count. Pauses of up to 2 minutes don't end it, but earn nothing. A walk that was wrongly noticed can be deleted.

A walk also shows in Reports while it is still shorter than 5 minutes, and is gone from there if it stops before then. In the list, walks over six months old are shown added up by calendar week, Monday to Sunday, and those over 36 months old by month: how many walks, minutes walked, steps and minutes earned.

[How long things are kept](#what-is-kept) doesn't depend on how they are shown.

## Rationed apps

Only the apps on the list of rationed apps use minutes and can be blocked. All others are free, also ones installed later, until they are added. The list is chosen in the intro and changed in the settings, under Rationed Apps. (Rations are something else: [stamps that give minutes](#rations-and-challenges).) An app can be added at any time, and taken off only with more than 60 minutes left, and not during a pledge or from a rest's warning until it is over. There is always at least one app on the list, and an app that is uninstalled stays on it. Walktatorship, phone calls, apps for emergencies, the home screen, the phone's settings, the parts of Android that install and uninstall apps, and app stores that came with the phone, such as the Play Store, are always free and can't be put on it.

Minutes go down by themselves while a rationed app is used, those that run out soonest first, but not on the lock screen or by what plays with the screen off. At zero nothing more is counted or owed, and the rationed apps are blocked until a walk earns more. A [pledge](#pledges) or a [compulsory rest](#compulsory-rest) can also block them while there are minutes, as [below](#blocked-while-there-are-minutes). Warnings come at 30, 15, 5 and 1 minutes left.

Blocking needs the app to be turned on as an accessibility service, and it only works while walks can be noticed, so that there is always a way to earn minutes. Apps for emergencies are never blocked. Nor are the phone's settings, app stores that came with it and what else installs and uninstalls apps, at no minutes or in a pledge or a rest, so that blocking can always be switched off. A video already in a floating window isn't blocked, and Android lets a person turn blocking off, in the settings or by removing the app.

To see which app is on the screen, the app needs Android's usage access. It reads what Android has noted, so use counts also while the app is closed. Everything stays on the phone. The counting rules are in `app/src/main/kotlin/app/dnbg/walktatorship/counting`, apart from the screen.

## Reports

A strip of small pictures, each a tiny version of its chart, switches between six reports. With fewer than 7 days with a walk on record, the pictures are made-up samples, and that of Ranks is until the first promotion. The charts only ever show what is real.

| Report | Shows | Line above the chart |
| --- | --- | --- |
| Minutes | minutes walked by day (last 14), week (last 12) or month (last 6), with the pin of each promotion over its bar | the average |
| Attendance | a calendar of the last 26 weeks, in five shades: 0, 1–14, 15–29, 30–44 and 45 or more minutes | how many days had a walk |
| Hours | a row for each weekday, with the walks of the last 4 weeks at their time of day, from 5 AM to 11 PM or further | the share of walks that started before noon |
| Steps | steps on walks, for the last 12 weeks | the best week |
| Longest | the longest walk of each of the last 12 weeks | the longest of them |
| Ranks | how many days each rank has been held | how many promotions |

The tab opens on the report last looked at. Tapping a bar, dot, square, weekday or rank narrows the list below to it, and tapping it again shows everything. With Ranks, the list has only the promotions.

Minutes are those walked, not earned. Weeks go from Monday to Sunday, a walk belongs to the day it started where it was walked, and deleted walks, rations and the starting minutes don't count. Minutes are shown by day while the first walk is less than 2 weeks old, and then by week, until another choice is made. The average leaves out the day, week or month that is going on, and any before the first walk. Walks whose steps weren't kept are left out of Steps, and those without a start time out of Hours. No report shows minutes used or run out.

To add a report, make a `Report` and put it in `REPORTS`.

## Today's walking

Home has three meters for the calendar day: minutes walked, steps on walks, and the longest walk. A walk belongs to the day it started where it was walked, and deleted ones don't count. Each meter has its own goal, from the days with a walk among the 28 before today: it starts at the middle one (the median) and ends where the best quarter begins (the 75th percentile), and is at least a tenth of its start wide. With fewer than 7 such days, the latest 7 of the last 90 count, and with fewer than 3 in those there is no goal yet. A goal from fewer than 7 days is still settling: it is drawn blurred, sharper with each day, and counts like any other. A day with a walk whose steps weren't kept is left out for the steps. Each meter goes by its own days. Until the minutes have a goal, "Calibrating" stands beside the title. The goals earn no minutes; a day with all three met earns [virtue](#virtue).

## Ranks

| Rank | A minute of walking earns | Minutes last | Walks | One walk of at least | Minutes in all |
| --- | --- | --- | --- | --- | --- |
| Subject | 4 | 5 days | | | |
| Resident | 3 | 5 days | 2 | 10 | 40 |
| Citizen | 3 | 4 days | 3 | 15 | 70 |
| Good Neighbor | 2 | 4 days | 4 | 20 | 100 |
| Model Citizen | 2 | 3 days | 5 | 30 | 130 |
| Public Pacesetter | 2 | 2 days | 5 | 40 | 150 |
| Distinguished Strider | 1.5 | 2 days | 6 | 45 | 180 |
| Hero of the People | 1 | 2 days | 6 | 60 | 210 |

The last three columns are what the application for a rank asks, all within today and the 6 days before. Only walks that started since the current rank was granted count, and not deleted ones. As walks get older, someone who qualified can stop qualifying.

Apply can always be pressed. After an affidavit, the application is stamped with how it went. A granted rank issues a ration and is never taken away. One that isn't granted shows as such until it is. Hero of the People is the last, and opens the challenges.

A walk has the numbers of when it started, also if a rank is granted, or a challenge starts or ends, while it goes on. A walk's total is rounded down to whole minutes.

Everyone starts as a Subject with 60 minutes, which last 5 days, and 1 ration, also those who used the app before it had ranks, whose walks and minutes stay.

## Rations and challenges

A ration, a stamp on a sheet, gives 30 minutes of screen time, in the app or on the screen that blocks an app. Rations never run out. Once used, the minutes last as long as the rank's do. Green rations are issued for ranks, and black ones for challenges and pledges.

A Hero of the People has challenges. One goes on at a time, it can be given up, and each can be done again. While it goes on, its numbers replace the rank's for walks that start in that time.

| Challenge | What it asks | Gives |
| --- | --- | --- |
| Half pay | for 3 days a minute earns 0.5; walk 60 minutes in that time | 1 ration |
| Use it today | for 3 days minutes last 12 hours; walk 60 minutes in that time | 1 ration |
| Every day | for 7 days a minute earns 0.5; walk 20 minutes each day | 3 rations |

A day of a challenge is 24 hours from when it was started. Only walks that start during a challenge count for it, and of one that goes on past the end, only the minutes before it. The rations come at the end. One that fails or is given up gives nothing and costs nothing more; Every day ends as soon as a day is missed.

## Pledges

On the Rations tab, under the Commonwealth and above the challenges, part of every hour can be pledged for the good of the Commonwealth: 10, 15, 20, 30, 45 or 60 minutes without apps, every hour, for 1 to 24 hours, or 2, 3 or 7 days. One goes on at a time, it can't be taken back, and it is only taken while apps can be blocked and an app on the phone is rationed. No app can be taken off the list meanwhile. Below, apps are the [rationed ones](#rationed-apps).

It is a limit for each hour on the clock. With 20 minutes pledged, 40 can be used in any hour, and then the rationed apps are blocked until the next. What isn't used doesn't carry over. The limit applies at once, in full until the next hour begins, and the chosen length counts from then: two days pledged at 2:10 end at 3:00. Only the chosen length earns rations or virtue. The card shows the hour as a bar with the pledged minutes striped, filled by what has been used, with what the balance falls short of the hour in gray. In its corner, as on Home while a pledge goes on, a raised hand in a ring shows the same hour: clockwise from the top, the minutes used fill it from the start, the pledged ones are at its end, and what may still be used is the thin line between. Before a pledge is made, it shows the chosen minutes. A tap on it on Home opens the pledge. Minutes are used and run out as always, and with none left, apps are blocked as always. Rations can be used except while the limit blocks apps, and don't raise it.

With all 60 pledged, the pledge starts and ends to the minute it was made, and it is as with no minutes until the end: the rationed apps are blocked and rations can't be used.

A pledge of more than 24 hours gives black rations at its end, at any rank: one for each full 24 hours given up in all, and at least one.

| Pledged each hour | 2 days | 3 days | 7 days |
| --- | --- | --- | --- |
| 10 or 15 min | 1 | 1 | 1 |
| 20 min | 1 | 1 | 2 |
| 30 min | 1 | 1 | 3 |
| 45 min | 1 | 2 | 5 |
| 60 min | 2 | 3 | 7 |

It gives none if blocking or counting was switched off while it went on.

A shorter pledge gives no ration, but can earn [virtue](#virtue). Before it is made, the card and the question show what it gives: a black stamp for each ration, or two pairs of leaves for the most virtue of a week, those it would add in green and those already earned ticked.

## Blocked while there are minutes

A pledge of the whole hour, a pledge's limit for an hour and a compulsory rest block apps in one way. No minutes are used meanwhile and none run out: they run out that much later, also those earned by walking then. Home shows the minutes as always, faded under a red "Blocked" stamp with when apps open again, and a tap on it says why. The screen over a blocked app counts down to the same time. With several reasons, each is named, and the time is when apps really open. With no minutes left, Home has no stamp. The stamp also takes the place of the icon of a pledge.

## Compulsory rest

It is on from the start. Under Public health in the settings it can be switched off, and the time before a rest set from 10 to 120 minutes. It starts at 45. Like pledges, it needs walks noticed, screen time counted and apps blocked.

The time on all rationed apps adds up, and 5 minutes in a row away from them, also with the screen off or blocked, starts the count again. When the time is reached, apps are blocked for 30 seconds by a screen that says a rest is coming and closes by itself. After 3 minutes to finish up, they are blocked for 5 minutes. Time already spent away when those begin counts toward them.

From the warning until the rest is over, rations aren't accepted for minutes (they can still be [donated](#virtue)), no app can be taken off the list, and the rest can't be changed or switched off. With no minutes left there is no warning and no rest.

## Virtue

Virtue is what was given up, beside the rank, which is how hard the walking was. It shows as a laurel around the rank's pin on Home and on Ranks. Ranks shows how much there is as a number, and a tap on it says what earned it, under the rank's pin in a large laurel. That laurel is first complete, then rewinds step by step to where it is, and what the next step brings glimmers twice; a tap on it plays this again. With the phone's animations off, it shows where it is at once.

| Deed | Virtue |
| --- | --- |
| Donating a ration | 3 |
| A day on which all three goals of [today's walking](#todays-walking) are met | 1 |
| A pledge of 24 hours or less, kept to the end | 1 for each full 4 hours given up in all |

A ration is donated on the Rations tab, after a question, as it can't be taken back. It gives no screen time, so it can also be done during a pledge or a rest. A day counts once, as soon as walking meets the third goal. Hours given up are counted as for a pledge's rations, and a pledge that gives none because blocking or counting was switched off gives no virtue either. Pledges give at most 2 virtue in a week, Monday to Sunday, by when they end.

Virtue buys nothing and is never lost: deleting a walk doesn't take it away, or let the same day count twice. Everyone starts with none. The laurel grows in 18 steps, each a pair of leaves from the bottom up: six pairs grow, then each gets gold veins, and then each turns brass. The first step comes with the first virtue, the second at 14, and each later one 7 further on, up to the last at 126. Pairs still to grow show as a faint outline.

## What is kept

Every walk is kept for good, until it is deleted. It keeps the time zone it was walked in, so that after travel Reports and Home still show it on the day and at the time it was there. A walk from before time zones were kept goes by the phone's. What counts toward a rank or a challenge goes by the phone's time zone.

The total steps of each calendar day are kept for good too, also those not on a walk, though nothing shows them yet. A day goes by the phone's time zone when the steps were taken. A day without any steps noted is unknown, not 0.

Walks of the last 100 days or so, and any with minutes left, are saved where the app reads them as it opens. Older ones, and the days' steps, are in a database on the phone (Android's SQLite), where Reports reads the walks.

## Privacy

What the app records isn't sent anywhere. It doesn't ask Android for permission to use the internet, and a test fails if a build of it ever does. It isn't backed up, and Android's transfer to a new phone leaves its data behind, so a new phone starts without your walks, minutes and settings. Settings has a paper on privacy, with a link to the [privacy policy](https://walktatorship.dnbg.app/privacy), which opens in the browser.

## Website

[walktatorship.dnbg.app](https://walktatorship.dnbg.app) is the folder `site/`: a page of screenshots, and the privacy policy that the Play Store asks for. It is plain HTML and CSS, with nothing to build. To see it on this computer:

```sh
python3 -m http.server -d site
```

`.github/workflows/site.yml` keeps a copy of it for each commit on `main`. A copy goes live with `apps/app deploy walktatorship-site` in `dbaggott/infrastructure`. The privacy policy has to stay true of the app, so a change to what the app reads or keeps changes `site/privacy/index.html` too.

## Installing it

[Obtainium](https://obtainium.imranr.dev) installs the app and its updates from this repository's releases. In Obtainium, add the app `https://github.com/dbaggott/walktatorship`.

## Building it

[mise](https://mise.jdx.dev) gets the JDK and the Android SDK:

```sh
mise install
mise exec -- sdkmanager --licenses   # once: the build gets the rest of the SDK when these are accepted
mise exec -- ./gradlew assembleDebug testDebugUnitTest lintDebug
```

`mise exec -- tools/try` installs it as **Walktatorship Dev** and opens it, on a connected phone or a running emulator. With neither, it starts an emulator, if Android Studio has set one up.

## Releasing it

A pull request that changes the app says so in a changelog fragment, as `changelog.d/README.md` describes. Once it is merged, the next version is released by itself: `.github/workflows/release-pr.yml` takes the version, and `.github/workflows/release.yml` builds the signed app and publishes it: as `walktatorship.apk`, which Obtainium installs, and as the app bundle `walktatorship.aab`, which is what Google Play takes. Nothing is uploaded to Google.

Every release has to be signed with the same key, or Android refuses the update and the app has to be installed anew, without its data. The key is in the repository's `WALKTATORSHIP_KEYSTORE` secret, which can't be read back, so keep a copy of it elsewhere.

## License

MIT, as in [LICENSE](LICENSE), except for what comes from others, which keeps its own license: the factory, in `.factory` and `.agents/skills` ([MIT](.factory/LICENSE)), and the Stardos Stencil font ([OFL](app/src/main/assets/licenses/stardos_stencil_OFL.txt)).
