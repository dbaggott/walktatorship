# walktatorship

An Android app that makes you earn your screen time by going on walks.

Every minute of walking earns minutes of screen time, two by default, and they can be used for a limited time, 48 hours by default. So a walk of 30 minutes earns 60 minutes, to use whenever you like in the next 48 hours.

The app shows them as a meter, full at 2 hours, and as a timeline with a bar for each walk, which slides left until its minutes run out.

Walks are noticed by the phone's step counter, also while the app is closed, and can't be added by hand. A minute with at least 50 steps is a walking minute. A walk counts from 5 of them, and then all of them count. Pauses of up to 2 minutes don't end it, but earn nothing. A walk that was wrongly noticed can be deleted.

Minutes that run out soonest are used first, and both numbers can be changed. So far minutes are used by hand: the app doesn't measure screen time or block anything. Everything stays on the phone. The counting rules are in `app/src/main/kotlin/app/dnbg/walktatorship/counting`, apart from the screen.

## Building it

[mise](https://mise.jdx.dev) gets the JDK and the Android SDK:

```sh
mise install
mise exec -- sdkmanager --licenses   # once: the build gets the rest of the SDK when these are accepted
mise exec -- ./gradlew assembleDebug testDebugUnitTest lintDebug
```

`mise exec -- tools/try` installs it as **Walktatorship Dev** and opens it, on a connected phone or a running emulator. With neither, it starts an emulator, if Android Studio has set one up.
