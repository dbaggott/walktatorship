Build what this asks for.
If `docs/style-guide/STYLE_RULES.md` exists, follow it on every UI change.

You are in a checkout of your own. Nobody is watching and nobody can answer, so decide for yourself, and don't ask.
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

# Show my minutes building up and sliding away (#6)

I want to see at a glance how my minutes are doing. As I walk, minutes build up where I can see them, and over time they slide out to the left. The number and the "run out next" line are right, but I have to read them, and they don't show how my walks add up or what I'm about to lose.

![the minutes display: a meter, and below it a timeline of walks](/Users/dan/git/walktatorship/.factory/local/runs/20261227-142240-build-feature-53092/pictures/52077d5c-905a-484c-8663-63fba5667ed6.png)

This is a rough sketch with made-up walks. What it shows matters, not its exact look. It goes under the number and the "run out next" line, above the buttons.

**The meter** shows how many minutes I can use now. It's full at 2 hours, always, so a longer bar always means more time. With more than 2 hours it stays full, and the number says the rest.

**The timeline** has a bar for each walk, as high as the minutes it earned.

- A new walk comes in at the right, at "now". Bars slide left as time passes, also while the app is open.
- A line near the left edge is where minutes run out. A bar reaches it at the moment its minutes run out. That also holds for walks I added before I changed the 48, so a bar's place comes from how long it has left.
- The timeline goes a little past the line, about 6 hours when the window is 48. There I see walks that just ran out, in grey, with what I lost by not using it.
- Used minutes turn hollow, so what is still filled on the live bars adds up to the number at the top.
- In its last 6 hours, a bar turns orange, as a nudge to use it.
- With no walks yet, it's clear that this is where they will appear.

Adding a walk and using minutes should visibly change the display right away. The list of walks stays as it is, below.

I also looked at a graph of how my minutes will drop over the next 48 hours, and at a single strip that was meter and walks in one. I chose this one because it shows both the walking I did and what became of it. A meter that is full at whatever I earned in the last 48 hours was no good either: one 5-minute walk would fill it.

A later version will detect walks, and the bar at the right should then grow while I walk. That isn't part of this.
