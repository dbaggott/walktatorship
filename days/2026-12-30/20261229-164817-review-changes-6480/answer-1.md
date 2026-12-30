I found no real problems, so I changed and committed nothing. The change does what issue #135 asked, and I found nothing that loses data, lets someone in or breaks how blocking works.

- **Tests:** `testDebugUnitTest` passes. It includes the check that a pledge moves nothing on Home at widths of 320, 360 and 411 dp and text scales from 1 to 2.
- **Behaviour, checked by reading the code:**
  - The icon and the Blocked stamp are never shown together.
  - With 0 minutes, only the icon shows, and the wrong "Apps open at …" line is gone.
  - A tap on the icon scrolls the Rations tab to the Commonwealth heading.
  - The card's ring shows the same hour as Home's, or the chosen minutes before a pledge is made.
- **Smaller rank name:** long names are printed a bit smaller during a pledge, so that nothing below moves. That meets the request's "nothing moves down".
- **Not checked:** I didn't render new pictures or try it on a phone. I checked the pledge card with large text and the dark-mode contrast only from the layout code and colour values.

{"problems": []}