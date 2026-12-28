# Use up my minutes as I use my phone (#11)

I want my minutes to go down by themselves while I use my phone, instead of taking them off by hand. Then the number at the top is what I really have left.

**All apps use minutes, except:**

- Walktatorship itself
- maps and navigation
- music, including YouTube Music. YouTube itself does use minutes.
- Signal
- texting
- phone calls

The home screen and lock screen don't use minutes either, nor does anything that plays while the screen is off.

- Minutes that run out soonest are used first, as now.
- Use counts also while Walktatorship is closed.
- At zero, more screen time is ignored. I never owe minutes.
- The button for using minutes by hand goes away.
- The app asks for the permission it needs and says why. Without it, it says clearly that nothing is being counted.
- Everything stays on the phone.
- Nothing is blocked yet when I reach zero. That is a later step.

## The factory said

I've committed the work, and the build and automated tests pass. I'm writing up the summary now. I couldn't try it on a real phone or emulator.

Your minutes now go down by themselves as you use your phone, also while Walktatorship is closed, and the button for using them by hand is gone. To start this, allow "usage access" when the app asks; until then it says that screen time isn't being counted. I haven't tried it on a real phone, so compare the number before and after a few minutes of YouTube.

I assumed that "texting" means your ordinary text message app, so WhatsApp and other chat apps (and calls made in them) use minutes, as do the phone's settings and camera. A small floating video window over the home screen isn't counted, and podcast or audiobook apps that identify as audio apps are free like music. Pictures of the new request and the home screen are in `.git/show`.

It is built. It goes into `main` once it has passed the checks.



![asking for usage access](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261227-181111-build-feature-21909/shown-1.png)

![home without the use button](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261227-181111-build-feature-21909/shown-2.png)

---

The pull request for it:

# Use up my minutes as I use my phone (#17)

I've committed the work, and the build and automated tests pass. I'm writing up the summary now. I couldn't try it on a real phone or emulator.

Your minutes now go down by themselves as you use your phone, also while Walktatorship is closed, and the button for using them by hand is gone. To start this, allow "usage access" when the app asks; until then it says that screen time isn't being counted. I haven't tried it on a real phone, so compare the number before and after a few minutes of YouTube.

I assumed that "texting" means your ordinary text message app, so WhatsApp and other chat apps (and calls made in them) use minutes, as do the phone's settings and camera. A small floating video window over the home screen isn't counted, and podcast or audiobook apps that identify as audio apps are free like music. Pictures of the new request and the home screen are in `.git/show`.

Closes #11.

![asking for usage access](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261227-181111-build-feature-21909/shown-1.png)

![home without the use button](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-28/20261227-181111-build-feature-21909/shown-2.png)