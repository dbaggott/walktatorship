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

# Rations: explain the Commonwealth, and put it above Challenges (#115)

I showed the common wealth to someone and they didn't understand it. The text never says what a pledge does, and "20 min free of every hour" can be read as 20 minutes of free use, when it means 20 minutes without apps.

## The words

- The heading "The common wealth" becomes "The Commonwealth". It is written "the Commonwealth" everywhere else too.
- The text above the dials becomes:
  > Give up part of every hour for the good of the Commonwealth. Pledge 20 minutes, and you can use apps for up to 40 minutes of each hour. After that they are blocked until the next hour begins.
- Its numbers follow the dial: with 15 chosen, it says 15 and 45.
- With 60 chosen, what follows the first sentence is instead: "Apps are blocked until the pledge ends."
- Below the minutes on the dial, "free of every hour" becomes "without apps, every hour".
- What a screen reader calls the buttons of that dial ("Fewer free minutes", "More free minutes") has the same double meaning, so it changes to match.
- The dials and their buttons don't move as the numbers in the text change.
- What a pledge does and gives stays as it is, and so does the text on what the chosen pledge gives.

## The order

On the Rations tab, the Commonwealth goes above Challenges, so Challenges are last.
