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

# Settings: a theme choice, a clearer Add an app button, and no Walking section (#40)

**Theme.** Add a choice of Light, Dark or System. It starts as System, which is how it works today. It applies at once, stays after a restart, and covers every screen of the app, including the one that blocks an app and the window background while the app opens.

**Apps that use no minutes.**

- Replace "Walktatorship, your home screen, phone calls and apps for emergencies never use any." with "The Walktatorship does not care about your use of certain apps." Which apps are free stays the same.
- "To add an app, you need more than 60 minutes of screen time. You have 12." no longer shows all the time. It appears when the add button is pressed without enough minutes.
- So the button can be pressed at any time. Without enough minutes it has a muted, ambiguous color that doesn't clearly say whether it is available. With enough minutes it is very clearly colored, in the app's main green. Its text stays readable in both, in light and dark. A screen reader says when it is locked.
- The rule itself stays: adding an app takes more than 60 minutes.

**Walking.** Remove this section, with "Screen minutes per minute walked" and "Minutes last". Levels shows this now.
