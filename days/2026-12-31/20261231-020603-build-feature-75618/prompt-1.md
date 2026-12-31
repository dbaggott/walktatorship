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

# Website: say how to install the app, in two steps (#186)

The website shows the app but doesn't say how to get it. Add a short section, "Install it", with two numbered steps:

1. **Get Obtainium.** It installs the app and keeps it up to date. "Obtainium" links to `https://github.com/ImranR98/Obtainium/releases/latest`.
2. **Add The Walktatorship.** In Obtainium, add this address: `https://github.com/dbaggott/walktatorship`

The address in step 2 is written out in full, so that it can be copied. Beneath it is a link, "On your phone? Add it in one tap", to `obtainium://add/https://github.com/dbaggott/walktatorship`, which opens Obtainium with the address filled in. It does nothing without Obtainium, so it is an extra and doesn't replace the address.

The section comes after the screenshots, just above the footer. A link at the top of the page, under "An Android app that makes you earn your screen time by going on walks.", says "Install it" and goes to it, because on a phone the screenshots are a long scroll.

It should look nice, and like the rest of the site: an official form with large stencil numbers, side by side when there is room and stacked on a phone, in light and dark.

The README already says this and stays as it is.
