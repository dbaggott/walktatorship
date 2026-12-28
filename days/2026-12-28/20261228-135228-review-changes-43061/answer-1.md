I found no real problems, so I changed and committed nothing. The change does what was asked: there's a sacrifice section at the bottom of the Rations tab, your balance reads 0 and non-exempt apps are blocked for the chosen time, and no minutes are used or expire until it ends. The unit tests (`testDebugUnitTest`) pass. I didn't try it on a device or emulator.

I read through these for harm:

- **Saved minutes:** expiry is correctly pushed back for existing walks, walks that grow during a sacrifice, and a second sacrifice after the first. Older saved data still loads.
- **Lockout:** calls, emergency apps and the other always-free apps stay usable. A sacrifice is only offered when blocking is set up.
- **Ways around it:** rations and new App Exemptions are refused while it runs.
- **Existing behaviour:** warnings, the blocked screen and the walk timeline still behave sensibly, both during a sacrifice and after it ends.

{"problems": []}