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

# Website: say the app is privacy-first, and make the install section clearer (#190)

Changes to 'Install it' on the website:

1. Beneath the heading, say 'Do this on your Android phone.' and, on a line of its own, '(iPhone not supported)'.
2. In step 1, link Obtainium to https://obtainium.imranr.dev/ instead of its GitHub releases, and say what it is and which button to use: 'It’s an open source tool that makes it easy to install apps and keep them up to date. On its page, tap “Download Universal APK”.' (A script puts that button on the page, so it isn't in the page's source.)
3. Make the section more compact, and make it look right on a computer. Put each number beside its step instead of above it, and stack the steps in one narrower form at every width, so that step 1 doesn't leave half the form empty and the address fits on one line on a computer.

And at the top of the page:

4. Change the opening sentence to 'A privacy-first Android app that makes you earn your screen time by going on walks.' Use it in the page's description and the README too, which have the old sentence.
5. Beneath it, above the 'Install it' button, add a smaller line that links to the privacy page: 'No accounts, no ads, no tracking. Your walks stay on your phone.'

The one-tap link keeps the wording from https://github.com/dbaggott/walktatorship/issues/188. It should still look like the rest of the site, in light and dark.

The pictures show only the install section, and are a guide to the look, not exact measurements.

Now:

![The section now, on a computer and on a phone](/Users/dan/git/walktatorship/.factory/local/runs/20261231-094202-build-feature-42701/pictures/13d29828-4886-4106-9a5b-55cd711d22c6.png)

Wanted:

![The section as wanted, on a computer and on a phone](/Users/dan/git/walktatorship/.factory/local/runs/20261231-094202-build-feature-42701/pictures/9eb70eee-ad07-48ea-be42-c9d162004709.png)
