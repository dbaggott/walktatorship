The change does what was asked, with one gap in the privacy promise.

**What I checked**
- The Privacy button sits below App Exemptions and above the version.
- The paper's text matches your words, the last paragraph stands apart, and **Understood** closes it.
- The tests pass on a full rerun.
- When I temporarily added the internet permission to the app's manifest, the new privacy test failed, as it should. I then restored the file.
- The built debug and release manifests don't ask for internet access.
- I saw nothing that could lose data, let anyone in, or break existing behaviour.

**The gap:** the paper says your walks are "nowhere else", but the app doesn't block Android's phone-to-phone transfer. The factory raised this as needing your call, and I found no answer to it. I didn't repair it because the fix needs a new file, and I haven't tried a transfer on a phone. I made no commit.

{"problems": [{"title": "Walks can be copied to a new phone despite \"nowhere else\"", "what": "The new privacy paper (string privacy_recorded in app/src/main/res/values/values.xml) says walks, steps and the apps used are recorded on this phone and nowhere else, and the request says the promise has to stay true. app/src/main/AndroidManifest.xml only sets android:allowBackup=\"false\" and has no android:dataExtractionRules, while the app targets SDK 37. Android's Auto Backup guidance (https://developer.android.com/identity/data/autobackup, note under 'Enable and disable backup') says that on some manufacturers' devices this stops cloud backup but not device-to-device transfer, so setting up a new phone can copy the app's data to it. To fix it, add data extraction rules that exclude all of the app's data from device-transfer (which also means walks don't move to a new phone), or change the wording. This comes from the documentation and the manifest; it was not tried on a phone. The factory asked about it and no answer is recorded.", "serious": false, "take_out": false}]}