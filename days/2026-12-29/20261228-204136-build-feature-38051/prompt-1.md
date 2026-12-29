Build what this asks for.
If `docs/style-guide/STYLE_RULES.md` exists, follow it on every UI change.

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

# Reports: six charts of my walking, with a strip of small pictures to switch between them (#86)

I want Reports to show me my walking, not only list it. Today it has each walk and promotion, but it doesn't say whether I walk more than I used to, which days I walk, or when. Home only has today against my recent days.

![Reports now, and with the Minutes, Attendance and Hours reports](/Users/dan/git/walktatorship/.factory/local/runs/20261228-204136-build-feature-38051/pictures/336efac8-0698-4ff4-ae8d-bc2ecd5eab09.png)

![The Steps, Longest and Ranks reports](/Users/dan/git/walktatorship/.factory/local/runs/20261228-204136-build-feature-38051/pictures/f900aeed-72bc-4be2-a1e6-35728c709ca7.png)

![The dark theme, and the first days with sample pictures](/Users/dan/git/walktatorship/.factory/local/runs/20261228-204136-build-feature-38051/pictures/44e02a25-2a55-4da1-86ee-35ebdb26ffb9.png)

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

![Folder tabs, an index, and three buttons](/Users/dan/git/walktatorship/.factory/local/runs/20261228-204136-build-feature-38051/pictures/42195d91-e5ab-4adc-9622-ab4ba564c514.png)

- **Folder tabs**, and **an index** that opens from the report's name. I picked the small pictures over both.
- **Three buttons** side by side: not nice enough to look at, and no room for more reports.
- **One chart alone** above the list, without a switcher.
