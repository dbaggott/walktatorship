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