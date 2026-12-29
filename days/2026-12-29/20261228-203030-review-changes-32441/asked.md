# Home: tapping the badge and rank opens Ranks at my rank (#83)

When I tap the badge and rank on Home, I want to land on my rank in the Ranks tab. Today the tap does nothing.

- The badge, the rank name and a small, quiet "›" after the name are one button, easy to hit with a thumb. Home gets no taller and nothing else on it moves.
- The tap opens Ranks scrolled to my current rank, also if Ranks was last left scrolled elsewhere. Opening Ranks from the bottom bar stays as it is.
- Back returns to Home, as it does now.
- A screen reader says that it is a button that opens Ranks, and doesn't read out the "›".
- The longest name, "Distinguished Strider", still fits on one line with the "›".

The pictures use sample data.

![Home with the arrow, as I want it](/Users/dan/git/walktatorship/.factory/local/runs/20261228-203030-review-changes-32441/pictures/de2a5530-c3f1-4073-a69b-ff3f9162c219.png)

![Home now, without it](/Users/dan/git/walktatorship/.factory/local/runs/20261228-203030-review-changes-32441/pictures/dbdcc30c-a9de-4207-bce6-ffd08073ac63.png)

Turned down: no "›", because then nothing shows that the rank can be tapped.

## The factory said

Tapping your badge and rank on Home now opens Ranks with your rank at the top, so the "Ranks" heading is scrolled out of view (except for Subject), and the last ranks sit a bit lower because the list ends there. Home matches your picture, "Distinguished Strider" fits on one line at normal text size (very large text puts it on two, with the "›" still beside it), and Back returns to Home.

I checked this with automated tests and simulated screens, not on a real phone or with a real screen reader; the pictures in `.git/show` show the longest name on Home and where the tap lands for a Model Citizen.

It is built. It goes into `main` once it has passed the checks.



![home longest rank name](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261228-202528-build-feature-28686/shown-1.png)

![ranks after tapping model citizen](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261228-202528-build-feature-28686/shown-2.png)

---

The pull request for it:

# Home: tapping the badge and rank opens Ranks at my rank (#84)

Tapping your badge and rank on Home now opens Ranks with your rank at the top, so the "Ranks" heading is scrolled out of view (except for Subject), and the last ranks sit a bit lower because the list ends there. Home matches your picture, "Distinguished Strider" fits on one line at normal text size (very large text puts it on two, with the "›" still beside it), and Back returns to Home.

I checked this with automated tests and simulated screens, not on a real phone or with a real screen reader; the pictures in `.git/show` show the longest name on Home and where the tap lands for a Model Citizen.

Closes #83.

![home longest rank name](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261228-202528-build-feature-28686/shown-1.png)

![ranks after tapping model citizen](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261228-202528-build-feature-28686/shown-2.png)