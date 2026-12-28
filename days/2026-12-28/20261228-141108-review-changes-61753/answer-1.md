The change does what was asked, and I found nothing in it that would lose data, let anyone in, or break existing behaviour. It's fine to merge as it is, so I made no commit.

- **What was asked:** a walk shows at the top while it's still under 5 minutes, and disappears if it stops first. Walks over six months old are combined by week, and those over 36 months old by month.
- **Deleting old walks:** only walks whose minutes have already run out are removed, after being added into the totals. The permit and challenge rules I read only look at recent or ongoing periods, apart from the extreme case of a challenge left unsettled for over six months.
- **Merge with `main`:** `origin/main` is fully merged, and both the sacrifice data and the new summaries are saved and loaded.
- **Tests:** the debug unit tests pass. I didn't try it on a phone or emulator.

{"problems": []}