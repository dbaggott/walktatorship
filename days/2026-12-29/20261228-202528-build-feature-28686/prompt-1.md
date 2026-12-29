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

# Home: tapping the badge and rank opens Ranks at my rank (#83)

When I tap the badge and rank on Home, I want to land on my rank in the Ranks tab. Today the tap does nothing.

- The badge, the rank name and a small, quiet "›" after the name are one button, easy to hit with a thumb. Home gets no taller and nothing else on it moves.
- The tap opens Ranks scrolled to my current rank, also if Ranks was last left scrolled elsewhere. Opening Ranks from the bottom bar stays as it is.
- Back returns to Home, as it does now.
- A screen reader says that it is a button that opens Ranks, and doesn't read out the "›".
- The longest name, "Distinguished Strider", still fits on one line with the "›".

The pictures use sample data.

![Home with the arrow, as I want it](/Users/dan/git/walktatorship/.factory/local/runs/20261228-202528-build-feature-28686/pictures/de2a5530-c3f1-4073-a69b-ff3f9162c219.png)

![Home now, without it](/Users/dan/git/walktatorship/.factory/local/runs/20261228-202528-build-feature-28686/pictures/dbdcc30c-a9de-4207-bce6-ffd08073ac63.png)

Turned down: no "›", because then nothing shows that the rank can be tapped.
