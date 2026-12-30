Get this pull request ready: repair what it was sent back for, or do what the person asks. Keep what it is for.
If a person only says that it is fine as it is, or accepts everything that was found, change nothing and begin your answer with "Go on".
If `docs/style-guide/STYLE_RULES.md` exists, follow it on every UI change.

**Not ready yet**, says review-changes: A pledge can move the pin above the rank and push Home down



A pledge can move the pin above the rank and push Home down

For the rank Distinguished Strider, starting a pledge switches the top card on Home from 'pin beside the rank' to 'pin above the rank'. The cause is that `Standing` in Home.kt now subtracts the icon's width before deciding whether the longest word of the name fits beside the pin. Test renders showed it in two cases: a 320 dp wide screen at normal text size (the timeline moves from y=341 to y=416, about 75 dp down), and a 360 dp wide screen at 1.3x text (from y=387 to y=455). The layout switches back when the pledge ends. The request says the icon takes no room of its own and nothing below moves down. The builder's note only mentions a long name taking two lines and moving things 'a little', not this. To see it, set the rank to Distinguished Strider at either size and compare Home before and after making a pledge.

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

What was asked for:

# Home: an icon for a pledge, in place of the "Pledged" line (#135)

While a pledge is going on, Home says so in a line of text: "Pledged: 25 min may still be used before 3:00 PM." I want an icon there instead of the text: a raised hand in a ring that shows the hour the way the bar on the pledge card does. It is version C3, at the right of the picture. "Now" is at the left.

![Now, and the three versions side by side, in light and dark](/Users/dan/git/walktatorship/.factory/local/runs/20261229-164159-revise-pr-4672/pictures/9f4e25a9-4b9c-43ae-8aea-039ac82b8bfd.png)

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

## The factory said

While a pledge is going on, Home now shows the raised hand in its ring instead of the "Pledged" line. A tap on it opens the pledge under the Commonwealth, and the pledge card has the same icon in its corner. The tests pass, and I made pictures of Home, the pledge card and a narrow phone from test renders; I didn't try it on a real phone.

- **The ring:** to make the three parts easy to tell apart, what you may still use is a thin grey line, while the used and pledged parts are thick. Your mockup had all three the same width.
- **Narrow phones:** the two longest rank names, Public Pacesetter and Distinguished Strider, can take two lines beside the icon, which moves what's below down a little. You asked for nothing to move, so this one is for you to decide. On a wider phone like the one in your mockup, Distinguished Strider fits on one line.

1. Long names on narrow phones: On narrow phones, Public Pacesetter and Distinguished Strider don't fit on one line beside the icon. The name takes two lines during a pledge, and what's below moves down a little.

It is built. It goes into `main` once it has passed the checks.



![home light and dark](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-30/20261229-162351-build-feature-75686/shown-1.png)

![narrow phone long name](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-30/20261229-162351-build-feature-75686/shown-2.png)

![pledge card](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-30/20261229-162351-build-feature-75686/shown-3.png)

---

The pull request for it:

# Home: an icon for a pledge, in place of the "Pledged" line (#138)

While a pledge is going on, Home now shows the raised hand in its ring instead of the "Pledged" line. A tap on it opens the pledge under the Commonwealth, and the pledge card has the same icon in its corner. The tests pass, and I made pictures of Home, the pledge card and a narrow phone from test renders; I didn't try it on a real phone.

- **The ring:** to make the three parts easy to tell apart, what you may still use is a thin grey line, while the used and pledged parts are thick. Your mockup had all three the same width.
- **Narrow phones:** the two longest rank names, Public Pacesetter and Distinguished Strider, can take two lines beside the icon, which moves what's below down a little. You asked for nothing to move, so this one is for you to decide. On a wider phone like the one in your mockup, Distinguished Strider fits on one line.

1. Long names on narrow phones: On narrow phones, Public Pacesetter and Distinguished Strider don't fit on one line beside the icon. The name takes two lines during a pledge, and what's below moves down a little.

Closes #135.

![home light and dark](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-30/20261229-162351-build-feature-75686/shown-1.png)

![narrow phone long name](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-30/20261229-162351-build-feature-75686/shown-2.png)

![pledge card](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-30/20261229-162351-build-feature-75686/shown-3.png)

## The factory said

**Not ready yet**, says review-changes: A pledge can move the pin above the rank and push Home down
