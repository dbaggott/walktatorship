# Home: more space between the badge and the rank and minutes (#114)

On Home, the rank's name and the minutes are a little too close to the badge. The space to the right of the badge should be close to the space on its left, between it and the edge of the box.

- Judge it by the full laurel or its outline, not only the pin. By the code, about 13 dp is free to the left of the leaves now, and about 4 dp to the right.
- "Distinguished Strider" and its arrow still stay on one line on a 360 dp wide phone at the normal text size, and the minutes still fit beside their words.
- The badge keeps its size. This only adjusts the spacing from https://github.com/dbaggott/walktatorship/issues/110.

## The factory said

On Home, the rank and minutes now sit further from the badge, with about the same space on both sides of its leaves. The badge stays the same size but moves very slightly toward the left edge of the box, so that "Distinguished Strider" and its arrow (now a touch closer together) still fit on one line. With four-digit minutes, the number may look a tiny bit smaller.

I checked this on a simulated 360 dp phone, not a real one, and "Distinguished Strider" has very little room to spare. The before-and-after picture is `.git/show/home-badge-spacing-before-after.png`.

It is built. It goes into `main` once it has passed the checks.



![home badge spacing before after](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261229-132603-build-feature-73403/shown-1.png)

---

The pull request for it:

# Home: more space between the badge and the rank and minutes (#119)

On Home, the rank and minutes now sit further from the badge, with about the same space on both sides of its leaves. The badge stays the same size but moves very slightly toward the left edge of the box, so that "Distinguished Strider" and its arrow (now a touch closer together) still fit on one line. With four-digit minutes, the number may look a tiny bit smaller.

I checked this on a simulated 360 dp phone, not a real one, and "Distinguished Strider" has very little room to spare. The before-and-after picture is `.git/show/home-badge-spacing-before-after.png`.

Closes #114.

![home badge spacing before after](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261229-132603-build-feature-73403/shown-1.png)