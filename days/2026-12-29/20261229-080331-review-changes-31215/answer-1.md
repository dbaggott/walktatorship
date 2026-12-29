I found no problems that need fixing before the merge, so I changed and committed nothing. The unit tests pass. I didn't try it on a phone or emulator, and I didn't time Reports with years of walks.

**Does it do what was asked?** Yes, as far as reading the code and running the tests shows:

- **Every walk is kept.** Walks are written to the database before they're removed from the ledger. A move that stops halfway counts a walk once, and walk numbers aren't reused.
- **Reports and time zones.** The week and month totals are now worked out from single walks. Reports and Home's meters use the zone each walk was walked in, while ranks and challenges still use the phone's zone.
- **Daily steps.** They're saved before being removed from the recent store, so a stop in between doesn't count them twice.
- **Privacy.** The new database is excluded from backups and phone transfers.

The two limits the factory already stated still apply. Steps taken while the app is stopped for days may all count on one day. After flying west, a walk can be dated "tomorrow" and be missing from the charts until then.

{"problems": []}