I found no problems. The change does what was asked, and I saw nothing that would lose data or let in someone who shouldn't be.

**What I checked:**
- **Project changes:** lines added by six of this project's own `.factory` commits are still there where they were still on main.
- **Agents:** the same ten are on, and the new `update-factory` agent is off.
- **Loading:** `.factory/factory agents --names` runs, and the main new and changed modules import.
- **Removed file:** `tools/_mise.py` moved into `core/sandbox.py`, and nothing I searched still imports it.
- **Code read:** I read through the changes to permissions, the sandbox, the dashboard's Update button and the merge logic for updates.

**What I couldn't check:**
- **Upstream comparison:** cloning `dpeckham/factory` asked for credentials, so I haven't confirmed that the code matches commit `617a634`, or that no upstream file is missing.
- **Running it:** I didn't run the test suite or run the new version with the real apps.

**Before merging:** add the two client IDs to `.factory/local/machine.toml` on every machine that runs the factory, as the description says. Without them the factory stops working once this lands. I didn't check whether that has been done.

{"problems": []}