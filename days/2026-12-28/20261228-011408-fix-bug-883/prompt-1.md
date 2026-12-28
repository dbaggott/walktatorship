Fix the bug this describes. First make it happen, with a test that fails because of it. If you can't, change nothing, and say what you tried and what you need to know.
Find the cause, not only the place where it shows. Look for the same mistake elsewhere, and fix it there too. Keep the change as small as that allows.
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

# Using many coupons close together squashes or breaks the graph (#37)

In WalkTimeline (app/src/main/kotlin/app/dnbg/walktatorship/Display.kt), coupons used within a short time of each other stack at the same place, and each takes a fixed 14 dp for its ticket icon inside a 120 dp graph. The bar scale is what is left: perMinute = (119 - 4 - marks * 14) / minutes. For n coupons of 30 minutes used in the same minute, the top one gives (115 - 14n) / max(30n, 60) dp per minute. At n = 6 that is about 0.17, roughly a third of normal, so every bar in the graph shrinks. At n = 8 it is about 0.01, so all bars, walks included, become 4 dp slivers. At n = 9 it is negative, and bars are placed below the floor line and outside the graph. It lasts until those coupons run out, which is days. Coupons can be saved up (challenges give 1 or 3 each and can be repeated), so this can happen, though it takes hoarding. To see it: give a ledger 9 coupons, use them all, and open Home. Worked out from the formula, not rendered. The fix needs the space for marks to be limited, for example one ticket per stack, and the scale never to reach zero.



Found in the review of #35, which was merged as 55981916e832eb6ec94851652518c8bde5ba11df. That was for #34, Four tabs, immediate goals on home, and nothing that nudges me to use minutes up:

> I want the app's screens rearranged so that home shows my minutes and my immediate goals, and nothing nudges me to use minutes up. All of this is one change to how the app looks. The counting rules stay as they are.
> 
> ![The chosen design: home, levels, walks and settings, and home at other times](/Users/dan/git/walktatorship/.factory/local/runs/20261228-011408-fix-bug-883/pictures/17bc4370-8fdc-472c-8d4c-1dca0f09f7b7.png)
> 
> The pictures use sample data. Where they and the words differ, the words count.
> 
> ## Four tabs at the bottom: Home, Levels, Walks, Settings
> 
> They replace the settings icon at the top, the separate levels screen and the back buttons on both.
> 
> ## Home
> 
> From top to bottom:
> 
> 1. A small button with how many coupons there are, in the top corner. It asks before using one, as today. With no coupons it isn't there.
> 2. The total, "147 minutes of screen time". The box under it, with when minutes run out next or the tagline, goes.
> 3. The graph, right under the total.
> 4. What to aim for next:
>    - Below level 8, "To reach level 4" with the three goals and their bars. What a level pays isn't said here. When the next level is open, the button to move up is here, as today.
>    - At level 8 with no challenge going on, the three challenges to pick from, each with a start button that asks first, as today.
>    - During a challenge, how it stands, when it ends and what it wins. Every day also shows its 7 days.
> 
> The cards that ask for permissions, and the one that says how a challenge went, still come up on home when needed.
> 
> ## The graph
> 
> - Now is on the left and the days ahead go right, with labels: now, 1 day, 2, 3, 4 days, for as long as minutes last. Each bar stands where its minutes run out, and slides left.
> - No vertical line at now.
> - "We shouldn't show what's lost. We don't want to encourage use." So a bar is gone once it runs out, the "12 lost" text goes, and bars no longer turn orange in their last 6 hours. This also goes for what a screen reader says.
> - A bar still shows how much of it was used, by being hollow there.
> - A small star above a bar marks the minutes a person starts with, and a small ticket marks a used coupon.
> 
> ## Levels
> 
> The list of levels, then the coupons with the button to use one, then the challenges. At level 8 the challenges come first, as today. Giving up a challenge stays here.
> 
> In the list, icons take the place of the words "done" and "you are here": a check for a level that is done, footprints for the one you are on, and a lock for those ahead. Each has a label for screen readers.
> 
> ## Walks
> 
> Only walks, newest first. The starter minutes and used coupons are no longer listed. "Less words": each row has only
> 
> - the day and the minutes walked: "Today · 22 min"
> - the start and end times: "7:50 – 8:12 AM", or "11:50 AM – 12:10 PM", or "7:50 AM – now" while it goes on
> - the steps: "2,310 steps"
> - the minutes earned: "+66 min"
> - the bin icon to delete it, which asks first, as today
> 
> Nothing about how much was used, what went unused, or when it runs out.
> 
> The app doesn't keep a walk's steps today, only those of each minute for 24 hours. From now on, keep them with the walk: all steps from its start to its end, going up while it goes on. A walk from before this, whose steps are gone, shows none, and not 0. A very old walk without a start time shows only its end.
> 
> ## Settings
> 
> What is there today, plus how times are shown: AM/PM or 24-hour. It starts as AM/PM, also on a phone set to 24-hour, and goes for every time the app shows.
> 
> Removing something is a bin icon everywhere, as it already is for apps and walks.
> 
> ## What I turned down
> 
> ![The layout before, options A, B and C, and the flipped graph](/Users/dan/git/walktatorship/.factory/local/runs/20261228-011408-fix-bug-883/pictures/b9f95978-7408-44a5-879b-9cb88a1a6fdf.png)
> 
> - **A**, with the level and coupon cards as they are: the coupons fall off the bottom of the screen, and there is more to read than the goals.
> - **C**, with only the goal closest to done: I like seeing the immediate goals on home. B, with all three, is the one I picked, and then changed as described above.
> - **Graph 1**, flipped so that a walk starts at now and slides right: the labels would say how long ago I walked, not how long the minutes still last.
