# Home: an icon for a pledge, in place of the "Pledged" line (#135)

While a pledge is going on, Home says so in a line of text: "Pledged: 25 min may still be used before 3:00 PM." I want an icon there instead of the text: a raised hand in a ring that shows the hour the way the bar on the pledge card does. It is version C3, at the right of the picture. "Now" is at the left.

![Now, and the three versions side by side, in light and dark](/Users/dan/git/walktatorship/.factory/local/runs/20261229-162351-build-feature-75686/pictures/9f4e25a9-4b9c-43ae-8aea-039ac82b8bfd.png)

**The ring**
- It is the card's bar bent into a circle, and stands for the 60 minutes of the hour, clockwise from the top. The minutes used fill it from the start, the pledged ones are at its end in the bar's color for them, and what may still be used is pale between the two. When the used part reaches the pledged part, apps are blocked.
- The three parts have to be easy to tell apart at this size. In the mockup they are too faint in dark mode, so give them more contrast there.

**On Home**
- The icon is in the top right corner of the first card, beside the rank, whenever a pledge is going on and the Blocked stamp isn't shown. It takes no room of its own, so nothing below moves down.
- The "Pledged" line goes away in all its forms, with nothing written in its place.
- Tapping the icon opens the Rations tab, scrolled to the Commonwealth section.
- When the hour's limit is used, the Blocked stamp shows instead of the icon, and a tap on it says why, as now.
- With 0 minutes of my own there is still no stamp, only the icon, as the large 0 already says why apps are blocked. This also takes away "Apps open at 3:00 PM", which is wrong there: with no minutes, apps stay blocked then too.

**In the Commonwealth section**
- The same icon is in the top right corner of the pledge card, the same place as on Home, so that I know what it means when I see it there. While a pledge is going on, its ring shows the same as on Home. Before one is made, it shows the minutes chosen on the dial as pledged, and none used.

**Also**
- A screen reader is told what the icon on Home shows, such as "Pledged: 25 minutes may still be used before 3:00 PM", and that a tap opens the pledge.
- With large text, the icon must not overlap the rank's name on Home or the words and numbers on the pledge card. At the normal size the longest name, Distinguished Strider, only just fits beside it. Large text wasn't tried in the mockup, and neither was the tap.

**Turned down**
- C1 and C2, a ring that drains as minutes are used: it would run against the bar on the card, which fills. C1 also has the icon above the number, which pushes the card's contents down.
- The hand alone, and a rosette (not in the picture): neither shows how much of the hour is left, so Blocked would come without a warning. A bare hand can also read as "stop", and a rosette as an award.