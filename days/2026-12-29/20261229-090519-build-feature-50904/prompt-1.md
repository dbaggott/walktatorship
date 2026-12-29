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

# Virtue: a bigger badge on Home, with an outline of the leaves still to earn (#110)

A follow-up to https://github.com/dbaggott/walktatorship/issues/105. On my phone the badge on Home looks smaller than I expected, most of all before there are any leaves, and nothing shows until 7 virtue.

The pictures use sample data. Where they and the words differ, the words count.

## A bigger badge on Home

![Home with no virtue, with the first leaves and with the full laurel, and the steps in light and dark](/Users/dan/git/walktatorship/.factory/local/runs/20261229-090519-build-feature-50904/pictures/5d3a7bf3-76c6-4919-9479-0e4c14104dff.png)

- The pin on Home goes from 40 to 64 dp, and the laurel grows with it. Beside it stand the rank's name with its arrow, and below that the minutes, so that badge, rank and minutes are one block.
- The title "Screen time allowance" goes. It is overly verbose, and stood too far from its number. "Today's walking" keeps its title.
- To the right of the number it says "minutes" and below that "remaining", in two lines of the same width, so "remaining" is a little smaller: about 16 and 12.5 sp. With 1 it says "minute".
- The number is smaller than now, about 56 sp instead of 72, which looks better. A longer one shrinks until it fits beside the words, with four digits to about 52 sp on a 360 dp wide phone. There is still no limit on how many minutes can be collected.
- The timeline goes below the block at full width, with a label for each day where there is room. It may be a little flatter than now.
- "Distinguished Strider" and its arrow stay on one line on a 360 dp wide phone at the normal text size. Tapping the badge or the rank's name still opens Ranks at my rank.
- When apps are blocked while there are minutes, the "Blocked" stamp still lies over the faded minutes and timeline, wherever they now are. The badge and the rank aren't faded or covered.
- A screen reader says that the number is minutes of screen time remaining.
- On a 360×800 phone at the normal text size, the box with the minutes and today's walking still fits above the fold. With larger text nothing is cut off or overlaps.

## An outline of the leaves still to earn

- The leaves that haven't grown yet show as a faint outline, so that the badge has its full size from the start, the space around the pin explains itself, and every step only adds something. Each pair fills in where its outline was.
- It shows on Home and around the rank held on the Ranks tab, in light and dark. Once all six pairs have grown there is no outline left. Veins and brass that are still to come aren't hinted at.
- A screen reader says how far the laurel has grown, as now, and nothing about the outline.

## The first leaves come with the first virtue

The first pair of leaves grows at 1 virtue instead of 7. All other steps stay where they are: the second at 14, the third at 21, and so on up to the eighteenth at 126. The Ranks tab says the right number for the next step.

## The pledge card says what a short pledge earns

A pledge of 24 hours or less can earn virtue, but its card and the question before it is final only say "Gives no ration. A pledge of more than 24 hours does."

- Both say how much virtue the chosen pledge gives, if it gives any.
- Pledges give at most 2 virtue a week, by when they end. If that week's most leaves less for this one, they say what it really gives, and if nothing is left, that the week's 2 are already reached.
- A pledge too short to earn any virtue says that it gives neither.
- If blocking or counting was switched off, what is said about it no longer mentions only the ration when it was virtue that was lost.
- For pledges of more than 24 hours nothing changes.

## Turned down

- A 50 dp pin: hardly bigger than now.
- Keeping the title, above the rank, below it, right above the number, or shortened to "Allowance".
- "minutes left": "remaining" matches the length of "minutes" better.
- A cap of 999 minutes, with virtue for what is earned beyond it: walking would hardly ever reach it, and it could nudge me to use minutes up.
- A larger pin that shrinks when the first leaves come: the first good deed would feel like a step back.
- Empty space around the pin until the leaves come.
