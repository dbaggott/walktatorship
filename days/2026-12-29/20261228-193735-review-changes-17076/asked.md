# Use less battery: check whether to block only when needed (#77)

I have a vague sense the app may be using more battery than it should. Nothing has been measured. From reading the code, the likeliest waste is the blocking service: while the screen is on it checks every second, re-reading everything saved, and every 5 seconds it counts screen time and usually saves it, even with plenty of minutes left. It should check when another window comes up, and otherwise only about every 30 seconds, going back to every second when minutes are nearly out or at zero. It should do no regular checks while the screen is off, and start again as soon as it comes on. It shouldn't re-read the saved walks or look up the free apps again when nothing has changed. What people notice should stay the same: apps are blocked as promptly as now when minutes run out, including when they expire or a sacrifice starts; warnings come on time; screen time is counted the same; and changes to minutes or free apps take effect at once. Noticing walks is fine as it is and should be left alone.

## The factory said

The app should now use less battery while blocking is on. It checks when another window comes up, about every 30 seconds while you have minutes to spare, every second with 2 minutes or fewer left, and makes no regular checks while the screen is off. Blocking, warnings and screen time counting should behave as before.

I took "nearly out" to mean 2 minutes or fewer, and a lit lock screen counts as the screen being on. The automated tests and code checks pass, but I haven't tried it on a phone or measured the battery, so I can't say how much it saves.

It is built. It goes into `main` once it has passed the checks.

---

The pull request for it:

# Use less battery: check whether to block only when needed (#80)

The app should now use less battery while blocking is on. It checks when another window comes up, about every 30 seconds while you have minutes to spare, every second with 2 minutes or fewer left, and makes no regular checks while the screen is off. Blocking, warnings and screen time counting should behave as before.

I took "nearly out" to mean 2 minutes or fewer, and a lit lock screen counts as the screen being on. The automated tests and code checks pass, but I haven't tried it on a phone or measured the battery, so I can't say how much it saves.

Closes #77.