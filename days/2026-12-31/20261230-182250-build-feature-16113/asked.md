# Get the app ready for the Play Store: disclosures, settings never blocked, a privacy link, and an app bundle (#168)

I want to be able to list the app on the Play Store. These are the changes to the app and its build that Google's rules call for. The store listing, Google's forms and videos, and the testing are mine to do and not part of this.

It builds on the intro and Rationed Apps from https://github.com/dbaggott/walktatorship/issues/167.

## Blocking can always be switched off

[Google forbids](https://support.google.com/googleplay/android-developer/answer/9888170) using an accessibility service to keep people from disabling or uninstalling an app. So the phone's settings, and the parts of Android that install and uninstall apps, are never blocked: not at zero minutes, and not in a pledge or a rest. They can't be put on Rationed Apps and don't show among the apps to choose from. Every text that says the settings can be blocked changes to match, in the app and in the README.

## Asking before blocking and before counting screen time

Google wants [a disclosure and a clear yes](https://support.google.com/googleplay/android-developer/answer/10964491) in the app before the accessibility service is turned on. I want the same for usage access. In both places that ask, the intro and the cards on Home:

- Each of the two has its own disclosure, on its own, not mixed with the other or with anything else.
- It says what the app sees, what it does with that, and that it stays on the phone. The one for blocking names Android's accessibility service, and says that the app hears when a window comes up, sees which app is in front, and covers a rationed app when it is to be blocked, and that it can't read what is on the screen.
- There are two clear buttons, one to agree and one to decline. Only agreeing leads to Android's settings. Going back or tapping beside it doesn't count as agreeing.
- After declining, the app works as it does now without that access, and Home still offers it. Pressing that shows the disclosure again.

These have to be plain and exact. The Walktatorship's voice is welcome around them, but no joke may blur what is being agreed to.

## Privacy policy

[Google wants](https://support.google.com/googleplay/android-developer/answer/10144311) a privacy policy linked in the app, also when nothing is collected. The Privacy paper in Settings gets a link to https://walktatorship.dnbg.app/privacy, which opens in the browser. I will put the page there. The app still never asks for permission to use the internet, and the paper's words stay.

## An app bundle with each release

Google Play takes new apps as an app bundle (AAB), not an APK. Each release also builds a signed bundle, `walktatorship.aab`, from the same commit, with the same version and key, and publishes it beside `walktatorship.apk`. The APK stays as it is, so that Obtainium goes on working. Nothing is uploaded to Google.