# Ranks: past badges in a row, my virtue as a large number, and its explanation on a tap (#116)

The Ranks tab should lead with who I am now: my badge, my rank and my virtue together. Ranks I have passed need less room, and the text about virtue is in the way.

From top to bottom:

1. **Past ranks**, as a row of small badges at the top, each with some sort of check mark. Only the badge shows, without a form, name or text. Tapping one shows its name and its motto. All seven fit in one row on a 360 dp wide phone. A Subject has no past ranks, so there is no row.
2. **The current rank**: badge with its laurel and name, and in that same top row my virtue as a large number, with a small "virtue" under it, so that they read as one group. The motto and what a minute walked earns stay below.
3. **Ranks to come**, as they are now.

**Virtue is explained only when asked.** All the text about it goes from the form: what earned it, when the laurel grows next and what earns more. Tapping the number opens a paper with all of that.

- It should be possible to tell that the number can be tapped.
- "Distinguished Strider" and a virtue of three digits fit beside each other on a 360 dp wide phone, and nothing is cut off or overlaps with larger text.
- A screen reader says the name of each past badge and that the rank is held, and that the virtue number opens its explanation.
- Tapping the badge or the rank on Home still leads to my current rank.

## The factory said

Ranks now starts with a row of checked badges for the ranks you've passed (tap one for its name and motto). Below it is your current rank, with your virtue as a large number and "virtue ›" under it; tapping that opens everything that used to be written about virtue. The pictures `ranks-tab.png` and `virtue-number-tapped.png` in `.git/show` show both.

I kept the "Granted" stamp and the words "current rank", moved to the bottom of your current rank's card. With very large text, the rank's name moves below the badge and number so that nothing overlaps.

It is built. It goes into `main` once it has passed the checks.



![ranks tab](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261229-133636-build-feature-3596/shown-1.png)

![virtue number tapped](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261229-133636-build-feature-3596/shown-2.png)

---

The pull request for it:

# Ranks: past badges in a row, my virtue as a large number, and its explanation on a tap (#122)

Ranks now starts with a row of checked badges for the ranks you've passed (tap one for its name and motto). Below it is your current rank, with your virtue as a large number and "virtue ›" under it; tapping that opens everything that used to be written about virtue. The pictures `ranks-tab.png` and `virtue-number-tapped.png` in `.git/show` show both.

I kept the "Granted" stamp and the words "current rank", moved to the bottom of your current rank's card. With very large text, the rank's name moves below the badge and number so that nothing overlaps.

Closes #116.

![ranks tab](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261229-133636-build-feature-3596/shown-1.png)

![virtue number tapped](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261229-133636-build-feature-3596/shown-2.png)