The change does what was asked, and I found nothing in it that would lose data, let the wrong person in or break what the project relies on.

**What I checked:**
- **Merge diff:** I read the changes to the core code, tools, dashboard and settings. The only settings removed are the two client IDs, which the pull request calls out, along with the new default of building only your own requests.
- **Project scripts:** every `core` import and module attribute used by the scripts under `.factory/agents` and `.factory/tools` still exists.
- **CI:** `.factory/factory agents --names` exits 0 without any app IDs configured, so the CI step that runs it still passes.
- **Existing issues:** the "who asked for this" mark that the old version wrote at the end of its issues is still recognised by the new, stricter pattern.

**What I couldn't check:**
- **Upstream comparison:** this environment has no GitHub login, so I couldn't fetch `dpeckham/factory`. The claim that each file differs from upstream only by the project's own changes is unverified.
- **Running the factory:** I didn't run the factory's test suite or try the new version with the real apps.
- **Client IDs on your machines:** I didn't check that each one has them in its `.factory/local/machine.toml`. The factory stops working on any machine that doesn't, as the pull request already says.

{"problems": []}