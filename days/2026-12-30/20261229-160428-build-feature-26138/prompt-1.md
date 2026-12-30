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

# Pledges: show the hour as one bar with the pledged part striped, and start hours on the clock (#131)

Pledges on the Commonwealth card should be understood at a glance. Today the card doesn't say what was pledged, and its bar shows how much of the whole pledge has passed, though it sits right under this hour's minutes. The aim is "super intuitive and immediately understandable".

## The hour bar

One bar stands for a whole hour. The pledged minutes are a striped zone at its right end.

**Choosing a pledge**

![Choosing a pledge: now, and new with 20, 45 and 60 minutes](/Users/dan/git/walktatorship/.factory/local/runs/20261229-160428-build-feature-26138/pictures/a32e0940-6911-43fb-a815-8b04c00f2f08.png)

- The opening text becomes: "The Commonwealth asks you to stay off your apps for part of every hour." The bar replaces the rest of the explanation.
- Under the bar: "40 for apps" on the left, "20 pledged" on the right. The stripes grow and shrink with + and −. At 60 they fill the bar, and the left says "No apps".
- The dials, what the pledge gives, the button and the question after it stay.

**Once it is made**

![Three versions with 12, 35 and 40 minutes used; D, in the middle, was chosen](/Users/dan/git/walktatorship/.factory/local/runs/20261229-160428-build-feature-26138/pictures/1cc05be0-13e5-4526-aadd-47c24debf856.png)

Version D, in the middle column, was chosen.

- Large: "28 min left", and under it "this hour". Use fills the bar from the left toward the stripes, with "12 used" and "20 pledged" beneath.
- When the limit is reached: "40 min used" and "Apps open at 3:00 PM".
- Small, at the bottom: when the pledge ends. The bar for the whole pledge goes.
- If fewer minutes are left in the balance than in the hour, the large number is the balance, as now, and the card says that this is why.
- What the card says now about rewards, and about a pledge that was broken, stays.
- A 60-minute pledge keeps its countdown.

## Hours start on the clock

A pledge's hours start at the top of the hour, so that "this hour" means what everyone expects.

- Made at 2:10, the limit applies at once, with the full 40 minutes until 3:00. The length that was chosen counts from 3:00, so 2 days end at 3:00.
- Only the length that was chosen earns rations or virtue, not the part hour before it. The formulas stay as they are.
- A 60-minute pledge still starts and ends to the minute it was made.
- A pledge already going on when the app updates keeps its hours and its end.

## Turned down

- Two sentences and no gauge: it has to be read every time.
- A bar from 0 to 40: the pledge is about 20 and the gauge about 40, which confused.
- A round gauge: taller, and easily read as a clock.
- Pledging "at most 40 minutes an hour": one number, but no longer something given up.
