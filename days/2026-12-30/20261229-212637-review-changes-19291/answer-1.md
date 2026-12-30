The change does what was asked, and I found nothing wrong with it. It adds one line, `follow = "latest"` under `[upstream]` in `.factory/factory.toml`, and makes no other change to the factory.

- **What it does:** I ran the update check against a small stand-in source with a newer, unreleased commit. With `latest` it reported that commit. With `stable` it said there is no release yet.
- **Bringing an update in:** the new line is kept when the factory's settings are carried over to a newer version.
- **Harm:** nothing is brought in by itself. The agent that could do that, `update-factory`, is still off and has its own `follow` setting.
- **Not checked:** `.factory/factory updates` against the real source failed here because there's no GitHub login, so I couldn't repeat that part of the description. `.factory/factory agents --names` reads the settings fine.

I made no repairs or commits.

{"problems": []}