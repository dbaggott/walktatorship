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

# Home: one box for the allowance and today's walking, all above the fold (#76)

I want my allowance and today's walking to fit on Home without scrolling. The first box has a lot of whitespace, so combine it with the goals box.

The pictures use sample data. Where they and the words differ, the words count. Only Home changes.

![The new Home with the longest rank name](/Users/dan/git/walktatorship/.factory/local/runs/20261228-192400-build-feature-10036/pictures/bf075c9d-32a7-470d-9905-ee1be687577d.png)

![The same with a four-digit balance](/Users/dan/git/walktatorship/.factory/local/runs/20261228-192400-build-feature-10036/pictures/cece4875-37b3-4c59-bbe7-62e7041d8c90.png)

![Home now, at the same phone size](/Users/dan/git/walktatorship/.factory/local/runs/20261228-192400-build-feature-10036/pictures/c8d1906d-7ae3-43e1-8c8c-9203749b8d42.png)

## The combined box

One box takes the place of "Screen time allowance" and "Today's walking". From the top:

1. The title "Screen time allowance".
2. The rank on a line of its own at full width: a small pin, then the name. "Distinguished Strider", the longest, fits on one line.
3. The minutes in large figures with "minutes" below them at the left, and the chart beside them at the right, about half the box's width. A four-digit balance shrinks to fit, as it does now.
4. A double rule.
5. "Today's walking" with its three meters at full width, each with its goal and the dots for past days, and the line of text below. The meters are only a little tighter than now.

The key (Today, Goal, A past day) goes.

On a 360×800 phone at the normal text size, the whole box is above the fold, with the top of the next box showing. The pictures leave out the phone's status bar.

## What stays

- The "Exemplary" stamp, the first days before there is a goal, the line about a sacrifice, the dark theme, and what a screen reader says.
- Warnings, such as the one for screen time not being counted, stay above the box. The result of an application, which is between the two boxes now, goes below the combined one.
- With larger text nothing is cut off or overlaps. The box may then grow past the fold.

## Turned down

- Everything smaller in one box, with the chart at full width.
- The three goals side by side in small columns, which loses the dots for past days.
- The rank beside the chart: long names break over two lines and crowd the minutes.
- A chart that is taller for short ranks and pushed down by long ones: it gains little, and the chart would shrink on promotion.
