When you have no minutes left, opening an app that uses them now brings up an "is blocked" screen until a walk earns more, and you get warnings at 30, 15, 5 and 1 minutes. You have to turn blocking on once, from a new card in the app; the simulated tests pass, but I couldn't try it on a real phone. Pictures of the blocked screen and the card are in `.git/show`.

I assumed these, which you might want otherwise:
- The phone's settings, clock and camera app get blocked too, since they use minutes.
- Emergency apps and the photo picker now stay open and use no minutes.
- Nothing is blocked while the app can't notice walks, so you can't get stuck with no way to earn.
- Android still lets you turn blocking off or remove the app while you have minutes left.

Two gaps in "strict" are yours to decide:

{"decisions": [{"name": "Floating video windows", "problem": "A video already playing in a small floating window keeps playing at zero, and uses no minutes. That is a way around the block.", "options": [{"what": "Cover floating windows of blocked apps, and count them as use", "pros": "Closes the gap", "cons": "The app needs permission to read what is on your screen"}, {"what": "Leave it as it is", "pros": "The app still can't read your screen", "cons": "Videos can be watched for free this way"}]}, {"name": "Changing the earning rate", "problem": "You can raise how many minutes a walk earns at any time, so one short walk can earn hours.", "options": [{"what": "Make a more generous number take effect only after a day", "pros": "Stops giving in on impulse", "cons": "Honest corrections have to wait too"}, {"what": "Leave it as it is", "pros": "Easy to adjust", "cons": "The block is easy to weaken"}]}]}