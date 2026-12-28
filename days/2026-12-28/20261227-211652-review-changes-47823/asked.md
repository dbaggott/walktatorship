# App includes settings section (#20)

The app should have a dedicated settings section. This should include the rolling window size (how long minutes last). The multiplier for minutes walked.  There should be no limit on total minutes earned. 

The apps that don't count towards minutes should be configurable. However, you can only add apps if you have more than 60 minutes off screen time available. 

Also, add camera as a no minutes app.

## The factory said

There's now a Settings screen, opened from where "Change the numbers" was, with how much walking earns, how long minutes last, and which apps use no minutes, including the camera; you need more than 60 minutes left to add an app, but can remove one at any time. There was already no limit on total minutes earned (the bar still looks full at 2 hours), and I assumed phone calls, emergency apps and the home screen can't be removed, and that the two walking numbers can be changed without needing 60 minutes. It passes its automated tests but hasn't been tried on a real phone, and the pictures in `.git/show` were drawn on the computer with example apps.

It is built. It goes into `main` once it has passed the checks.



![add an app](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261227-211101-build-feature-46779/shown-1.png)

![settings under 60 minutes](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261227-211101-build-feature-46779/shown-2.png)

---

The pull request for it:

# App includes settings section (#23)

There's now a Settings screen, opened from where "Change the numbers" was, with how much walking earns, how long minutes last, and which apps use no minutes, including the camera; you need more than 60 minutes left to add an app, but can remove one at any time. There was already no limit on total minutes earned (the bar still looks full at 2 hours), and I assumed phone calls, emergency apps and the home screen can't be removed, and that the two walking numbers can be changed without needing 60 minutes. It passes its automated tests but hasn't been tried on a real phone, and the pictures in `.git/show` were drawn on the computer with example apps.

Closes #20.

![add an app](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261227-211101-build-feature-46779/shown-1.png)

![settings under 60 minutes](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261227-211101-build-feature-46779/shown-2.png)