The change does what was asked, and I found nothing in it that could lose data, let anyone in or break existing behaviour. I made no edits.

- **Tests:** the debug unit tests pass, including all 40 in `MainActivityTest`. They needed `ANDROID_HOME` set for this checkout.
- **Tap and navigation:** the badge, name and "›" form one button with a 48 dp touch height, announced as a button with the action "open Ranks". The "›" is hidden from screen readers. The tap scrolls Ranks to the current rank even if it was left elsewhere, and Back returns to Home.
- **Bottom bar:** opening Ranks from it keeps the previous scroll position, also after the screen is recreated.

I didn't check the layout on a real phone or with a real screen reader, or compare Home against your picture.

{"problems": []}