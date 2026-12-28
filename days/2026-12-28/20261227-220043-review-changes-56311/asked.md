# Make the app look modern and elegant (#25)

The app works, but it looks plain: standard colors, default text styles and text buttons. I want it to look modern and elegant, on every screen: the main screen, settings, the dialogs and the screen that blocks an app. It should look good in both light and dark mode.

- **Gear icon for settings.** Replace the "Settings" text button on the main screen with a gear icon in the top corner.
- **Trash icon for removing apps.** In settings, replace the "Remove" text button beside each app that uses no minutes with a trash icon. Use the same icon in place of "Delete" beside each walk on the main screen. The questions asked before something is removed or deleted stay as they are.
- **No setting info on the main screen.** Remove the line that says how many minutes a minute of walking earns and how many hours they last. Those numbers belong in settings, where they already are.
- **Nothing that looks like a limit on minutes.** There is no limit on the minutes I can collect, but the meter says "Full at 2 hours" and stops growing there. Remove the meter and that label. The number of minutes left and the timeline show it all, and both must still look good with many hours collected. Update the README, which describes the meter.

Give each icon a label for screen readers, and for the trash icons one that names the app or walk.

The main screen keeps the minutes left, when the next ones run out, the timeline, the walks, and the cards that ask for a missing permission. How minutes are earned, used and blocked doesn't change.

There is no set style, color or font: choose one look and use it throughout. Show pictures of the main screen, settings and the blocked screen, in light and dark, and one of the main screen with more than 10 hours collected.

## The factory said

Every screen now has a forest-green look in light and dark, with large serif numbers, rounded cards, a gear for settings and trash icons for removing, and the 2-hour meter and the earning line are gone. I chose the colours and style myself, also made the "Back" button in settings an arrow, and made the "Delete" and "Remove" buttons in the confirmation questions red. The pictures in `.git/show` were drawn on the computer rather than a phone, so fonts and spacing may look slightly different on yours.

It is built. It goes into `main` once it has passed the checks.



![blocked light and dark](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261227-215404-build-feature-54124/shown-1.png)

![dialogs light and dark](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261227-215404-build-feature-54124/shown-2.png)

![main light and dark](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261227-215404-build-feature-54124/shown-3.png)

![main with 13 hours](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261227-215404-build-feature-54124/shown-4.png)

![settings light and dark](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261227-215404-build-feature-54124/shown-5.png)

---

The pull request for it:

# Make the app look modern and elegant (#26)

Every screen now has a forest-green look in light and dark, with large serif numbers, rounded cards, a gear for settings and trash icons for removing, and the 2-hour meter and the earning line are gone. I chose the colours and style myself, also made the "Back" button in settings an arrow, and made the "Delete" and "Remove" buttons in the confirmation questions red. The pictures in `.git/show` were drawn on the computer rather than a phone, so fonts and spacing may look slightly different on yours.

Closes #25.

![blocked light and dark](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261227-215404-build-feature-54124/shown-1.png)

![dialogs light and dark](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261227-215404-build-feature-54124/shown-2.png)

![main light and dark](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261227-215404-build-feature-54124/shown-3.png)

![main with 13 hours](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261227-215404-build-feature-54124/shown-4.png)

![settings light and dark](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261227-215404-build-feature-54124/shown-5.png)