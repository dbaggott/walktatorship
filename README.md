# walktatorship

An Android app that makes you earn your screen time by going on walks.

Every minute of walking earns minutes of screen time, two by default, and they can be used for a limited time, 48 hours by default. So a walk of 30 minutes earns 60 minutes, to use whenever you like in the next 48 hours. The app is only a first screen so far.

## Building it

[mise](https://mise.jdx.dev) gets the JDK and the Android SDK:

```sh
mise install
mise exec -- sdkmanager --licenses   # once: the build gets the rest of the SDK when these are accepted
mise exec -- ./gradlew assembleDebug testDebugUnitTest lintDebug
```

`mise exec -- ./gradlew installDebug` puts it on a connected phone or a running emulator, as **Walktatorship Dev**.
