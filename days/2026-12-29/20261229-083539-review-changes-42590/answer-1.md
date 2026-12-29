I found nothing that should stop the merge. The change does what was asked, and I found no way it loses data, lets somebody in, or breaks something people rely on.

**What I checked**
- **Unit tests:** `testDebugUnitTest` passes locally. I didn't try it on a phone or emulator, and I didn't check GitHub's CI status.
- **Keeping minutes while blocked:** holds cover the rest, the whole-hour pledge and the hourly limit, including use that is counted late and walks earned meanwhile. Saved ledgers from before this change are read correctly for an existing sacrifice.
- **The rest itself:** I read through the warning, the 3 finishing minutes, time already spent away, the restart of the count, and the refusal of rations, exemptions and setting changes.
- **Removing the "zero balance during a sacrifice" rule:** the places that relied on it now check for the block itself, including adding exemptions and accepting rations.
- **Wording:** the text about minutes being kept is gone from the app and the README.

The rest still happens if minutes run out during the finishing minutes. The pull request states this as an assumption, and it fits the rule that there is no way out once the warning starts, so I haven't listed it.

{"problems": []}