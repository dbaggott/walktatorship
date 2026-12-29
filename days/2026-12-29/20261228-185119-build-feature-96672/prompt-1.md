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

# Home shows today's walking: three meters with goals from my past days (#71)

I want the home tab to be more informative and motivational: at a glance, how today's walking compares with what I usually do, and a goal that comes from my own past days.

![Home now, home with the meters, and the meters on a big day in the dark theme](/Users/dan/git/walktatorship/.factory/local/runs/20261228-185119-build-feature-96672/pictures/eac4c144-c35e-43f2-b356-30a5248e2009.png)

The pictures use sample data. Where they and the words differ, the words count. Only Home changes. Reports and the counting rules stay as they are.

## The card

A new card, "Today's walking", on Home between the screen time allowance and what comes next (the application for the next rank, or the challenges). It has three meters:

1. Minutes walked
2. Steps on walks
3. Longest walk, in minutes walked

Each has its name, today's number, and a bar with the goal as a marked zone on it. Under the bar is a dot for each past day that the goal is worked out from. Beside the number it says "Goal 25–31" until the goal is reached, then "Goal met", and "Beyond goal" above the zone. A small key says what the bar, the zone and the dots are.

- Today is the calendar day, from midnight. A walk belongs to the day it started. Deleted walks don't count.
- The numbers go up while a walk goes on, once it counts as a walk.
- The scale ends a bit past the goal, so that one huge day doesn't squash the rest. A past day beyond it is a small arrow at the end, and a bar that goes beyond it is full.
- One line at the bottom goes by the minutes walked: nothing yet today, how many more minutes reach the goal, goal met, or beyond it. It is in the voice of the Walktatorship, as in the pictures.
- When all three goals are met, the card has the stamp "Exemplary".
- A screen reader says each meter's number, its goal and whether it is met.
- It is only about walking. Nothing on it nudges me to use minutes up.

## The goal

"A goal that is a range based on historical data", over "a rolling window, no averages so outliers don't skew".

- Each meter has its own, from the walking days in the last 28 days, not counting today. Days without a walk are left out, so that rest days don't shrink the goal.
- It starts at the middle day (the median) and ends where the best quarter of days begins (the 75th percentile). In the sample that is 25 to 31 minutes, and a day of 164 minutes barely moves it.
- Minutes are rounded to whole ones, steps to hundreds.
- If the days are nearly all the same, the zone still has a width that is easy to see.

## With few days to go by

- With fewer than 7 walking days in the last 28, it looks further back, up to 90 days, until it has the latest 7.
- With still fewer than 7, there is no goal yet. The bars and dots still show, with the scale up to the best day so far, today included, and a line such as "3 of 7 days on record. Your goal will be set in due course." There is no "Exemplary" stamp then.
- Days with a walk whose steps weren't kept are left out for the steps only, so steps can get a goal later than the other two.

## What I turned down

![A, dials, and C, two weeks of columns](/Users/dan/git/walktatorship/.factory/local/runs/20261228-185119-build-feature-96672/pictures/205d072f-1b32-4090-8c89-feec66861baf.png)

- **A**, dials, and **C**, columns for the last two weeks. I picked B, the bars with my past days.
- **The last 24 hours** instead of today: the meter could go down after I walked more, because yesterday's walk drops out.
- **All steps of the day**: the app only keeps the steps of walks for longer than a day, so the meter is for those.
