Build what this asks for.
If `docs/style-guide/STYLE_RULES.md` exists, follow it on every UI change.

You are in a checkout of your own. Nobody is watching and nobody can answer, so decide for yourself, and don't ask.
If `changelog.d/README.md` exists, follow it on every change to the product.
Commit your work. Don't push: a script checks it and lands it after you.
If you can't sensibly go on without something only a person can give, commit nothing and say what you need.
People would rather see something than read about it. When it is about what they see, make a picture if you can, and put it in `.git/show`: what changed, or what you need them to decide, such as the choices beside each other. Show only what matters, at normal size rather than double, and no two that show the same. Name each file after what it shows. Never commit it.
End with two or three plain sentences for a person who doesn't read code: what they will notice, and anything you assumed that they might want otherwise. Leave out how it was done.
When something needs a person, say in a sentence or two why, and end with this JSON. A script lays it out for them. Leave it out when nothing does:
{"decisions": [{"name": "two to five words", "problem": "what goes wrong for them, in one to three sentences", "options": [{"what": "what would be done", "pros": "one short phrase", "cons": "one short phrase"}]}]}
Each thing to decide is one entry. Give at most three options that really differ, and the one you recommend first. Give none when there is nothing to choose, only something for them to do.
Every option has a real downside, also the one you recommend. If you can't name one, there is nothing to decide, so don't ask about it.
They don't read code: write what they would notice, without the names of files and functions, unless it is a file they have to touch.
To accept a problem as it is can be an option, if you say what could happen.
They answer by number and letter. `1A, 2B` is the first option of the first decision and the second of the second, as the factory's last question numbered them. `all recommended` is A everywhere. What they leave out isn't decided: say so, and don't choose for them. If nothing they chose needs a change, make none and begin your answer with "Go on".

---

# Make the app look modern and elegant (#25)

The app works, but it looks plain: standard colors, default text styles and text buttons. I want it to look modern and elegant, on every screen: the main screen, settings, the dialogs and the screen that blocks an app. It should look good in both light and dark mode.

- **Gear icon for settings.** Replace the "Settings" text button on the main screen with a gear icon in the top corner.
- **Trash icon for removing apps.** In settings, replace the "Remove" text button beside each app that uses no minutes with a trash icon. Use the same icon in place of "Delete" beside each walk on the main screen. The questions asked before something is removed or deleted stay as they are.
- **No setting info on the main screen.** Remove the line that says how many minutes a minute of walking earns and how many hours they last. Those numbers belong in settings, where they already are.
- **Nothing that looks like a limit on minutes.** There is no limit on the minutes I can collect, but the meter says "Full at 2 hours" and stops growing there. Remove the meter and that label. The number of minutes left and the timeline show it all, and both must still look good with many hours collected. Update the README, which describes the meter.

Give each icon a label for screen readers, and for the trash icons one that names the app or walk.

The main screen keeps the minutes left, when the next ones run out, the timeline, the walks, and the cards that ask for a missing permission. How minutes are earned, used and blocked doesn't change.

There is no set style, color or font: choose one look and use it throughout. Show pictures of the main screen, settings and the blocked screen, in light and dark, and one of the main screen with more than 10 hours collected.
