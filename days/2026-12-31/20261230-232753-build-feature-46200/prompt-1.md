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

# Intro: put getting outside first, and drop the stamp, the numbers and "harm" (#179)

The first screens should be about getting outside: replacing compulsive phone use with going out and doing something positive for yourself. Now they lead with numbers and with apps that "harm you".

![How the three screens should read: Welcome, How it works, Rationed Apps](/Users/dan/git/walktatorship/.factory/local/runs/20261230-232753-build-feature-46200/pictures/3832427e-b627-4013-8fb6-e2860aad3ad7.png)

The picture is a mockup for the words. The look of the screens stays as it is.

## Welcome

- The "Reborn" stamp goes.
- The button says "I am ready", without "to be honest".
- The text is:

> You have been reborn into The Walktatorship. You are on your first step toward the freedom and happiness that The Walktatorship can bring to you.
>
> It begins outside, with a walk.

The question about which apps harm you leaves this screen, because it can only be answered two screens later. It moves to Rationed Apps.

## How it works

The text is:

> The Walktatorship wants you outside. There is fresh air there, and it has been asking about you.
>
> Trade some of your scrolling for walking, and do something good for yourself. Each walk earns time on the apps that you want to use less. When it is used up, they are blocked until you walk again. All other apps are always free.

All the details below it go: what each minute walked earns, what you start with, and what a ration is. The compulsory rest stays, because it is on from the start, but shorter:

> **Compulsory rest**
>
> After 45 minutes on those apps without a break, they are blocked for 5 minutes. Settings can change this.

## Rationed Apps, in the intro

The text above the list is:

> This is your moment to be true to yourself. Which apps do you want to use less? Only these will use your minutes.

And the smaller text below it:

> You can add more in Settings at any time. You can take one off only while you have more than 60 minutes left.

The old "Taking one off takes more than 60 minutes of screen time" sounds like a price.

## The website and the README

- "Be reborn" keeps its heading, and says: "Your first step toward the freedom and happiness it can bring to you."
- "Choose what harms you" becomes "Choose what to use less".
- The pictures of the first screen and of Rationed Apps are taken again, light and dark, and their descriptions no longer mention the stamp or harm.
- The README's description of the intro matches.

## Turned down

- Saying in the intro that minutes last 5 days and that a walk counts from 5 minutes. The details take the focus off going outside.
- A plainer text for How it works ("The next time you reach for your phone out of habit, go outside instead…") and a shorter one ("Less scrolling. More outside."). This one was chosen for being in character.
