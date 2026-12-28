The change does what was asked. I found one small gap, fixed it and committed it (`cd245f1`).

**The gap:** tapping a notification while a Settings pop-up (such as "Add app") was open took you to Home, but the pop-up came back when you returned to Settings. A temporary test failed without the fix and passed with it, and I removed the test afterwards. The fix in `App.kt` also means Settings starts at the top again if you were on it when you tapped the notification.

After the fix, the unit tests and lint pass. Nobody has tried tapping a real notification on a phone. I found no risk of lost data or unwanted access.

{"problems": []}