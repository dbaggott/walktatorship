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

# App icon: a brass footprint with a star, on green sunrays (#91)

The app icon should be the one marked "Chosen: C": a flat brass footprint with a star on it, on green sunrays. It replaces the Citizen pin that https://github.com/dbaggott/walktatorship/issues/57 made the icon.

![The icon now, and the chosen one, large and at home screen size](/Users/dan/git/walktatorship/.factory/local/runs/20261228-210737-build-feature-51932/pictures/5cf3c546-ec19-4dc4-a82e-3db330fff4e7.png)

**Why:** "the application icon needs polish. it should look modern. it does not need to match the rank exactly"

- Build it as drawn: same shapes, same colors, flat, no rim, no shading.
- The rays fill the whole icon, whatever shape the phone cuts it to. The footprint is never cut off.
- For Android's themed icons, in one color, use the same footprint with the star cut out of it, without the rays.
- Only the app icon changes. The Citizen pin and the other pins in the app stay as they are.

**Turned down:** A (two footprints in stride), B (one footprint on red), and C1 and C2, which are C with macOS-style light and shadow. After seeing those: "As it was, plain c".

![The four that were turned down](/Users/dan/git/walktatorship/.factory/local/runs/20261228-210737-build-feature-51932/pictures/c7484161-c41b-4e57-bfb1-9d16b9ea9c97.png)

The drawing, on Android's 108 by 108 icon canvas, of which the middle 72 show:

```svg
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 108 108">
<rect width="108" height="108" fill="#1D4D34"/>
<path d="M54,54L39.44,-75.18L68.56,-75.18zM54,54L96.94,-68.70L123.16,-56.07zM54,54L145.92,-37.92L164.07,-15.16zM54,54L176.70,11.06L183.18,39.44zM54,54L183.18,68.56L176.70,96.94zM54,54L164.07,123.16L145.92,145.92zM54,54L123.16,164.07L96.94,176.70zM54,54L68.56,183.18L39.44,183.18zM54,54L11.06,176.70L-15.16,164.07zM54,54L-37.92,145.92L-56.07,123.16zM54,54L-68.70,96.94L-75.18,68.56zM54,54L-75.18,39.44L-68.70,11.06zM54,54L-56.07,-15.16L-37.92,-37.92zM54,54L-15.16,-56.07L11.06,-68.70z" fill="#286443"/>
<g transform="translate(54 55.2) rotate(0) scale(1.12 1.12)" stroke-width="1.6" stroke-linejoin="round">
<path d="M-1,-24C7,-24 10.6,-17.5 10,-9.5C9.6,-3.5 6.8,0 6.4,5L-6.2,5C-6.6,0 -9.4,-4 -10,-10C-10.7,-18 -7,-24 -1,-24z" fill="#E9C15A" stroke="#E9C15A"/>
<path d="M-6,9.5L6.2,9.5C6.8,16.5 5,21 0.1,21C-4.8,21 -6.6,16.5 -6,9.5z" fill="#E9C15A" stroke="#E9C15A"/>
<path d="M0.00,-16.60L1.63,-12.24L6.28,-12.04L2.64,-9.14L3.88,-4.66L0.00,-7.23L-3.88,-4.66L-2.64,-9.14L-6.28,-12.04L-1.63,-12.24z" fill="#1D4D34"/>
</g>
</svg>
```
