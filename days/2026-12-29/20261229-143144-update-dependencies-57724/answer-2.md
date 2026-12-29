I removed the Java 27 changes, since this job isn't allowed to touch those files. The checks passed on Java 27 in a test run that left the files alone, and I'm writing up the result now.

I changed nothing: moving to Java 27 needs files this job may not change, and the other versions I checked are already the newest stable ones.

I dropped my earlier "Build with Java 27" commit, so the checkout matches `main` at release 1.25.0 and there is nothing to land. I compared the Android build plugin, Kotlin's Compose plugin, the Compose libraries, the activity library, the two test libraries and Gradle. The Android command-line tools are current too.

Needs a person: moving the Java version from 25 to 27 means editing `mise.toml`, `.github/workflows/ci.yml` and `.github/workflows/release.yml`, which this work may not change.
{"decisions": [{"name": "Java version upgrade", "problem": "The app is still built with Java 25, not the newest stable Java 27, and the factory may not make that change. You would notice no difference in the app.", "options": [{"what": "A person changes 25 to 27 in mise.toml, .github/workflows/ci.yml and .github/workflows/release.yml", "pros": "Newest stable, as you asked", "cons": "Fixes stop when Java 28 arrives, so it needs moving again soon"}, {"what": "Stay on Java 25, the long-term-support version", "pros": "Keeps getting fixes for years", "cons": "Not the newest version"}]}]}

You won't notice any change in the app. I recommend Java 27 because you asked for the newest stable versions; the app's build and tests passed with it here, though I didn't try the signed release build.

## Couldn't update Java (JDK) from 25 to 27

Nothing in the app breaks: with Java 27.0.1.1, `mise exec java@temurin-27 -- ./gradlew assembleDebug testDebugUnitTest lintDebug --rerun-tasks` succeeds. It does print a warning that a test library uses something a future Java will block unless it is explicitly allowed.

The update was put back because it has to change `mise.toml`, `.github/workflows/ci.yml` and `.github/workflows/release.yml` together, and the factory may not change them. In each, `25` becomes `27` (`temurin-25` becomes `temurin-27` in `mise.toml`). The signed release build was not tried with Java 27.

{"decisions": [{"name": "Java version upgrade", "problem": "The app is still built with Java 25, not the newest stable Java 27, and the factory may not make that change. You would notice no difference in the app.", "options": [{"what": "A person changes 25 to 27 in mise.toml, .github/workflows/ci.yml and .github/workflows/release.yml", "pros": "Newest stable, as you asked", "cons": "Fixes stop when Java 28 arrives, so it needs moving again soon"}, {"what": "Stay on Java 25, the long-term-support version", "pros": "Keeps getting fixes for years", "cons": "Not the newest version"}]}]}