The change does what was asked, and I found no way it could lose data, let someone in or break anything people rely on. I changed and committed nothing.

- **What it does:** "Version X" now appears as the last item in the Settings list. It reads the installed app's own version name. Release builds get that name from `.github/release-apk.sh`, and other builds show "Version dev".
- **Tests:** the unit tests pass on a fresh run, including the new one for the version line.
- **Not checked:** I didn't try it on a device or emulator, or build a release APK.

{"problems": []}