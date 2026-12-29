The change does what was asked, and I found nothing that could lose data, let anyone in, or break what people rely on. What a sacrifice does, the confirmation question, Home and the blocked-app screen are unchanged.

I found one fault and repaired it in commit `1df51aa`. With large text, "15 minutes" and "30 minutes" were cut off in the dial, even on a 411 dp phone. The fitted size was shrunk in sp, and Android enlarges small sp values more than large ones. The size is now shrunk in pixels and converted back.

After the repair, neither length overflowed at any of 7 widths (280–411 dp) and 6 text sizes (1.0–2.0), and the unit tests pass. These are renders on this computer, not on a phone. I removed my temporary test.

{"problems": []}