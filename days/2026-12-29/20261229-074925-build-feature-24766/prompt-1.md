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

# Exempt meeting and work chat apps from the start (#98)

Meeting and work chat apps should use no minutes from the start, as maps, music, Signal and texting do. A call or a message from work shouldn't cost screen time, or be blocked when there are no minutes left.

Exempt from the start:

- Zoom Workplace: `us.zoom.videomeetings`
- Google Meet: `com.google.android.apps.tachyon`
- Google Chat: `com.google.android.apps.dynamite`
- Slack: `com.Slack`
- Microsoft Teams: `com.microsoft.teams`
- Webex: `com.cisco.wx2.android`
- GoTo: `com.logmein.gotoconnect`
- RingCentral: `com.glip.mobile`
- Zoho Meeting: `com.zoho.meeting`
- Zoho Cliq: `com.zoho.chat`
- Jitsi Meet: `org.jitsi.meet`
- Mattermost: `com.mattermost.rn`
- Rocket.Chat: `chat.rocket.android`
- Zulip: `com.zulipmobile`
- WhatsApp: `com.whatsapp`
- WhatsApp Business: `com.whatsapp.w4b`

They can be taken off under App Exemptions like the others that are exempt from the start. Phones that already have Walktatorship get them with the update, but an app that a person took off the list stays off.

Personal messengers other than Signal and WhatsApp, such as Telegram, Messenger and Discord, still use minutes, and so does email.

The README and the text that asks for usage access both list what is exempt. They should mention meeting and work chat apps too.
