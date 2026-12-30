# Factory: show every newer version, not only releases (#159)

The dashboard and `factory updates` now tell of every newer version of the factory. They told of releases only, and the factory has none yet, so no update ever showed.

It means hearing of changes that nobody has released. Nothing is brought in by itself: that still takes **Update** on the dashboard, or `factory updates --apply`.

**Checked:** with this line, `.factory/factory updates` finds the newer version, and without it, it says that there is no release yet. `.factory/factory agents --names` reads the settings. The self-review, with a code-review tool as well, found nothing. The app's own check wasn't run, since only `.factory/factory.toml` changes.

🤖 Generated with [Claude Code](https://claude.com/claude-code)