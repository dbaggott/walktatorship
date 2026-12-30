I found no problems. The change does what #164 asked, and I saw nothing that would lose data, give anyone new access or break current behaviour.

**What the change does:** the factory now waits to build an issue while it is a draft or blocked by an open issue. This includes blocked issues it can't see and circles of issues that block each other. If GitHub won't say which issues are drafts, it starts no new issue and says why. The only setting that changed is the recorded upstream commit, so no removed line undoes anything this project had set.

**What I checked:**
- `factory agents --names`, the factory step CI runs, succeeds.
- Both dashboard pages' scripts pass a syntax check.
- Blocker detection, circle detection and the list wording gave the expected results on made-up issues.
- The installed `gh` (2.108.0) has the `blockedBy` field, and GitHub's published schema has the issue `status.name` field that the draft query uses.
- The new `gh()` wrapper handles success and failure as before, apart from the added "too old" case.

**What I couldn't check:**
- I couldn't compare the files with upstream commit `4a9809d8`, because this environment has no GitHub login. So I haven't confirmed that the diff is exactly what upstream changed.
- I didn't run the draft query or an issue listing against the real repository.

{"problems": []}