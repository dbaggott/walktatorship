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

# Ranks: past badges in a row, my virtue as a large number, and its explanation on a tap (#116)

The Ranks tab should lead with who I am now: my badge, my rank and my virtue together. Ranks I have passed need less room, and the text about virtue is in the way.

From top to bottom:

1. **Past ranks**, as a row of small badges at the top, each with some sort of check mark. Only the badge shows, without a form, name or text. Tapping one shows its name and its motto. All seven fit in one row on a 360 dp wide phone. A Subject has no past ranks, so there is no row.
2. **The current rank**: badge with its laurel and name, and in that same top row my virtue as a large number, with a small "virtue" under it, so that they read as one group. The motto and what a minute walked earns stay below.
3. **Ranks to come**, as they are now.

**Virtue is explained only when asked.** All the text about it goes from the form: what earned it, when the laurel grows next and what earns more. Tapping the number opens a paper with all of that.

- It should be possible to tell that the number can be tapped.
- "Distinguished Strider" and a virtue of three digits fit beside each other on a 360 dp wide phone, and nothing is cut off or overlaps with larger text.
- A screen reader says the name of each past badge and that the rank is held, and that the virtue number opens its explanation.
- Tapping the badge or the rank on Home still leads to my current rank.
