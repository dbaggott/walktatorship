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

# Today's walking: goals from the third day, which come into focus (#134)

I'm trying to get away from explanations. Today's walking now says "Calibrating" on each meter and has a sentence counting the days until my goals are set. I want to see goals sooner, and a goal that visibly comes into focus instead of words about it.

![Now and wanted, after 1, 3, 5 and 7 past days](/Users/dan/git/walktatorship/.factory/local/runs/20261229-162222-build-feature-71023/pictures/e4823342-3995-406b-9eee-2ec955215f45.png)

## What it should do

- A meter gets its goal from the third past day with a walk, not the seventh. How the goal is worked out stays the same, and so does looking back up to 90 days for the latest 7 when the last 28 have fewer.
- A goal from 3 to 6 days is drawn blurred, on every side, like something out of focus. It is sharper with each day, and crisp from 7. The middle stays strong, so that it is still easy to see where to walk to. Today's bar stays sharp on top.
- Each meter goes by its own days. If steps have fewer days than the minutes, their goal is blurrier or not there yet, and nothing is said about it.
- With a blurred goal, everything else is as with a crisp one: the "Goal 22–26" text, "Goal met", the line below, "Exemplary" and virtue. A goal that is shown and met always counts.
- Before the third day, a small "Calibrating" stands beside the title, until the minutes have a goal. The meters are in their usual colors, without a goal and without the word on the bar. The bar must not look full just because today is the best day so far, so leave room past it.
- The sentences about how many more days it takes are gone.
- A screen reader still says when a meter has no goal yet, and that a blurred goal is still settling, without a number of days.

![The blur after 3, 4, 5, 6 and 7 past days, light and dark](/Users/dan/git/walktatorship/.factory/local/runs/20261229-162222-build-feature-71023/pictures/5d2d4655-5aa6-4140-90ea-6f1a434c1a6c.png)

The pictures use made-up data. Where they and the words differ, the words count.

## Why three days

In a simulation of walkers whose days vary a fair amount, the start of the goal is typically 20% off after 3 days, 14% after 7 and 7% after 28. After 1 day it is 30% off, and is only "beat yesterday". So 7 isn't where it becomes right, and the blur is honest about the rest.

## What I turned down

- Seven small bars beside the title that fill up: they can be counted, and need learning.
- A "Calibrating" stamp that gets darker: the progress is hard to see from day to day.
- Other blurs: a solid middle with fading sides, which makes the goal look wider than it is, and bands that close in, which are busier.
