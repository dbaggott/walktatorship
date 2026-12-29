**Not ready yet**, says review-changes: Walks can be copied to a new phone despite "nowhere else"



Walks can be copied to a new phone despite "nowhere else"

The new privacy paper (string privacy_recorded in app/src/main/res/values/values.xml) says walks, steps and the apps used are recorded on this phone and nowhere else, and the request says the promise has to stay true. app/src/main/AndroidManifest.xml only sets android:allowBackup="false" and has no android:dataExtractionRules, while the app targets SDK 37. Android's Auto Backup guidance (https://developer.android.com/identity/data/autobackup, note under 'Enable and disable backup') says that on some manufacturers' devices this stops cloud backup but not device-to-device transfer, so setting up a new phone can copy the app's data to it. To fix it, add data extraction rules that exclude all of the app's data from device-transfer (which also means walks don't move to a new phone), or change the wording. This comes from the documentation and the manifest; it was not tried on a phone. The factory asked about it and no answer is recorded.

---

# Settings has a Privacy section that says how the Walktatorship treats privacy (#74)

I want a Privacy section in Settings. Pressing it opens a paper, like the app's other ones, that says how the Walktatorship treats privacy.

It goes near the bottom of Settings, below App Exemptions and above the version.

The text, under the title "Privacy":

> The Walktatorship is vigilant about your walks. It is obsessed with your privacy.
>
> Your walks, your steps and the apps you use are recorded on this phone and nowhere else. No accounts. No ads. No tracking.
>
> The Walktatorship makes no network calls. It never even asked Android for permission to use the internet.
>
> Companies that collect data about your health are creepy. The Walktatorship has opinions about your legs, but it keeps them to itself.
>
> *The secret of the Walktatorship? There is no one else here. You are its Supreme Walktator. Shhh.*

- Keep these words. The last paragraph is the punchline, so it stands apart from the rest.
- The promise has to stay true. The app doesn't ask for Android's internet permission today, and a test should fail if the built app ever does, also through a library.

## What I turned down

- A "Classified" stamp by the secret.
- Encrypting the stored data in the app as well. Android already encrypts it, and a lost key would mean lost walks.

## The factory said

Near the bottom of Settings, below App Exemptions and above the version, there is now a **Privacy** button. It opens a paper with your words, with the secret set apart under a double line in italics, and an **Understood** button to close it; a test now fails if the built app ever asks to use the internet. The pictures were drawn on the computer, not taken on a phone.

One thing needs your call: the paper says your walks are on this phone "and nowhere else", but Android can still copy them to a new phone when you set one up with its phone-to-phone transfer. I found this in Google's guidance ([backup advice](https://developer.android.com/privacy-and-security/risks/backup-best-practices), [Auto Backup](https://developer.android.com/identity/data/autobackup)) and haven't tried it on a phone.

1. Moving to a new phone: The paper says your walks and apps used are on this phone and nowhere else. If you set up a new phone with Android's phone-to-phone transfer, they can be copied to it, so the promise isn't strictly true.

It is built. It goes into `main` once it has passed the checks.



![privacy paper](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261228-190939-build-feature-3265/shown-1.png)

![settings privacy button](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261228-190939-build-feature-3265/shown-2.png)

---

The pull request for it:

# Settings has a Privacy section that says how the Walktatorship treats privacy (#75)

Near the bottom of Settings, below App Exemptions and above the version, there is now a **Privacy** button. It opens a paper with your words, with the secret set apart under a double line in italics, and an **Understood** button to close it; a test now fails if the built app ever asks to use the internet. The pictures were drawn on the computer, not taken on a phone.

One thing needs your call: the paper says your walks are on this phone "and nowhere else", but Android can still copy them to a new phone when you set one up with its phone-to-phone transfer. I found this in Google's guidance ([backup advice](https://developer.android.com/privacy-and-security/risks/backup-best-practices), [Auto Backup](https://developer.android.com/identity/data/autobackup)) and haven't tried it on a phone.

1. Moving to a new phone: The paper says your walks and apps used are on this phone and nowhere else. If you set up a new phone with Android's phone-to-phone transfer, they can be copied to it, so the promise isn't strictly true.

Closes #74.

![privacy paper](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261228-190939-build-feature-3265/shown-1.png)

![settings privacy button](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261228-190939-build-feature-3265/shown-2.png)

## The factory said

**Not ready yet**, says review-changes: Walks can be copied to a new phone despite "nowhere else"