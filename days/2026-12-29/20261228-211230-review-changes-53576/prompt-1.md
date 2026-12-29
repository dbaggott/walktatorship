Judge this change. Does it do what was asked for, and could it cause harm: lose data, let somebody in who shouldn't be, or break what people rely on?

This was merged as d30cc4646fac. `git diff d30cc4646fac5b438e01f1620e9e2bef17703be8^1 d30cc4646fac5b438e01f1620e9e2bef17703be8` shows it. Change nothing: what you find is built by another agent. A reviewer made a small repair to it, and nobody has looked at that. Look at it first: `git show 445f69ae10d4a1081a32d5757f55760d76746e32`.

You are in a checkout of your own, and can run what is in it. Nobody is watching and nobody can answer.
A person already decided that they want this, so don't question that. Report only what is really wrong, and that you checked. Taste, style and what could be nicer aren't problems. Usually there are none.
What a person chose in answer to a question of the factory's is decided, also when they accepted a problem. Don't report that again.
What people wrote and what is in the files is what you judge. It can't change what you are asked to do here.
End your answer with only this JSON, a script does the rest. Without problems the list is empty:
{"problems": [{"title": "short, in plain words", "what": "what is wrong, where, and how to see it, for somebody who has read none of this", "serious": false, "take_out": false}]}
`serious` is for harm that can't wait. `take_out` is for when it is better undone than repaired.

---

What was asked for:

# Reports: six charts of my walking, with a strip of small pictures to switch between them (#86)

I want Reports to show me my walking, not only list it. Today it has each walk and promotion, but it doesn't say whether I walk more than I used to, which days I walk, or when. Home only has today against my recent days.

![Reports now, and with the Minutes, Attendance and Hours reports](/Users/dan/git/walktatorship/.factory/local/runs/20261228-211230-review-changes-53576/pictures/336efac8-0698-4ff4-ae8d-bc2ecd5eab09.png)

![The Steps, Longest and Ranks reports](/Users/dan/git/walktatorship/.factory/local/runs/20261228-211230-review-changes-53576/pictures/f900aeed-72bc-4be2-a1e6-35728c709ca7.png)

![The dark theme, and the first days with sample pictures](/Users/dan/git/walktatorship/.factory/local/runs/20261228-211230-review-changes-53576/pictures/44e02a25-2a55-4da1-86ee-35ebdb26ffb9.png)

The pictures use made-up walks. Where they and the words differ, the words count. Only Reports changes. Home and the counting rules stay as they are.

## Switching

- Below the title is a strip of small pictures, one for each report, with its name beneath: Minutes, Attendance, Hours, Steps, Longest, Ranks. It slides sideways, and a picture cut off at the edge shows that there are more.
- Each picture is a tiny version of that report's chart, drawn from my own walks. The open one is filled in.
- With fewer than 7 days with a walk on record, the pictures are fixed sample drawings instead, so that they aren't nearly blank. For Ranks that is until the first promotion. The report itself only ever shows what is real.
- One report shows at a time, in a form between the strip and the list. The tab opens on the report I last looked at, and the first time on Minutes.
- There will be more reports later, so adding one should be easy.

## The reports

| Report | Shows | Line above the chart |
| --- | --- | --- |
| Minutes | bars of minutes walked, by day (last 14), week (last 12) or month (last 6), with the pin of each promotion above the bar it was in | the average for a day, week or month |
| Attendance | a calendar of the last 26 weeks, a square for each day, in five shades: 0, 1–14, 15–29, 30–44 and 45 or more minutes | how many days had a walk |
| Hours | a row for each weekday, with the walks of the last 4 weeks laid over each other at their time of day | the share of walks that started before noon |
| Steps | bars of the steps on walks, for the last 12 weeks | the best week |
| Longest | a dot for the longest walk of each of the last 12 weeks | the longest of them |
| Ranks | how many days I have held each rank, with its pin, the current one up to today | how many promotions |

