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