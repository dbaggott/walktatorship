I found no problems, so I changed and committed nothing.

- **What was asked:** the section has both numbered steps with the right links. The address is written out in full, with the one-tap link beneath it. The section sits just above the footer, and the "Install it" link under the opening sentence jumps to it. The README is untouched.
- **Harm:** the change only adds HTML and CSS to the site, so there is no data or access to put at risk. The 404 and privacy pages don't use the new styles or the footer rule that was renamed.
- **Checks run:** `.github/site-check.py site` passes, and the Obtainium releases link returns 200.
- **Not checked:** I couldn't render the page because the sandbox blocked headless Chrome, so I judged the layout and dark mode from the CSS alone. I also didn't try the one-tap link on a phone.

{"problems": []}