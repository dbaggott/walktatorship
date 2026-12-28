# Block apps when I have no minutes left (#12)

When I'm out of minutes, I want the apps that use them to be blocked until I walk and earn more. This is what makes the walking matter.

This needs minutes to be used up automatically first: https://github.com/dbaggott/walktatorship/issues/11

Walks can't be added by hand, because that would be an easy way around the block.

- How strict is it: it is strict, only apps that don't use minutes can be used. 
- Is there a warning before I run out, and how long before? Yes, 30, 15, 5, 1 minutes
- What always stays available, such as calls, maps and this app? Only apps that don't use minutes.

## The factory said

When you have no minutes left, opening an app that uses them now brings up an "is blocked" screen until a walk earns more, and you get warnings at 30, 15, 5 and 1 minutes. You have to turn blocking on once, from a new card in the app; the simulated tests pass, but I couldn't try it on a real phone. Pictures of the blocked screen and the card are in `.git/show`.

I assumed these, which you might want otherwise:
- The phone's settings, clock and camera app get blocked too, since they use minutes.
- Emergency apps and the photo picker now stay open and use no minutes.
- Nothing is blocked while the app can't notice walks, so you can't get stuck with no way to earn.
- Android still lets you turn blocking off or remove the app while you have minutes left.

Two gaps in "strict" are yours to decide:

1. Floating video windows: A video already playing in a small floating window keeps playing at zero, and uses no minutes. That is a way around the block.
2. Changing the earning rate: You can raise how many minutes a walk earns at any time, so one short walk can earn hours.

It is built. It goes into `main` once it has passed the checks.



![app blocked](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261227-204447-build-feature-42840/shown-1.png)

![turning blocking on](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261227-204447-build-feature-42840/shown-2.png)

---

The pull request for it:

# Block apps when I have no minutes left (#21)

When you have no minutes left, opening an app that uses them now brings up an "is blocked" screen until a walk earns more, and you get warnings at 30, 15, 5 and 1 minutes. You have to turn blocking on once, from a new card in the app; the simulated tests pass, but I couldn't try it on a real phone. Pictures of the blocked screen and the card are in `.git/show`.

I assumed these, which you might want otherwise:
- The phone's settings, clock and camera app get blocked too, since they use minutes.
- Emergency apps and the photo picker now stay open and use no minutes.
- Nothing is blocked while the app can't notice walks, so you can't get stuck with no way to earn.
- Android still lets you turn blocking off or remove the app while you have minutes left.

Two gaps in "strict" are yours to decide:

1. Floating video windows: A video already playing in a small floating window keeps playing at zero, and uses no minutes. That is a way around the block.
2. Changing the earning rate: You can raise how many minutes a walk earns at any time, so one short walk can earn hours.

Closes #12.

![app blocked](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261227-204447-build-feature-42840/shown-1.png)

![turning blocking on](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261227-204447-build-feature-42840/shown-2.png)