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

# Virtue: a laurel that rewinds to the current level, in place of the explanation (#141)

The box that opens from the virtue number on Ranks explains virtue in a block of text. I want that text gone. Instead, the box shows my current badge with its laurel fully grown, and an animation that rewinds it to my current level. It is version B of a mockup.

![Now, and four moments of the animation, in light and dark](/Users/dan/git/walktatorship/.factory/local/runs/20261229-181747-build-feature-27781/pictures/d28e8018-630c-4c16-aa40-d17902fb5fe1.png)

**What goes**
- Everything from "The first leaves grow at…" or "The laurel grows again at…" down: that line, "The laurel is complete. Songs may follow.", the list of what earns virtue, and the line about this week's pledges.
- The title with the total, the three counts of what earned it, and OK stay.

**What comes**
- The pin of the rank held in its laurel, large and centered between the title and the counts.
- When the box opens, the laurel is complete, all brass, for about a second. Then it goes back through its steps in reverse, smoothly, to the current one: brass to gold veins, veins to plain green, green to outline. That takes about 1 to 2 seconds, longer the more steps there are to go back.
- Then what the next step brings glimmers twice, softly, and the laurel rests at the current level. For the first six steps that is the next pair of leaves; later it is the next pair's veins or brass. This is so that it ends on what's coming, and doesn't look like leaves being lost.
- A tap on the badge plays it again.
- With no virtue yet, it goes back to outlines only, and the first pair glimmers. A complete laurel stays complete, and nothing moves.
- With the phone's animations off, it shows the current level at once.
- A screen reader is told the current level, as on Home, and not the steps of the animation.
- With large text or on a small screen, the box still scrolls, and OK can be reached.

**Turned down**
- The rewind alone, without the glimmer.

The picture uses made-up numbers and one rank's pin. Where it and the words differ, the words count.
