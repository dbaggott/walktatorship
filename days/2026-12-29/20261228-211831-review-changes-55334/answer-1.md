I found no real problems: the change does what was asked, and I saw nothing that loses data, lets someone in or breaks existing behaviour.

- **The reviewer's repair:** it shrinks the large figures by their size on screen rather than by their `sp` value, which is correct with large text. I rendered the card at three widths (280, 328 and 380 dp) and three text sizes (1.0, 1.3 and 2.0). In the pictures I opened, including the narrowest at the largest text, nothing was cut off or overlapped.
- **Tests:** all passed, in a temporary copy of the project that also held my render test.
- **What stays:** the question before a sacrifice, the text shown when sacrifices can't be accepted, and Home during a sacrifice keep their old wording and code.
- **Limit:** these were renders on this computer, not a phone, and I didn't look at dark mode.

My first attempt to make the temporary copy failed and aimed it at `/`. The system refused the writes, and the spot checks I made there found nothing. The temporary copy from the second attempt is deleted, and the checkout is unchanged.

{"problems": []}