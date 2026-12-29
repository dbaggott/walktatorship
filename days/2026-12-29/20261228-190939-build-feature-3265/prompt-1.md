Build what this asks for.
If `docs/style-guide/STYLE_RULES.md` exists, follow it on every UI change.

You are in a checkout of your own. Nobody is watching and nobody can answer, so decide for yourself, and don't ask.
If `changelog.d/README.md` exists, follow it on every change to the product.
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

# Settings has a Privacy section that says how the Walktatorship treats privacy (#74)

I want a Privacy section in Settings. Pressing it opens a paper, like the app's other ones, that says how the Walktatorship treats privacy.

It goes near the bottom of Settings, below App Exemptions and above the version.

The text, under the title "Privacy":

> The Walktatorship is vigilant about your walks. It is obsessed with your privacy.
>
> Your walks, your steps and the apps you use are recorded on this phone and nowhere else. No accounts. No ads. No tracking.
>
> The Walktatorship makes no network calls. It never even asked Android for permission to use the internet.
>
> Companies that collect data about your health are creepy. The Walktatorship has opinions about your legs, but it keeps them to itself.
>
> *The secret of the Walktatorship? There is no one else here. You are its Supreme Walktator. Shhh.*

- Keep these words. The last paragraph is the punchline, so it stands apart from the rest.
- The promise has to stay true. The app doesn't ask for Android's internet permission today, and a test should fail if the built app ever does, also through a library.

## What I turned down

- A "Classified" stamp by the secret.
- Encrypting the stored data in the app as well. Android already encrypts it, and a lost key would mean lost walks.
