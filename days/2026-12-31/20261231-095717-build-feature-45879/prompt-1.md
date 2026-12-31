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

# Website: show a preview when someone shares a link to it (#192)

A link to the website shows no preview on LinkedIn, because its pages have no Open Graph tags. Links to it should show a picture, a title and a description there and wherever else links are previewed.

- On the home page, add the tags for the title, the description, the address, the type, the site's name and the picture, with the picture's size and alt text. The title is 'The Walktatorship', and the description is the same as the page's own.
- Ask for the large picture on X too (`twitter:card` set to `summary_large_image`).
- Do the same on the privacy page, with its own title, description and address, and the same picture.
- Addresses in the tags are written out in full, starting with https://walktatorship.dnbg.app/.

Use the attached picture as it is. It is a PNG of 1200 by 630. Nothing that people see on the pages themselves changes.

![The preview picture: the app's name and what it does, beside its Home screen](/Users/dan/git/walktatorship/.factory/local/runs/20261231-095717-build-feature-45879/pictures/11c67635-1ffe-42a1-aec1-f9c001779d87.png)
