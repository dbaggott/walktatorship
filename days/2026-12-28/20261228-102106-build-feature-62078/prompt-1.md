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

# Your papers: permits, stamps and one look for the whole app (#43)

I want the whole app to feel like official papers issued by the Walktatorship. Levels become permits you apply for, coupons become ration stamps, and every screen gets the same look. The pictures use sample data. Where they and the words differ, the words count.

![Every screen: home, permits, stamps, walks, settings and a blocked app](/Users/dan/git/walktatorship/.factory/local/runs/20261228-102106-build-feature-62078/pictures/6ac98b76-d67c-4c4c-aff0-1b63794b48e8.png)

## The look

- Cream paper, forms with a double-ruled border, typewriter lettering for numbers and filled-in details, green official ink, square corners. Dark mode is the same papers at night.
- "The Walktatorship" with the footprints at the top of every screen.
- It covers everything, also the cards that ask for permissions, the dialogs and the screen that blocks an app.

![Dark mode, with all 8 permits held](/Users/dan/git/walktatorship/.factory/local/runs/20261228-102106-build-feature-62078/pictures/1bca9bc8-03d4-46d6-b73c-7e55e58eaa99.png)

## Five tabs: Home, Permits, Stamps, Walks, Settings

**Home**
- "Screen time allowance": the footprints where a passport photo would be, the minutes, and the graph as it works today. A small stamp marks minutes that came from a stamp.
- An empty graph says "Regular walks keep the Walktatorship happy."
- Below it, the application for the next permit. With permit 8, the challenges are here instead, as today.
- No stamps or counter at the top.

**Permits** takes the place of Levels, and "level" becomes "permit" everywhere. Permits you hold have a green Granted stamp, the current one says "in force", and later ones have a lock and say what they need.

**Stamps** has the sheet of stamps, the button to use one, and the challenges, with giving one up. Its icon is a postage stamp with a perforated edge and one footprint inside. The same shape marks a used stamp in the graph.

**Walks** is titled "Record of walks".

**Settings:** "Apps that use no minutes" becomes "App Exemptions".

## Applying for a permit

The card says "Application for permit 4", "In the last 7 days, the bearer has completed:", and three requirements, such as "4 walks", "1 walk of 20+ minutes" and "100 minutes of walking", each with a box that is checked once it is met and how far along it is.

All three count a rolling 7 days: today and the 6 days before it. Two walks on one day count as 2. As today, only walks since the current permit count. As walks get older, someone who qualified can stop qualifying. A permit that was granted is never taken away.

| Permit | Walks | One walk of at least | Minutes in all |
| --- | --- | --- | --- |
| 2 | 2 | 10 min | 40 |
| 3 | 3 | 15 min | 70 |
| 4 | 4 | 20 min | 100 |
| 5 | 5 | 30 min | 130 |
| 6 | 5 | 40 min | 150 |
| 7 | 6 | 45 min | 180 |
| 8 | 6 | 60 min | 210 |

What each permit earns, and how long minutes last, stays as it is for the levels.

**Apply** can always be pressed. It opens a declaration, with the number of the permit applied for:

> Are you confident in your application and do you attest all of your statements are factual?
>
> If your superiority is certified, you will need only 2 minutes of screen time for every minute walked.
>
> The Walktatorship does not revoke permits.

![The declaration](/Users/dan/git/walktatorship/.factory/local/runs/20261228-102106-build-feature-62078/pictures/dfa59846-ffb1-4192-b69e-0f45ff30ef38.png)

The buttons are "I attest" and "Withdraw". After "I attest", a stamp slams down on the application:

- **Denied**, in red, with a thud and two low notes. The requirements that aren't met flash red. The stamp then fades, so that they can apply again. On Permits, that permit shows the Denied stamp until it is granted, also after the app is closed.
- **Granted**, the same style in green, with a thud and a short fanfare. The new ration stamp then flies to the Stamps tab, which lights up with a ding, and the next application slides in. This replaces the screen that says you moved up.

The stamps say only "Granted" or "Denied". Sounds stay off when the phone is silenced, and nothing moves when the phone's animations are off.

![Denied, on the application and on Permits](/Users/dan/git/walktatorship/.factory/local/runs/20261228-102106-build-feature-62078/pictures/300caa23-90b5-4ffb-9fe4-0668f48927a8.png)

![Granted, with the new ration stamp on its way to the Stamps tab](/Users/dan/git/walktatorship/.factory/local/runs/20261228-102106-build-feature-62078/pictures/d30a4496-d2bd-41c6-b69b-80b4dc048be6.png)

## Ration stamps

They replace coupons, are called "stamps", and are modelled on the wartime ration books in the photos. Each gives 30 minutes, as a coupon did. There are two kinds:

- **Green, for permits:** footprints between ruled edges, above a serial letter and "30".
- **Black, for challenges:** "30" and "SCREEN" on their side, like the Coffee stamps.

They are on a perforated sheet, six to a row, and fill their boxes. Empty boxes complete the row. "Use a stamp" asks first, as today, then tears off the last one with a sound. Coupons people already have become green stamps.

The number of stamps for a permit or a challenge stays the same.

![A wartime ration book, the model for the green stamps and the sheet](/Users/dan/git/walktatorship/.factory/local/runs/20261228-102106-build-feature-62078/pictures/d8a9d50a-cf7c-46f0-9a05-272bc96a7ec5.png)

![Coffee stamps, the model for the black ones](/Users/dan/git/walktatorship/.factory/local/runs/20261228-102106-build-feature-62078/pictures/be434cd7-d2d4-49a1-b07a-1cb968c74f22.png)

## Other screens

**A blocked app:** "Your papers are not in order", "Instagram is blocked. The bearer has no screen time left.", and "Go for a walk of at least 5 minutes to earn more." The buttons stay, with "Use a stamp for 30 minutes".

**Adding an exemption with 60 minutes or less** opens this, with a red Denied stamp and the button "Understood". It replaces the text that shows under the button today:

> **Request for an exemption**
>
> Exemptions are for those with more than 60 minutes of screen time. You have 39.
>
> The Walktatorship suggests a walk.

![A request for an exemption, denied](/Users/dan/git/walktatorship/.factory/local/runs/20261228-102106-build-feature-62078/pictures/9a354a60-aeba-4977-8f1b-56821d23b5dc.png)

## What I turned down

- Medals or a trail of footprints for moving up: the permit has more character.
- A gold seal, an ink seal or an engraved stamp for Granted: it should match Denied.
- Brass tokens, banknotes and cut-out coupons: ration stamps fit the papers.
- A counter of coupons or stamps at the top of Home.
