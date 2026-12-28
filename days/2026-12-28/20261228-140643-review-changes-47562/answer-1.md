The change does what was asked, and I found nothing in it that would lose data beyond the requested roll-up, let anyone in, or break existing behaviour.

- **What I checked:** nothing else I traced needs the single walks that get combined. Permit progress only looks at the last 7 days, and challenges and the timeline only at recent walks. Older saved data without summaries still loads.
- **Small fix, committed (`c9c8682`):** a week spanning two months, with walks only in the second month, was titled with the 1st of that month (for example "Week of 1 Dec 2027", a Wednesday). It is now named after its Monday.
- **Tests:** the debug unit tests passed with the fix in place. I didn't add a test for the new week title.

{"problems": []}