The change does what was asked, and I found nothing that could cause harm.

- **Words:** all four new texts match the request. The first privacy text, the health sentence (with "Companies that collect data about your health are creepy." kept before it), the closing secret and the rest explanation are right. The texts on what is recorded and on the network are unchanged.
- **Behaviour:** only string values and one changelog fragment change, so no data, access or rest logic is touched. "The time below" is correct, because the time dial sits directly under the explanation in `Rest.kt`.
- **Other uses:** the tests refer to these strings by resource ID, not by their wording, and I found no leftover copies of the old privacy sentences. The README's description of the rest still matches how it behaves.

I didn't build the app or run the tests, and there were no pictures in this checkout to look at. I made no commits.

{"problems": []}