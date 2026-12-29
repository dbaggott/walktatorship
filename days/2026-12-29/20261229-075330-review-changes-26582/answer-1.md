The change does what was asked, and I found nothing in it that could lose data, let someone in who shouldn't be, or break what people rely on. I changed nothing.

- **App list:** all 16 package names match the request exactly. Telegram, Messenger, Discord and Gmail still use minutes, and the tests check this.
- **Existing phones:** the list of apps exempt from the start is worked out as the app runs rather than saved, so phones that already have Walktatorship get the new apps with the update.
- **Apps a person removed:** removals are stored separately and take priority over that list, so a removed app stays off.
- **Text:** the README, the usage access text and the changelog fragment mention the new exemptions.
- **Tests:** `ScreenTimeTest`, `MainActivityTest` and `BlockingTest` passed. I didn't run the rest of the test suite or try the app on a phone.

{"problems": []}