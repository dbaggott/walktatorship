I found no real problems. The change does what issue #102 asks, and I saw no way for it to lose data, let somebody in, or break existing behaviour in a way that matters.

I checked this by reading the diff and the surrounding code. I didn't run the tests or try it on a device, and nothing was changed.

- **Keeping minutes:** holds cover the whole-hour pledge, the hourly limit, the warning and the rest. Overlapping holds count once. A sacrifice saved by the old version turns into the same hold. A rest cut short by time already away gives back the extra hold.
- **Rest flow:** the rest triggers only with usable minutes and an app that uses them in front. The warning closes itself into its own task. Rations, exemptions and changes to the rest setting are refused until it is over.
- **Blocked display:** with several reasons, the opening time follows the chain of overlapping blocks. With no minutes, Home shows no stamp. The wording about kept minutes is gone from the app's strings and the README's pledge section.

{"problems": []}