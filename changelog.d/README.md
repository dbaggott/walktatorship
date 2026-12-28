# Changelog fragments

A pull request that changes what the app does for the person using it adds a
fragment here, and never edits `VERSION` or adds a version section to
`CHANGELOG.md`. After it merges and CI has passed on its code, the release-pr
workflow takes the next version, folds the pending fragments into
`CHANGELOG.md` under it, deletes them, and opens a release PR that merges
itself once its own checks pass. That merge is the release, and the version's
section is its release notes.

```
changelog.d/<level>/<short-slug>.md
```

The level is how much the release changes:

- `major`: updating loses something, such as earned minutes or settings, or
  needs the app to be installed anew. Avoid it where you can.
- `minor`: something new, or something that works in another way.
- `patch`: a fix.

A release goes by the most significant level among its pending fragments.

## Format

The Markdown lines that go under the version heading: usually one bullet,
saying in plain words what the person will notice.

## No change to notice

CI fails a pull request that changes the app (`shipping_paths` in
`.github/release.conf`) without adding, moving or editing a fragment. When
nobody can notice the change, such as a refactor, say so in a trailer on one of
its commits instead, in the block of trailers that ends the message, after a
blank line:

```
No-changelog: <why nobody notices>
```
