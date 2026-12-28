# walktatorship

An Android app that makes you earn your screen time by going on walks.

Every minute of walking earns minutes of screen time, and they can be used for a limited time. Both numbers depend on your level, which starts easy and gets harder as you walk more. At level 1 a walk of 30 minutes earns 120 minutes, to use whenever you like in the next 5 days.

The app shows how many minutes are left, with no limit on how many can be collected, and a timeline with a bar for each walk, which slides left toward now until its minutes run out, and is then gone. What ran out isn't shown, so that nothing nudges anyone to use minutes up.

It has four tabs: Home, with the minutes, the timeline and what to aim for next; Levels, with the coupons and challenges; Walks, with each walk's times, steps and minutes earned; and Settings. Times are written with AM and PM, or with 24 hours if the settings say so. The app is light or dark as the phone is, unless the settings say which.

Walks are noticed by the phone's step counter, also while the app is closed, and can't be added by hand. A minute with at least 50 steps is a walking minute. A walk counts from 5 of them, and then all of them count. Pauses of up to 2 minutes don't end it, but earn nothing. A walk that was wrongly noticed can be deleted.

Minutes go down by themselves while the phone is used, those that run out soonest first. All apps use minutes except Walktatorship, phone calls, apps for emergencies and, from the start, maps and navigation, music, Signal, texting and the camera. The home screen, the lock screen and what plays with the screen off don't either. The settings also change which apps use no minutes: an app can be taken off that list at any time, and added only with more than 60 minutes left. At zero nothing more is counted or owed, and the apps that use minutes are blocked until a walk earns more. That includes the phone's settings. Warnings come at 30, 15, 5 and 1 minutes left.

Blocking needs the app to be turned on as an accessibility service, and it only works while walks can be noticed, so that there is always a way to earn minutes. Apps for emergencies are never blocked. A video already in a floating window isn't blocked, and Android lets a person turn blocking off, in the settings or by removing the app.

To see which app is on the screen, the app needs Android's usage access. It reads what Android has noted, so use counts also while the app is closed. Everything stays on the phone. The counting rules are in `app/src/main/kotlin/app/dnbg/walktatorship/counting`, apart from the screen.

## Levels

| Level | A minute of walking earns | Minutes last | Goals that open the next level |
| --- | --- | --- | --- |
| 1 | 4 | 5 days | walk on 2 days in one week, one walk of 10 minutes, 40 minutes in all |
| 2 | 3 | 5 days | 3 days in one week, one walk of 15 minutes, 80 minutes in all |
| 3 | 3 | 4 days | 4 days in one week, one walk of 20 minutes, 120 minutes in all |
| 4 | 2 | 4 days | 5 days in one week, one walk of 30 minutes, 150 minutes in all |
| 5 | 2 | 3 days | 5 days in one week, one walk of 40 minutes, 200 minutes in all |
| 6 | 2 | 2 days | 6 days in one week, one walk of 45 minutes, 250 minutes in all |
| 7 | 1.5 | 2 days | 6 days in one week, one walk of 60 minutes, 300 minutes in all |
| 8 | 1 | 2 days | none: this is the top, and it opens the challenges |

The goals count walks that started since the level did, and not deleted ones. "One week" is any 7 days in a row. With all three reached, a button moves you up, which gives a coupon. You can stay on a level as long as you like, and there is no way back down.

A walk has the numbers of when it started, also if you move up, or a challenge starts or ends, while it goes on. A walk's total is rounded down to whole minutes.

Everyone starts at level 1 with 60 minutes, which last 5 days, and 1 coupon, also those who used the app before it had levels, whose walks and minutes stay.

## Coupons and challenges

A coupon gives 30 minutes of screen time, in the app or on the screen that blocks an app. Coupons never run out. Once used, the minutes last as long as the level's do.

At level 8 there are challenges. One goes on at a time, it can be given up, and each can be done again. While it goes on, its numbers replace the level's for walks that start in that time.

| Challenge | What it asks | Gives |
| --- | --- | --- |
| Half pay | for 3 days a minute earns 0.5; walk 60 minutes in that time | 1 coupon |
| Use it today | for 3 days minutes last 12 hours; walk 60 minutes in that time | 1 coupon |
| Every day | for 7 days a minute earns 0.5; walk 20 minutes each day | 3 coupons |

A day of a challenge is 24 hours from when it was started. Only walks that start during a challenge count for it, and of one that goes on past the end, only the minutes before it. The coupons come at the end. One that fails or is given up gives nothing and costs nothing more; Every day ends as soon as a day is missed.

## Installing it

[Obtainium](https://obtainium.imranr.dev) installs the app and its updates from this repository's releases. The repository is private, so Obtainium needs a token:

1. Make a [fine-grained token](https://github.com/settings/personal-access-tokens/new) for this repository alone, with **Contents** set to read-only.
2. In Obtainium, enter it as the **GitHub access token** in the settings.
3. Add the app `https://github.com/dbaggott/walktatorship`.

When the token expires, updates stop until it has a new one.

## Building it

[mise](https://mise.jdx.dev) gets the JDK and the Android SDK:

```sh
mise install
mise exec -- sdkmanager --licenses   # once: the build gets the rest of the SDK when these are accepted
mise exec -- ./gradlew assembleDebug testDebugUnitTest lintDebug
```

`mise exec -- tools/try` installs it as **Walktatorship Dev** and opens it, on a connected phone or a running emulator. With neither, it starts an emulator, if Android Studio has set one up.

## Releasing it

A pull request that changes the app says so in a changelog fragment, as `changelog.d/README.md` describes. Once it is merged, the next version is released by itself: `.github/workflows/release-pr.yml` takes the version, and `.github/workflows/release.yml` builds the signed app and publishes it.

Every release has to be signed with the same key, or Android refuses the update and the app has to be installed anew, without its data. The key is in the repository's `WALKTATORSHIP_KEYSTORE` secret, which can't be read back, so keep a copy of it elsewhere.
