# Ranks: lay out the locked rank cards like the current rank card (#153)

The locked rank cards on Ranks need cleaning up. They should look more like the current rank card: now the badge and name sit in another place, and the lock and the Denied stamp are squeezed in between the name and the description.

**Locked ranks, laid out as the current rank is**
- The badge and the name stand exactly where the current rank's do, with the name centered beside the badge. The badge stays faded, with no laurel.
- The description is below them.
- The bottom row is a small lock and the word "locked", in the same typewriter lettering as "current rank" but in the lock's muted color. If the last application for that rank was denied, the Denied stamp comes after it.

**The current rank**
- Its bottom row changes order to match: "current rank" first, then the Granted stamp.

Names stay on one line on a 360 dp wide phone, also "Distinguished Strider". With large text, nothing overlaps or is cut off. A screen reader says "locked" once for each locked rank.

How I want it:

![Ranks with the new layout, light](/Users/dan/git/walktatorship/.factory/local/runs/20261229-193440-build-feature-57054/pictures/8291ee9d-82fb-462f-b78c-35480926c2c4.png)
![Ranks with the new layout, dark](/Users/dan/git/walktatorship/.factory/local/runs/20261229-193440-build-feature-57054/pictures/755f4086-d07d-4a24-9feb-58bda803d494.png)

How it is now:

![Ranks as it is now](/Users/dan/git/walktatorship/.factory/local/runs/20261229-193440-build-feature-57054/pictures/27ef6494-33cb-4a17-90f1-196c4375b74d.png)

I turned down a version with the lock on the right, where the virtue number is, and no "locked" at the bottom. In it, the long names took two lines.