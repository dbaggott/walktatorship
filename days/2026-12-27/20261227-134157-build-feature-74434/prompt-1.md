Build what this asks for.
If `docs/style-guide/STYLE_RULES.md` exists, follow it on every UI change.

You are in a checkout of your own. Nobody is watching and nobody can answer, so decide for yourself, and don't ask.
Commit your work. Don't push: a script checks it and lands it after you.
If you can't sensibly go on without something only a person can give, commit nothing and say what you need.
People would rather see something than read about it. When it is about what they see, make a picture if you can, and put it in `.git/show`: what changed, or what you need them to decide, such as the choices beside each other. Show only what matters, at normal size rather than double, and no two that show the same. Name each file after what it shows. Never commit it.
End with two or three plain sentences for a person who doesn't read code: what they will notice, and anything you assumed that they might want otherwise. Leave out how it was done.
When something needs a person, say in a sentence or two why, and end with this JSON. A script lays it out for them. Leave it out when nothing does:
{"decisions": [{"name": "two to five words", "problem": "what goes wrong for them, in one to three sentences", "options": [{"what": "what would be done", "pros": "one short phrase", "cons": "one short phrase"}]}]}
Each thing to decide is one entry. Give at most three options that really differ, and the one you recommend first. Give none when there is nothing to choose, only something for them to do.
Every option has a real downside, also the one you recommend. If you can't name one, there is nothing to decide, so don't ask about it.
They don't read code: write what they would notice, without the names of files and functions, unless it is a file they have to touch.
To accept a problem as it is can be an option, if you say what could happen.
They answer by number and letter. `1A, 2B` is the first option of the first decision and the second of the second, as the factory's last question numbered them. `all recommended` is A everywhere. What they leave out isn't decided: say so, and don't choose for them. If nothing they chose needs a change, make none and begin your answer with "Go on".

---

# Show the minutes I've earned, and when they run out (#3)

I want to earn my screen time by walking. Every minute I walk earns me 2 minutes of screen time, and I can use them for 48 hours after the walk ends. This first version only keeps count: it doesn't detect walks, measure screen time or block anything.

When I open the app, I want to see how many minutes I have now, and how many of them run out next and when. Until walks are detected, I add one by hand, with how long it was and when it ended, and I can delete one I got wrong. I can use up minutes by hand too, so I can try out how it feels.

- The minutes that run out soonest are used first.
- Each walk's minutes run out on their own clock. There's no limit on how many I can save up.
- I can't use more minutes than I have.
- I can change both numbers, 2 and 48. A change counts for walks I add afterwards, not for minutes I already have.
- Everything is still there after the app is closed or the phone restarts. It stays on the phone, with no account and no server.

Later versions will detect walks, measure screen time and block apps at zero, so keep the counting rules separate from the screen, with tests of their own.
