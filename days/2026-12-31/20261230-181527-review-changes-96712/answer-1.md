I found no real problems. The change does what was asked, and I changed and committed nothing.

**What I checked**
- **Unit tests:** they pass (`./gradlew test`, exit 0).
- **Blocking:** only listed apps use minutes and get blocked. Calls, emergency apps, home screens and Walktatorship stay free even if listed. The phone's settings are blocked only if listed.
- **Taking an app off:** it needs more than 60 minutes left, and is refused during a pledge or from a rest's warning until it ends. The last app can't be removed.
- **Intro:** it starts before anything else, resumes where it was left, and returns to choosing apps if none is chosen. Nothing is pre-ticked, and each permission can be skipped.
- **Compulsory rest:** it is on by default at 45 minutes.
- **Wording:** I found no leftover text in the app or README that mentions exemptions or says all apps use minutes.

Nothing was tried on a real phone. That includes the permission screens and whether your browsers show up among the usual suspects.

{"problems": []}