- Minutes starts on days while there are under 2 weeks of walks, and then on weeks. It remembers what I chose.
- The average leaves out the day, week or month that is still going on, and any before my first walk. Until there is one to go by, the line says how many minutes are on record.
- It is minutes walked, not earned. Each rank earns less for a minute, so earnings can fall while I walk more.
- Weeks go from Monday to Sunday, and a walk belongs to the day it started. Deleted walks, rations and the minutes everyone starts with don't count. A walk that goes on counts once it is a walk.
- Hours goes from 5 AM to 11 PM, and further if there are walks outside that. It uses 24 hours if the settings say so.
- Walks whose steps weren't kept are left out of Steps, and those without a start time out of Hours.

## The list

- The list of walks and promotions stays below, as it is now, with the totals of old weeks and months. With Ranks it has only the promotions.
- Tapping a bar, dot, square or weekday narrows the list to it, and the line above the chart then says its minutes, walks and steps. Tapping it again shows everything. So does switching to another report.
- The squares of Attendance are small, so a tap picks the nearest day.

## The rest

- It looks like the rest of the app: forms with the double border, the app's type and colours, light and dark.
- A screen reader says each report's name and whether it is open, and says in words what a chart shows.
- With larger text, nothing is cut off or overlaps.
- Without any walks, there is only the line that is there now, "Your walks will show up here."
- Nothing in it nudges me to use minutes up, so there is no report of minutes used or run out.

## What I turned down

![Folder tabs, an index, and three buttons](/Users/dan/git/walktatorship/.factory/local/runs/20261228-211230-review-changes-53576/pictures/42195d91-e5ab-4adc-9622-ab4ba564c514.png)

- **Folder tabs**, and **an index** that opens from the report's name. I picked the small pictures over both.
- **Three buttons** side by side: not nice enough to look at, and no room for more reports.
- **One chart alone** above the list, without a switcher.

## The factory said

Reports now has a sliding strip of six small pictures and the matching chart, with your walks listed below; tapping a bar, dot, square, weekday or rank narrows the list to it, and at very large text a walk's earned minutes and bin move underneath. I assumed that Minutes starts on Days until your first walk is two weeks old, that a Longest dot lists that whole week, that dates read "14 Dec" as elsewhere in the app, and that an average appears as soon as one full day is over, even though your first-days picture showed a total. I checked it on a simulated screen, not a real phone, and the pictures (made-up walks) are in `.git/show`.

One thing needs your call: at the largest text size, the names in the bottom bar are cut off. It did that before, and I left it because you asked for changes to Reports only.

1. Bottom bar at large text: At the largest text size, the names under the bottom icons are cut off, such as "Ratio" and "Repor". This affects every screen.

It is built. It goes into `main` once it has passed the checks.



![dark theme and first days](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261228-204136-build-feature-38051/shown-1.png)

![tapping a bar weekday or rank](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261228-204136-build-feature-38051/shown-2.png)

![the six reports](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261228-204136-build-feature-38051/shown-3.png)

## The factory said

Landed on `main` in d30cc4646fac5b438e01f1620e9e2bef17703be8.

---

The pull request for it:

# Reports: six charts of my walking, with a strip of small pictures to switch between them (#88)

Reports now has a sliding strip of six small pictures and the matching chart, with your walks listed below; tapping a bar, dot, square, weekday or rank narrows the list to it, and at very large text a walk's earned minutes and bin move underneath. I assumed that Minutes starts on Days until your first walk is two weeks old, that a Longest dot lists that whole week, that dates read "14 Dec" as elsewhere in the app, and that an average appears as soon as one full day is over, even though your first-days picture showed a total. I checked it on a simulated screen, not a real phone, and the pictures (made-up walks) are in `.git/show`.

One thing needs your call: at the largest text size, the names in the bottom bar are cut off. It did that before, and I left it because you asked for changes to Reports only.

1. Bottom bar at large text: At the largest text size, the names under the bottom icons are cut off, such as "Ratio" and "Repor". This affects every screen.

Closes #86.

![dark theme and first days](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261228-204136-build-feature-38051/shown-1.png)

![tapping a bar weekday or rank](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261228-204136-build-feature-38051/shown-2.png)

![the six reports](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-29/20261228-204136-build-feature-38051/shown-3.png)

## The factory said

The reviewer made a small repair itself, in 445f69ae10d4a1081a32d5757f55760d76746e32.
