The change does what was asked, and I found no way it could lose data, let someone in who shouldn't be, or break something people rely on. I made no changes or commits.

- **Tests:** the unit tests passed, including the new layout tests.
- **Large text:** I ran a temporary probe on a simulated 360 dp phone at 1.0, 1.3 and 2.0 text size, then removed it. No rank name was cut off or broken mid-word, and at normal size every locked rank name stayed on one line.
- **Screen reader:** from the code, the lock icon no longer has its own description, so "locked" comes only from the visible word. The old "Locked" string is still used in Settings, so nothing there changes.

I didn't check this on a real phone. The smaller current-rank name for Distinguished Strider was already raised in the factory's note, so I haven't counted it as a problem.

{"problems": []}