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

# Ranks: tighten the rank cards, and center the virtue number on the badge (#156)

The rank cards on Ranks are too loose, and the virtue number on the current one looks wrong. The locked cards keep empty room for a laurel and a virtue number that they don't have. The virtue number floats well above the word "virtue".

**Locked ranks**
- The empty room above and below the badge and the name goes. The badge, the description and the "locked" row stand close together, as in the picture. A locked card with a one-line description is about 140 dp high, where it is 177 dp now.
- The badge and the name stay as far from the left as the current rank's. They no longer have to be as far from the top.
- The margins inside the frame and the space between cards stay as they are.

**The current rank**
- The virtue number stands close above "virtue", in the same stencil numerals and size as now.
- What is seen of the number and the word, taken together, is centered vertically on the badge, so that badge, name and number share one middle line.
- The bottom row moves up a little, as on the locked cards.

With large text, still nothing overlaps or is cut off.

How I want it:

![Ranks with the tighter cards](/Users/dan/git/walktatorship/.factory/local/runs/20261229-203628-build-feature-71485/pictures/939567dd-836f-49c1-adb1-42504f91d830.png)
![The current rank, with the virtue number centered on the badge](/Users/dan/git/walktatorship/.factory/local/runs/20261229-203628-build-feature-71485/pictures/6f792b52-2b96-4702-a9f6-d5b45bef1856.png)

How it is now:

![Ranks as it is now](/Users/dan/git/walktatorship/.factory/local/runs/20261229-203628-build-feature-71485/pictures/da82ba39-392b-4443-8453-e3e9e751ebc3.png)

I turned down plain numerals for the virtue number, and a version with smaller margins inside every card, where the Granted and Denied stamps touched the frame.
