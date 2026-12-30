I found no problems that should stop the merge, and I committed nothing.

- **Does it do what was asked?** The diff has all three listed changes: the clear error for a `recheck` that isn't a table, per-machine `tool`, `model` and `effort`, and keeping trials away from agents a machine has changed. The recorded upstream commit is updated to `c662217…`.
- **Project changes:** the diff removes nothing specific to this project. In `factory.toml`, only a comment and the recorded commit changed.
- **Harm:** `machine.toml` can only change `tool`, `model`, `effort` and the same three under `recheck`. It can't change what an agent may do or when its work is good enough. The one stricter behaviour is that running an agent by hand now stops if `[agents]` in `machine.toml` has a mistake, which is intended.
- **What I ran:** on a copy of `.factory`, I tried an empty setting, a tool change, a bad `recheck`, `"*" = false` and an unknown agent name, and each behaved as the code describes. I also checked by search that nothing still uses the renamed `CAN_CHANGE`.

**Not checked:** I couldn't compare the files with the upstream commit, because this checkout has no GitHub login to fetch it. So I haven't confirmed that they match it exactly. I didn't run a real agent or trial.

{"problems": []}