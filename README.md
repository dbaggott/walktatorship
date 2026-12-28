# walktatorship

An Android app that makes you earn your screen time by going on walks.

Every minute of walking earns minutes of screen time, two by default, and they can be used for a limited time, 48 hours by default. So a walk of 30 minutes earns 60 minutes, to use whenever you like in the next 48 hours.

The app shows them as a meter, full at 2 hours, and as a timeline with a bar for each walk, which slides left until its minutes run out.

Walks are noticed by the phone's step counter, also while the app is closed, and can't be added by hand. A minute with at least 50 steps is a walking minute. A walk counts from 5 of them, and then all of them count. Pauses of up to 2 minutes don't end it, but earn nothing. A walk that was wrongly noticed can be deleted.

Minutes go down by themselves while the phone is used, those that run out soonest first, and both numbers can be changed. All apps use minutes except Walktatorship, maps and navigation, music, Signal, texting and phone calls. The home screen, the lock screen and what plays with the screen off don't either. At zero nothing more is counted or owed, and nothing is blocked yet.

To see which app is on the screen, the app needs Android's usage access. It reads what Android has noted, so use counts also while the app is closed. Everything stays on the phone. The counting rules are in `app/src/main/kotlin/app/dnbg/walktatorship/counting`, apart from the screen.

## Building it

[mise](https://mise.jdx.dev) gets the JDK and the Android SDK:

```sh
mise install
mise exec -- sdkmanager --licenses   # once: the build gets the rest of the SDK when these are accepted
mise exec -- ./gradlew assembleDebug testDebugUnitTest lintDebug
```

`mise exec -- tools/try` installs it as **Walktatorship Dev** and opens it, on a connected phone or a running emulator. With neither, it starts an emulator, if Android Studio has set one up.
