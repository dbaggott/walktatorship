# Home: remove the star and ration stamp icons from the timeline (#149)

On Home, the graph of minutes earned has a small star above the bar for the starting minutes, and a small ration stamp above bars that came from ration stamps. I want both icons gone, so that the graph is only bars.

- All bars look the same, wherever their minutes came from, and nothing takes the icons' place.
- Bars are no longer lifted or made shorter to leave room for icons. Bars close in time still pile up with a small gap between them, as now.
- A screen reader still says which minutes are starting minutes and how many ration stamps there are, as now.
- The star and the ration stamp stay everywhere else in the app.

## The factory said

The graph on Home is now only bars: the star over the starting minutes and the ration stamp over ration minutes are gone. Bars no longer make room for icons, so some may stand a little taller or lower than before. The screen reader wording and the icons elsewhere in the app are unchanged.

There are before and after pictures of the graph, with made-up minutes, in `.git/show`. I listed this as a change in how the app works rather than as a fix in the release notes.

It is built. It goes into `main` once it has passed the checks.



![home graph after](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-30/20261229-185625-build-feature-44984/shown-1.png)

![home graph before](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-30/20261229-185625-build-feature-44984/shown-2.png)

---

The pull request for it:

# Home: remove the star and ration stamp icons from the timeline (#151)

The graph on Home is now only bars: the star over the starting minutes and the ration stamp over ration minutes are gone. Bars no longer make room for icons, so some may stand a little taller or lower than before. The screen reader wording and the icons elsewhere in the app are unchanged.

There are before and after pictures of the graph, with made-up minutes, in `.git/show`. I listed this as a change in how the app works rather than as a fix in the release notes.

Closes #149.

![home graph after](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-30/20261229-185625-build-feature-44984/shown-1.png)

![home graph before](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-30/20261229-185625-build-feature-44984/shown-2.png)