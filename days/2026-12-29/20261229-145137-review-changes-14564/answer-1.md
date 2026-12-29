The change does what was asked, and I found nothing that could cause harm, so I changed nothing.

- **Same behaviour:** the three copies in `LedgerStore`, `StepStore` and `FreeAppsStore` now call one shared `SharedPreferences.watch` in `Preferences.kt`. It registers and unregisters the listener as before, and the returned function still holds on to it.
- **No copies left:** my search of `app/src` found no other copy of the listener code.
- **Checks:** the debug unit tests and debug lint ran offline on commit `00f137d` with no errors, and the working tree is clean.

{"problems": []}