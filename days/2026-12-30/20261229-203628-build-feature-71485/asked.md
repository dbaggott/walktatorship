# Ranks: tighten the rank cards, and center the virtue number on the badge (#156)

The rank cards on Ranks are too loose, and the virtue number on the current one looks wrong. The locked cards keep empty room for a laurel and a virtue number that they don't have. The virtue number floats well above the word "virtue".

**Locked ranks**
- The empty room above and below the badge and the name goes. The badge, the description and the "locked" row stand close together, as in the picture. A locked card with a one-line description is about 140 dp high, where it is 177 dp now.
- The badge and the name stay as far from the left as the current rank's. They no longer have to be as far from the top.
- The margins inside the frame and the space between cards stay as they are.

**The current rank**
- The virtue number stands close above "virtue", in the same stencil numerals and size as now.
- What is seen of the number and the word, taken together, is centered vertically on the badge, so that badge, name and number share one middle line.
- The bottom row moves up a little, as on the locked cards.

With large text, still nothing overlaps or is cut off.

How I want it:

![Ranks with the tighter cards](/Users/dan/git/walktatorship/.factory/local/runs/20261229-203628-build-feature-71485/pictures/939567dd-836f-49c1-adb1-42504f91d830.png)
![The current rank, with the virtue number centered on the badge](/Users/dan/git/walktatorship/.factory/local/runs/20261229-203628-build-feature-71485/pictures/6f792b52-2b96-4702-a9f6-d5b45bef1856.png)

How it is now:

![Ranks as it is now](/Users/dan/git/walktatorship/.factory/local/runs/20261229-203628-build-feature-71485/pictures/da82ba39-392b-4443-8453-e3e9e751ebc3.png)

I turned down plain numerals for the virtue number, and a version with smaller margins inside every card, where the Granted and Denied stamps touched the frame.