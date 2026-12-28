# Clicking a notification should take you to the home screen (#49)

When you open the app by clicking a notification, it should take you to the home tab, not the most recent screen. When opening the app normally, it should take you to the most recent screen.

## The factory said

Tapping either of the app's notifications, the walking one or the low-minutes warning, now takes you to Home and closes any pop-up you had open. Opening the app any other way shows the tab you were last on.

I assumed "most recent screen" should also hold after you've fully closed the app or restarted your phone, where before it went back to Home. It remembers the tab, not how far down you had scrolled. The automated tests pass, but I haven't tried tapping a real notification on a phone.

It is built. It goes into `main` once it has passed the checks.

## The factory said

Landed on `main` in 306bd82e2fc615c6e1fed9f8a45e5f22394469a0.

---

The pull request for it:

# Clicking a notification should take you to the home screen (#53)

Tapping either of the app's notifications, the walking one or the low-minutes warning, now takes you to Home and closes any pop-up you had open. Opening the app any other way shows the tab you were last on.

I assumed "most recent screen" should also hold after you've fully closed the app or restarted your phone, where before it went back to Home. It remembers the tab, not how far down you had scrolled. The automated tests pass, but I haven't tried tapping a real notification on a phone.

Closes #49.

## The factory said

The reviewer made a small repair itself, in cb1314b79c165c0577e4090190428fb3c0c5f020.