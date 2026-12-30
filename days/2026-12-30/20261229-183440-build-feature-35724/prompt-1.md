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

# Ranks: remove what each rank earns and needs, and improve the descriptions (#145)

I'm trying to get away from explanations. On Ranks, each rank should have only its description, and that should be worth reading.

**What goes, for the current rank and those to come**
- "A minute walked earns 4 min, which last 3 days."
- "Needs, within 7 days: 5 walks, one of them 30+ minutes, and 130 minutes of walking."
- "The last rank. It opens the challenges.", on Hero of the People. Rations already says it.

Nothing takes their place. The application on Home still says what the next rank needs, and the affidavit what a minute will earn. What a rank earns and needs doesn't change.

**New descriptions, also where a tap on a passed badge shows them**
- Resident: "Has left the house. Has also returned."
- Citizen: "Papers in order. Shoes slightly worn." The old one mentions rations, which is confusing, as rations are a real thing in the app.
- Public Pacesetter: "Sets the pace. Others have been told to keep up."
- Distinguished Strider: "Walks further for less. Has not complained."

**These stay**
- Subject: "Has barely moved. Remains under observation."
- Good Neighbor: "Seen outside. Noted with approval."
- Model Citizen: "Posture suitable for posters."
- Hero of the People: "Songs are being written."
