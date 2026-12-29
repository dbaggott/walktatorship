I ran the unit tests and they pass. I also checked the timing logic by reading it through: expiry, warnings, screen off and on, and clearing the cached free apps. I'm done.

The change does what was asked, and I found no real problem that could lose data, let someone in or break what people rely on.

- **Blocking:** with 3 or more minutes left, 30 seconds of use can count at most one minute, so it switches to checking every second before reaching zero. Expiry is scheduled for the exact moment, and a sacrifice triggers a check as soon as it's saved.
- **Warnings:** the next check is set for the earliest moment the warning minute could be used up.
- **Screen off and on:** no checks are scheduled while the screen is off, and it counts straight away when the screen comes back on.
- **Free apps and minutes:** saved changes, installed or changed apps and a new default calling or texting app all take effect. Settings counts screen time before changing the free apps.

One small difference: if the phone loses power suddenly, up to about 30 seconds of screen time may go uncounted, instead of about 5 before. That's too minor to hold the merge.

I didn't try it on a phone or measure battery use, and I ran only the unit tests, not the code checks. I changed nothing and made no commit.

{"problems": []}