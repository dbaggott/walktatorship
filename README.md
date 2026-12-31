# The Walktatorship

A privacy-first Android app that makes you earn your screen time by going on walks.

I built this to test out a software factory I was working on.

[<img src="site/img/home-light.webp" width="270" alt="The Home screen: a Model Citizen with 189 minutes remaining, and meters for today’s walking.">](https://walktatorship.dnbg.app)

See more of it at [walktatorship.dnbg.app](https://walktatorship.dnbg.app).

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

## Finding your way around

- The app is in `app/src/main/kotlin/app/dnbg/walktatorship`. The rules for counting are in `counting`, apart from the screens.
- To add a report, make a `Report` and put it in `REPORTS`.
- The app doesn't ask Android for permission to use the internet, and a test fails if a build of it ever does.
- How the app behaves isn't described here. The code and its tests say.

## Releasing it

A pull request that changes the app says so in a changelog fragment, as `changelog.d/README.md` describes. Once it is merged, the next version is released by itself: `.github/workflows/release-pr.yml` takes the version, and `.github/workflows/release.yml` builds the signed app and publishes it: as `walktatorship.apk`, which Obtainium installs, and as the app bundle `walktatorship.aab`, which is what Google Play takes. Nothing is uploaded to Google.

Every release has to be signed with the same key, or Android refuses the update and the app has to be installed anew, without its data. The key is in the repository's `WALKTATORSHIP_KEYSTORE` secret, which can't be read back, so keep a copy of it elsewhere.

## Website

[walktatorship.dnbg.app](https://walktatorship.dnbg.app) is the folder `site/`: a page of screenshots, and the privacy policy that the Play Store asks for. It is plain HTML and CSS, with nothing to build. To see it on this computer:

```sh
python3 -m http.server -d site
```

`.github/workflows/site.yml` keeps a copy of it for each commit on `main`. A copy goes live with `apps/app deploy walktatorship-site` in `dbaggott/infrastructure`. The privacy policy has to stay true of the app, so a change to what the app reads or keeps changes `site/privacy/index.html` too.

## License

MIT, as in [LICENSE](LICENSE), except for what comes from others, which keeps its own license: the factory, in `.factory` and `.agents/skills` ([MIT](.factory/LICENSE)), and the Stardos Stencil font ([OFL](app/src/main/assets/licenses/stardos_stencil_OFL.txt)).
