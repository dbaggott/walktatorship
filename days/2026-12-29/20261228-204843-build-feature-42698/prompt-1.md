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

# Rations: the sacrifice card gets a dial, and shows the time left (#87)

The UI for the sacrifice could use some polish. I looked at three versions of the card at the bottom of Rations and picked this one, "the dial".

The pictures use sample data. Where they and the words differ, the words count. Only this card changes.

![The new card while choosing how long](/Users/dan/git/walktatorship/.factory/local/runs/20261228-204843-build-feature-42698/pictures/0388a59b-a0d0-4765-b8e1-77966ba471bc.png)

![The new card while a sacrifice goes on](/Users/dan/git/walktatorship/.factory/local/runs/20261228-204843-build-feature-42698/pictures/d53ed8d1-5a5a-4a49-862b-3b41aa0e34cb.png)

## Choosing how long

From the top:

1. "Give up screen time for the good of the common wealth."
2. The length in large green stencil figures, such as "2 hours", between a − and a + button. The two buttons are outlined, not filled, so that the button that sacrifices is the only solid one. At the shortest and the longest length, the one that leads no further is switched off.
3. Below the length, typed: when it would end, such as "until today, 5:30 PM". It keeps up with the clock.
4. A scale with a mark for each of the 13 lengths. Those up to the chosen one are green, and the chosen one is larger. It only shows where you are: it isn't a control, and a screen reader skips it.
5. The button, which names the length: "Sacrifice 2 hours".
6. "Your 84 minutes are kept for afterwards." With no minutes, this line isn't there.

It starts at 1 hour, and the lengths to choose from are the same, as now.

## While it goes on

1. "Your sacrifice is noted".
2. The time left, large, in the same stencil: "1 h 24 min". It counts down by itself. With days left it says days and hours, such as "6 d 23 h", and in the last hour only minutes.
3. "left, until today, 5:30 PM", typed.
4. A bar that fills as the sacrifice passes.
5. "Your 84 minutes are kept for afterwards.", unless there are none.

## What stays

- What a sacrifice does, and the question before it is made, which says that it can't be taken back.
- What the card says when sacrifices can't be accepted yet.
- Home during a sacrifice, and the screen over a blocked app.
- Times with AM and PM or 24 hours, as the settings say.
- With larger text or a narrow phone, nothing is cut off or overlaps, also not with the longest length and time.

## In dark

![The new card in dark, while choosing](/Users/dan/git/walktatorship/.factory/local/runs/20261228-204843-build-feature-42698/pictures/397aff69-6a17-4474-90a3-7cca7e96a723.png)

![The new card in dark, while a sacrifice goes on](/Users/dan/git/walktatorship/.factory/local/runs/20261228-204843-build-feature-42698/pictures/66a3ac88-1dcd-4243-84ff-79273c93f549.png)

## Now

![The card now, while choosing](/Users/dan/git/walktatorship/.factory/local/runs/20261228-204843-build-feature-42698/pictures/98f13f51-0a6b-44ce-9b7b-46ea6bf0178e.png)

![The card now, while a sacrifice goes on](/Users/dan/git/walktatorship/.factory/local/runs/20261228-204843-build-feature-42698/pictures/50e59636-01c4-4fa7-8987-0255b38fff62.png)

## Turned down

- "The pledge": an official paper that is signed, and then stamped "Accepted".

  ![The pledge](/Users/dan/git/walktatorship/.factory/local/runs/20261228-204843-build-feature-42698/pictures/2c8deea7-c1e6-4666-9ef3-d1d850404651.png)
- "The table": a box to tap for each length.

  ![The table](/Users/dan/git/walktatorship/.factory/local/runs/20261228-204843-build-feature-42698/pictures/ab052a6d-15cc-49bc-8bf3-eca412647922.png)
