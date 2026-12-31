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

# README: match the website, say why the app exists, and leave out how it behaves (#183)

The README should match the website, say why the app exists, and have what is relevant to development. None of the details about how the app behaves should be in it. Now it is mostly those: ranks, rations, pledges, rests, virtue, reports.

It starts with this, in place of everything above "Website":

~~~~markdown
# The Walktatorship

An Android app that makes you earn your screen time by going on walks.

I built this to test out a software factory I was working on.

[<img src="site/img/home-light.webp" width="270" alt="The Home screen: a Model Citizen with 189 minutes remaining, and meters for today’s walking.">](https://walktatorship.dnbg.app)

See more of it at [walktatorship.dnbg.app](https://walktatorship.dnbg.app).
~~~~

Then come these sections:

1. "Installing it", "Building it" and "Releasing it", as they are now.
2. A new "Finding your way around", after "Building it":

~~~~markdown
## Finding your way around

- The app is in `app/src/main/kotlin/app/dnbg/walktatorship`. The rules for counting are in `counting`, apart from the screens.
- To add a report, make a `Report` and put it in `REPORTS`.
- The app doesn't ask Android for permission to use the internet, and a test fails if a build of it ever does.
- How the app behaves isn't described here. The code and its tests say.
~~~~

3. "Website" and "License", as they are now.

Nothing in the app or on the website changes. What is taken out stays in the history, and doesn't need another place.

Other work that is under way may still add to the parts that go. Those additions go too.
