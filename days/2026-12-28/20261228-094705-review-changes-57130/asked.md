# Settings: a theme choice, a clearer Add an app button, and no Walking section (#40)

**Theme.** Add a choice of Light, Dark or System. It starts as System, which is how it works today. It applies at once, stays after a restart, and covers every screen of the app, including the one that blocks an app and the window background while the app opens.

**Apps that use no minutes.**

- Replace "Walktatorship, your home screen, phone calls and apps for emergencies never use any." with "The Walktatorship does not care about your use of certain apps." Which apps are free stays the same.
- "To add an app, you need more than 60 minutes of screen time. You have 12." no longer shows all the time. It appears when the add button is pressed without enough minutes.
- So the button can be pressed at any time. Without enough minutes it has a muted, ambiguous color that doesn't clearly say whether it is available. With enough minutes it is very clearly colored, in the app's main green. Its text stays readable in both, in light and dark. A screen reader says when it is locked.
- The rule itself stays: adding an app takes more than 60 minutes.

**Walking.** Remove this section, with "Screen minutes per minute walked" and "Minutes last". Levels shows this now.

## The factory said

In Settings you can now pick Light, Dark or System under Times, the Walking section is gone, and Add an app is pale green until you have enough minutes (only pressing it then explains why, until you leave Settings) and main green once you do. I couldn't try it on a phone or emulator, so switching themes, including the blocking screen and the window while the app opens, still needs a look on a real phone. The picture `.git/show/settings-locked-and-open-light-and-dark.png` shows the button locked and unlocked, in light and dark.

It is built. It goes into `main` once it has passed the checks.



![settings locked and open light and dark](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261228-094243-build-feature-56191/shown-1.png)

---

The pull request for it:

# Settings: a theme choice, a clearer Add an app button, and no Walking section (#41)

In Settings you can now pick Light, Dark or System under Times, the Walking section is gone, and Add an app is pale green until you have enough minutes (only pressing it then explains why, until you leave Settings) and main green once you do. I couldn't try it on a phone or emulator, so switching themes, including the blocking screen and the window while the app opens, still needs a look on a real phone. The picture `.git/show/settings-locked-and-open-light-and-dark.png` shows the button locked and unlocked, in light and dark.

Closes #40.

![settings locked and open light and dark](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261228-094243-build-feature-56191/shown-1.png)