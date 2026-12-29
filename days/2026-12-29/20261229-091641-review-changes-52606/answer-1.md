I found no real problems. The change does what issue #110 asked for, and I saw nothing that loses data, lets anyone in, or breaks existing behaviour. I made no commits.

**What I checked**
- **Tests:** the existing unit tests pass.
- **Virtue steps:** the first leaves come at 1 virtue, the second at 14, and each later one 7 further on up to 126. The Ranks tab uses the same next-step number.
- **Short pledges:** the card and the confirmation question apply the weekly cap of 2 by the week the pledge ends, including a just-ended pledge that hasn't been settled yet. A broken pledge now mentions virtue when virtue was what was lost.
- **Home layout:** I rendered it at 360×800 with sample data: normal, blocked, and blocked at double text size. The "Blocked" stamp stays off the number, the badge and rank aren't faded, and large text doesn't overlap.
- **Above the fold:** my test setup also showed a "Walks can't be noticed" card, which pushes the box down. Allowing for that card's height, the minutes and today's walking still fit.

I didn't try it on a real phone or with a screen reader. The temporary screenshot test I added is removed, and the checkout is clean.

{"problems": []}