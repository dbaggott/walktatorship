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