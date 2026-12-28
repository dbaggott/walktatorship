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

# Detect my walks and add the minutes by themselves (#14)

I want my walks to be noticed and their minutes added by themselves, also while the app is closed. Adding walks by hand goes away, because it's an easy way to cheat.

I tried this on a prototype and it worked. Its rules, to keep:

- It uses the phone's own step counter.
- A minute with at least 50 steps is a walking minute.
- Pauses of up to 2 minutes don't end a walk, but they don't earn anything.
- A walk counts from 5 walking minutes, and then all of them count, the first 5 too.
- Steps that the phone reports late still count for the minutes they were walked in.
- It carries on after the phone restarts.

While I walk, the walk grows in the timeline and so does the number at the top. A quiet, permanent notification says that it's watching for walks, or how long I've been walking.

The app asks for the permissions it needs and says why. If I refuse, or the phone has no step counter, it says that walks can't be noticed and what I can do.

The "add walk" button goes away. Walks I already added stay, and I can still delete a walk, for when something was wrongly taken for one. The prototype's step counts, list of noticed walks and "I'm starting a walk" button aren't wanted. Everything stays on the phone.
