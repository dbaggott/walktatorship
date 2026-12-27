# Show the minutes I've earned, and when they run out (#3)

I want to earn my screen time by walking. Every minute I walk earns me 2 minutes of screen time, and I can use them for 48 hours after the walk ends. This first version only keeps count: it doesn't detect walks, measure screen time or block anything.

When I open the app, I want to see how many minutes I have now, and how many of them run out next and when. Until walks are detected, I add one by hand, with how long it was and when it ended, and I can delete one I got wrong. I can use up minutes by hand too, so I can try out how it feels.

- The minutes that run out soonest are used first.
- Each walk's minutes run out on their own clock. There's no limit on how many I can save up.
- I can't use more minutes than I have.
- I can change both numbers, 2 and 48. A change counts for walks I add afterwards, not for minutes I already have.
- Everything is still there after the app is closed or the phone restarts. It stays on the phone, with no account and no server.

Later versions will detect walks, measure screen time and block apps at zero, so keep the counting rules separate from the screen, with tests of their own.

## The factory said

The app now shows how many minutes you have, how many run out next and when, and lets you add a walk, use minutes, delete a walk and change the 2 and the 48. I tested it automatically but not on a real phone, and I put pictures of the main screen and two of its pop-ups in `.git/show`.

I assumed that deleting a walk removes only the minutes left on it, so anything you already used from it isn't taken from your other walks. I also assumed that both numbers are whole numbers, and that walks whose minutes have run out or been used up stay in the list until you delete them.

It is built. It goes into `main` once it has passed the checks.



![adding a walk](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-27/20261227-134157-build-feature-74434/shown-1.png)

![changing the numbers](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-27/20261227-134157-build-feature-74434/shown-2.png)

![home with three walks](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-27/20261227-134157-build-feature-74434/shown-3.png)

---

The pull request for it:

# Show the minutes I've earned, and when they run out (#4)

The app now shows how many minutes you have, how many run out next and when, and lets you add a walk, use minutes, delete a walk and change the 2 and the 48. I tested it automatically but not on a real phone, and I put pictures of the main screen and two of its pop-ups in `.git/show`.

I assumed that deleting a walk removes only the minutes left on it, so anything you already used from it isn't taken from your other walks. I also assumed that both numbers are whole numbers, and that walks whose minutes have run out or been used up stay in the list until you delete them.

Closes #3.

![adding a walk](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-27/20261227-134157-build-feature-74434/shown-1.png)

![changing the numbers](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-27/20261227-134157-build-feature-74434/shown-2.png)

![home with three walks](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-27/20261227-134157-build-feature-74434/shown-3.png)