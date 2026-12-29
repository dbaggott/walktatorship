I found no problems, so I changed and committed nothing.

**What was asked for:**
- The Privacy button sits below App Exemptions and above the version.
- The paper has your five paragraphs word for word, and the last one is set apart.
- The internet-permission test works: I temporarily added the permission, one privacy test failed, and I then restored the file.

**Harm:** The full `check` and the release build passed, and neither built APK asks for internet permission. The release APK includes the rules that exclude the app's data from cloud backup and phone-to-phone transfer.

A new phone now starts without walks, minutes or settings. The pull request and changelog both say so, and it's what keeps "nowhere else" true, so I don't count it as a problem. I didn't try a transfer on a real phone.

{"problems": []}