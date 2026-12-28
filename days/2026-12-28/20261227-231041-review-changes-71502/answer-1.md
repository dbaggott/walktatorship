The change does what was asked, and I found nothing that should stop the merge. The levels, goals, numbers, coupons, challenges and starting values match the request. Data saved by the current version still loads, keeping walks and minutes. I found nothing that lets anyone in who shouldn't be.

I fixed one small thing and committed it (`4f3eed1`, in `counting/Levels.kt`). Walks are recorded from the start of a minute. A walk begun in the same minute as pressing **Start** or **Move up** was therefore treated as begun before the press. It didn't count toward the challenge or the new level's goals. The unit tests pass after the fix, though I didn't add a test for this case. I didn't try the app on a phone.

{"problems": []}