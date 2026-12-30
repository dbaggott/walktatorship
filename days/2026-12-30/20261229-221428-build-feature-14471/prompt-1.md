This project has its own copy of the factory that builds it, in `.factory`, and its skills in `.agents/skills`. A newer version of the factory was merged into it. That is in your checkout, not committed yet. The files listed below need you, each for the reason beside it.

Where both changed the same lines, git's marks show three versions: first the project's, then the one it started from, then the newer one. Keep what both sides meant to do, and take the marks out. If the newer version now does by itself what the project had added, drop the project's. Leave everything else as it was merged. Then commit all of it.

If both can't be kept in even one of them, undo what you changed, commit nothing, and say what a person has to choose between.

The files:

- `.factory/core/dashboard.py`: both changed the same lines
- `.factory/core/records.py`: both changed the same lines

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

# Bring in factory commit 971434558433, which is not a release (#162)

Bring the factory in `.factory` up to commit 971434558433, which is not a release, which is commit 9714345584332e35de4d3eb9a259d0ce54284f86 of https://github.com/dpeckham/factory, and keep what this project changed in it.

    What is new:
    - Load the dashboard much faster
