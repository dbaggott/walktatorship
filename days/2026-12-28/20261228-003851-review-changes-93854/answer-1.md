The change does what was asked, and I found nothing in it that would lose data, let anyone in, or break what people rely on. The counting rules are unchanged; the only addition is that each walk now keeps its step count.

I fixed one small drawing bug and committed it (`e483905`). When three bars stacked up over a star or ticket, the top bar was drawn over the one below it. It is now lifted clear (`Display.kt`).

The unit tests and lint pass with that fix. I added no test for it, and I didn't see it on a screen; I found it by working through the layout code. I also couldn't open the two design pictures, so I judged against the written request only.

{"problems": []}