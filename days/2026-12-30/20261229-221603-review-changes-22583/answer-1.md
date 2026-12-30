I found no problems, so I changed and committed nothing.

**Does it do what was asked?** The change speeds up the dashboard in four ways:
- It compresses large responses.
- It reads run records, numbers and history once instead of repeatedly.
- It asks GitHub about edits in batches.
- It fetches merged pull requests alongside everything else.

It records commit `9714345` in `factory.toml`. The comparison against a week earlier, which your project chose, is unchanged.

**Could it cause harm?** I found none in what I checked:
- **Who is listened to:** the batched edit lookup applies the same rule as before. With a fake GitHub, 250 items went out in batches of 100, 100 and 50.
- **Agent backlog:** the new shortcut for counting unseen commits matched git's own answer in the cases I sampled from this repository's history.
- **What gets started:** only the dashboard's data gathering uses the parallel fetch. The loop that decides what to start still reads in the old order.
- **Release command:** it uses the same data gathering. It reads commit history from a copy refreshed before the parallel fetch, so it shouldn't miss reviews for those commits.

**Not checked:** I couldn't compare the change with the upstream factory, because there is no GitHub login here. So I haven't confirmed that it matches commit `9714345` or that nothing from that commit was left out. I also didn't run the dashboard against real GitHub or time the speed-up.

{"problems": []}