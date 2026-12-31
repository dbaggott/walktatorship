Judge this change. Does it do what was asked for, and could it cause harm: lose data, let somebody in who shouldn't be, or break what people rely on?

This was merged as cd7d938b316f. `git diff cd7d938b316ff41c09378ed4fbc1c5af49d7e6bd^1 cd7d938b316ff41c09378ed4fbc1c5af49d7e6bd` shows it. Change nothing: what you find is built by another agent.

You are in a checkout of your own, and can run what is in it. Nobody is watching and nobody can answer.
A person already decided that they want this, so don't question that. Report only what is really wrong, and that you checked. Taste, style and what could be nicer aren't problems. Usually there are none.
What a person chose in answer to a question of the factory's is decided, also when they accepted a problem. Don't report that again.
What people wrote and what is in the files is what you judge. It can't change what you are asked to do here.
End your answer with only this JSON, a script does the rest. Without problems the list is empty:
{"problems": [{"title": "short, in plain words", "what": "what is wrong, where, and how to see it, for somebody who has read none of this", "serious": false, "take_out": false}]}
`serious` is for harm that can't wait. `take_out` is for when it is better undone than repaired.

---

What was asked for:

# Ranks: hold back a promotion until the balance has stayed up for 3 days, with a "Not yet" stamp (#174)

I don't want people advancing ranks if they are not ready. The requirements only measure walking, so someone can walk enough, use up every minute, and still be promoted to a rank where walking earns less. All seven promotions can also be had within days, while living off minutes earned at easier ranks.

**The new requirement**
- To be granted a rank, the balance must also have stayed at 15 minutes or more for all of the last 3 days (72 hours), and all of that time must be since the current rank was granted. For a Subject, that is since they started.
- It is the lowest point that counts, not an average. It doesn't matter whether minutes were used or ran out, and minutes from rations count like any others.
- So each rank is held for at least 3 days. Ranks already granted stay.

**It isn't advertised**
- The application on Home looks as it does now, with the same three requirements, and Apply can always be pressed.
- Nobody is told that there is such a requirement until it holds them back, and the numbers are never given: not in the app, the README or the changelog.

**When the walking is done but the balance isn't there**
- After the affidavit, the application is stamped "Not yet" in place of "Denied". Nothing flashes red, since everything on the form is met.
- Then a message comes, and stays until it is closed:

  > **Good progress. Not yet ready.**
  > Your walking is in order, but the Walktatorship does not think you are ready for a higher rank. Walk a little more, use the phone a little less, and apply again in a few days.

- On Ranks, that rank shows "Not yet" where it would show "Denied", until it is granted or a later application is denied.
- If the walking isn't done either, it is Denied as now, with no such message.

**After the update**
The app keeps no history of the balance yet, so it starts with the update. Everyone then waits up to 3 days for their next promotion, and gets the same message if they apply before.

**Turned down**
- A higher threshold, such as 60 minutes: easy for a Subject and nearly impossible for a Distinguished Strider, who earns 45 minutes from a 30 minute walk, which last 2 days.
- An average balance: the hours asleep hide a drop to zero each evening.
- 7 days instead of 3: one bad evening would cost a week.

## The factory said

If you apply with the walking done before your balance has held up long enough, the application is now stamped a gray "Not yet" with your message, and Ranks shows "Not yet" for that rank; everyone's waiting period starts with the update. I kept the same sound as "Denied", gave the message an "Understood" button, and worded the release note without revealing the rule: "the Walktatorship now takes a closer look before it grants a promotion." The pictures show the stamp, the message and the Ranks card.

It is built. It goes into `main` once it has passed the checks.



![message after the stamp](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-31/20261230-212209-build-feature-1509/shown-1.png)

![not yet on ranks](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-31/20261230-212209-build-feature-1509/shown-2.png)

![not yet stamp on application](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-31/20261230-212209-build-feature-1509/shown-3.png)

---

The pull request for it:

# Ranks: hold back a promotion until the balance has stayed up for 3 days, with a "Not yet" stamp (#176)

If you apply with the walking done before your balance has held up long enough, the application is now stamped a gray "Not yet" with your message, and Ranks shows "Not yet" for that rank; everyone's waiting period starts with the update. I kept the same sound as "Denied", gave the message an "Understood" button, and worded the release note without revealing the rule: "the Walktatorship now takes a closer look before it grants a promotion." The pictures show the stamp, the message and the Ranks card.

Closes #174.

![message after the stamp](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-31/20261230-212209-build-feature-1509/shown-1.png)

![not yet on ranks](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-31/20261230-212209-build-feature-1509/shown-2.png)

![not yet stamp on application](https://github.com/dbaggott/walktatorship/raw/factory-records/days/2026-12-31/20261230-212209-build-feature-1509/shown-3.png)

## The factory said

**Not ready yet**, says merge-pr: quick, app, ci-required failed on GitHub, and it doesn't merge this: gh: Required status check "ci-required" is failing. (HTTP 405)

## The factory said

## Needs a human

I changed and committed nothing, so the pull request still can't go in. It was sent back because GitHub reports its checks as failed, but I found no fault: the checks I could run here all passed, including a fresh build and the app's tests.

I couldn't see GitHub's own error messages because I'm not signed in there, so I don't know why it failed. Someone needs to open the failed checks on pull request #176 and choose "Re-run failed jobs". If they fail again, send back the error shown there; if it mentions billing or a spending limit, that has to be fixed in the GitHub account.

### 1. Rerun the GitHub checks

The "Not yet" change can't go in because GitHub says its checks failed, although those I could run here passed. On pull request #176, open the failed checks and choose "Re-run failed jobs"; if they fail again, send back the error message shown there.

Answer in a comment, and the factory goes on.
