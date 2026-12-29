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

# Today's walking: show meters without a goal as calibrating (#127)

On Home, a meter in Today's walking that has no goal yet says "0 of 7 days", with a normal green bar. I saw it and had to ask what it meant. It really means that the app needs 7 past days with a walk before it can set a goal.

While a meter has no goal yet, make it look like G in this picture:

![Now, and mockups D, F and G, on three different days](/Users/dan/git/walktatorship/.factory/local/runs/20261229-142334-build-feature-47005/pictures/59a16e4f-5413-4647-9c86-157d2e1bff6d.png)

- The "0 of 7 days" text at the meter and the "0 of 7 days on record" line below the meters are gone.
- The bar is grey, and so is today's number. Today's part of the bar and the dots for past days stay, since I want to give people the data we have. The fill is as high as the bar.
- "Calibrating" is written on the bar, at its left, over the fill. It has to be easy to read on both greys.
- Below the meters it says once: "Your goals will be set after 7 more days with a walk." It has to say days *with a walk*, since days without one don't count.
- If Steps needs more days than the others, because a walk's steps weren't kept, it is clear how many more it needs.

The same goes for the dark theme, which isn't drawn, for larger text, and for what a screen reader says. Once a meter has its goal, it looks as it does now. How goals are worked out doesn't change.

What I turned down:

- F, with the word in the middle: the end of the fill often runs through it.
- D and E, with the word on an empty bar: they hide the data.
- A, with the word beside the number, B, with a stamp, and C, with seven boxes to tick: I liked the word in the bar better.

![Now, and mockups A, B and C](/Users/dan/git/walktatorship/.factory/local/runs/20261229-142334-build-feature-47005/pictures/77049713-3598-41c9-a34b-fbff16ebe5c6.png)

![Now, and mockups B, D and E](/Users/dan/git/walktatorship/.factory/local/runs/20261229-142334-build-feature-47005/pictures/59cf0b23-1f6a-4391-809d-4e5b33d5da7f.png)
