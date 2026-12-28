I found no problems, so I changed and committed nothing. The change does what the issue asked, and I see no risk of lost data, unwanted access or broken behaviour.

- **Requests:** all are in the code.
  - The gear replaces the Settings button, and trash icons replace Remove and Delete, each with a screen-reader label.
  - The earning line and the 2-hour meter are gone, and the README is updated to match.
  - The main screen, settings, dialogs and blocked screen share one light and dark theme.
- **Behaviour:** the diff doesn't touch how minutes are earned, used or blocked. The permission cards, the questions before removing or deleting, and the rule for adding apps work as before.
- **Checks:** the unit tests passed when re-run. The debug unit tests and lint task also succeeded, though mostly from cached results. I didn't run the release build.
- **Looks:** I judged the layout from the code only. I didn't view the attached pictures or run the app on a phone.

{"problems": []}