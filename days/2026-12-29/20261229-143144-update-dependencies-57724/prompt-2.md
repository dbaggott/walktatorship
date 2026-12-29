Bring what this product depends on up to date: the newest stable versions, major ones too. Leave out versions that are less than a week old, unless they repair a vulnerability.
Take them one at a time, or together where they belong together. Read what changed, update, and run the checks named below. Commit each one that works by itself. A small change to the product that a new version asks for is part of the job. Never loosen or take out a test to make one pass.
If one breaks the product and a small change doesn't repair it, put everything about it back as it was, and go on with the next.
At the very end of your answer, after all else, write this for each one that you put back. A script makes an issue of it for a person, who has seen none of this:

## Couldn't update NAME from OLD to NEW

What breaks, and how to see it. Why, as far as you know. Then the JSON with what a person can choose between.

You did this, but it isn't ready to land. Fix what is wrong with it:

This work may only change some files. Take these out:

.github/workflows/ci.yml
.github/workflows/release.yml
mise.toml

You look after one thing in this project, and come back regularly. Repair what is worth repairing now. Changing nothing is a good answer.
Begin your answer with one short line that says what you did.
If something needs a decision or an action only a person can take, or you couldn't do a part of your job, write a line that starts with "Needs a person:" and says what and why, and then the JSON for it. Nobody hears of it otherwise.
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

What was asked for:

You are in a checkout of `main`. This is the first time you look at it.

The checks: `mise exec -- ./gradlew assembleDebug testDebugUnitTest lintDebug`.

What it depends on is in:

- app/build.gradle.kts
- build.gradle.kts
- mise.toml
- settings.gradle.kts
