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

# Ranks: lay out the locked rank cards like the current rank card (#153)

The locked rank cards on Ranks need cleaning up. They should look more like the current rank card: now the badge and name sit in another place, and the lock and the Denied stamp are squeezed in between the name and the description.

**Locked ranks, laid out as the current rank is**
- The badge and the name stand exactly where the current rank's do, with the name centered beside the badge. The badge stays faded, with no laurel.
- The description is below them.
- The bottom row is a small lock and the word "locked", in the same typewriter lettering as "current rank" but in the lock's muted color. If the last application for that rank was denied, the Denied stamp comes after it.

**The current rank**
- Its bottom row changes order to match: "current rank" first, then the Granted stamp.

Names stay on one line on a 360 dp wide phone, also "Distinguished Strider". With large text, nothing overlaps or is cut off. A screen reader says "locked" once for each locked rank.

How I want it:

![Ranks with the new layout, light](/Users/dan/git/walktatorship/.factory/local/runs/20261229-193440-build-feature-57054/pictures/8291ee9d-82fb-462f-b78c-35480926c2c4.png)
![Ranks with the new layout, dark](/Users/dan/git/walktatorship/.factory/local/runs/20261229-193440-build-feature-57054/pictures/755f4086-d07d-4a24-9feb-58bda803d494.png)

How it is now:

![Ranks as it is now](/Users/dan/git/walktatorship/.factory/local/runs/20261229-193440-build-feature-57054/pictures/27ef6494-33cb-4a17-90f1-196c4375b74d.png)

I turned down a version with the lock on the right, where the virtue number is, and no "locked" at the bottom. In it, the long names took two lines.
