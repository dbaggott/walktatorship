# Rations: pledge minutes of every hour, in place of the sacrifice (#95)

"new idea for sacrifice. you instead pledge to go x minutes free every hour for the next y hours. for every pledge greater than 24 hours you get some amount of rations"

The pledge replaces the sacrifice at the bottom of Rations. The pictures use sample data. Where they and the words differ, the words count.

## Making a pledge

![The card while choosing](/Users/dan/git/walktatorship/.factory/local/runs/20261228-213417-build-feature-60279/pictures/b272fa3d-4530-4411-8930-5c5f06b9b719.png)

- Two dials, in the look of the one there is now: 10, 15, 20, 30, 45 or 60 minutes free of every hour, for 1, 2, 3, 4, 6, 8, 12 or 24 hours, or 2, 3 or 7 days. It starts at 20 minutes and 24 hours.
- The card says when the pledge would end and what it gives. The button names both choices, and asks before it is final. Like a sacrifice, a pledge can't be taken back, one goes on at a time, and it is only accepted while apps can be blocked.

## What it does

![While it goes on, and once the limit is used](/Users/dan/git/walktatorship/.factory/local/runs/20261228-213417-build-feature-60279/pictures/578a6c1b-9d75-4ab6-aa32-a2b711a1b82b.png)

- It is a limit for each hour. With 20 minutes pledged, 40 can be used in any hour, whenever I like. Then the apps that use minutes are blocked until the next hour. What isn't used doesn't carry over.
- The hours are counted from when the pledge is made, so 24 hours are 24 whole ones.
- What uses minutes is the same as now, and so is what is never blocked. Below 60 minutes, minutes are used and run out as they always do, and with none left, apps are blocked as they always are.
- At 60 minutes it works as a sacrifice does now, with the minutes kept for afterwards.
- No app can be added to App Exemptions during a pledge. Rations can't be used while the pledge blocks apps, but can in the rest of the hour. They don't raise the limit.
- The card, Home and the screen over a blocked app say how things stand: how much may still be used this hour, or when apps open again.

## What it gives

- Only a pledge longer than 24 hours gives rations: 1 for each full 24 hours given up in all, and at least 1. 20 minutes an hour for 7 days is 56 hours, so 2 rations.

  | Free each hour | 2 days | 3 days | 7 days |
  | --- | --- | --- | --- |
  | 10 min | 1 | 1 | 1 |
  | 15 min | 1 | 1 | 1 |
  | 20 min | 1 | 1 | 2 |
  | 30 min | 1 | 1 | 3 |
  | 45 min | 1 | 2 | 5 |
  | 60 min | 2 | 3 | 7 |

- They come at the end, at any rank, as black rations.
- If blocking or counting was switched off during the pledge, it gives none, and the card says so.

A sacrifice that is going on when the app updates goes on to its end as it was.

## Turned down

Blocking the same minutes of each hour, such as from :00 to :20.

![The same minutes each hour](/Users/dan/git/walktatorship/.factory/local/runs/20261228-213417-build-feature-60279/pictures/7bfaa4d4-069a-44b0-9837-1b066bff4cd0.png)