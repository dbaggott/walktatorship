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

# Rationed Apps: block only the apps I choose, picked in an intro on first start (#167)

I want the app to block only the apps I say are a problem for me, instead of everything except a list of exemptions. And I want an intro for when someone first starts the app, in which they choose those apps.

## Rationed Apps, in place of App Exemptions

- Only the apps on the list use minutes and are blocked. All others are free, also ones installed later, until they are added.
- The section in Settings is called "Rationed Apps". The stamps are still called rations, so the wording has to keep the two apart.
- It works the other way round from today: an app can be added at any time, but taken off only with more than 60 minutes left, and not during a pledge or from a rest's warning until it is over. What Settings says when it refuses changes to match.
- There is always at least one app on the list. Without one, pledges would earn rations for nothing.
- Apps that are always free today (calls, emergencies, the home screen, Walktatorship itself) can't be put on it.
- The phone's settings are no longer blocked unless they are put on the list.
- The built-in list of apps that are free from the start is no longer needed.
- Every text that says all apps use minutes, or mentions exemptions, changes to match, in the app and in the README.

## The intro

It shows when the app is first started, before anything else, in the app's official, slightly absurd voice and look. If it is left halfway, it goes on where it was.

1. **Welcome.** This is the vibe I want. The words can be improved:

   > You have been reborn into The Walktatorship. You are on your first step towards freedom and the happiness that The Walktatorship can bring to you.
   >
   > This is your moment to be true to yourself. What are the apps on this phone that harm you when you use them too much?

2. **How it works.** You walk for minutes, which you can then spend on those apps. With none left, they are blocked until you walk again. It says what a new Subject gets: 4 minutes for each minute walked, and 60 minutes and 1 ration to start with. It also mentions the compulsory rest, and that it can be changed in Settings.
3. **Choosing the apps.** It steers toward the obvious ones without choosing for you. Those that are on the phone come first, as the usual suspects: social media, LinkedIn included, then things like YouTube, Reddit and streaming, and web browsers, as social media also works in those. Nothing is ticked beforehand, because ticking them yourself is the point. All other apps on the phone follow, so that anything can be chosen. At least one has to be.
4. **Permissions.** It asks for what the app needs, one at a time, each with its reason: noticing walks, usage access, and blocking last. Any can be skipped, and the cards on Home still ask for what is missing.

Steps 1 to 3 can be split or joined differently if that reads better, as long as the explanation is short.

I turned down having the usual suspects ticked already, and leaving the permissions to Home.

## Compulsory rest on by default

It is on from the start, at 45 minutes, instead of off and at 30. It can still be changed or switched off in Settings as now.

## Phones that already have the app

Nothing has to be converted or kept. I am the only user, and will uninstall the app and install it again.
