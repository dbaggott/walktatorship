The change does what was asked, and I found no way it loses data, lets anyone in or breaks something people rely on.

- **The reviewer's repair (`cb1314b`) works.** I added a temporary test that opens the "Add an app" pop-up in Settings, taps the notification, then goes back to Settings. The app landed on Home and the pop-up stayed closed. The repair also resets the Settings scroll position when you tap a notification while on Settings, which is harmless.
- **Tests:** all 116 passed, including my temporary one, which I removed afterwards.
- **The other ways in:** I read through the Intent handling for both notifications, opening from recent apps, recreating the screen, and the "open app" button on the blocked screen, and found nothing wrong.

Nothing was tried on a real phone, so how Android delivers a real notification tap is still checked only by tests and by reading the code.

{"problems": []}