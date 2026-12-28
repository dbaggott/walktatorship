package app.dnbg.walktatorship

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import app.dnbg.walktatorship.counting.Attempt
import app.dnbg.walktatorship.counting.Challenge
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.Result
import app.dnbg.walktatorship.counting.challengesAreOpen
import app.dnbg.walktatorship.counting.goingOn
import app.dnbg.walktatorship.counting.part
import app.dnbg.walktatorship.counting.walkedFor
import java.time.Duration
import java.time.Instant

// The challenges, on the Stamps screen, and on the main screen with the last permit.

@Composable
private fun title(challenge: Challenge) = stringResource(
    when (challenge) {
        Challenge.HALF_PAY -> R.string.half_pay
        Challenge.USE_IT_TODAY -> R.string.use_it_today
        Challenge.EVERY_DAY -> R.string.every_day
    },
)

@Composable
private fun asks(challenge: Challenge) = stringResource(
    when (challenge) {
        Challenge.HALF_PAY -> R.string.half_pay_asks
        Challenge.USE_IT_TODAY -> R.string.use_it_today_asks
        Challenge.EVERY_DAY -> R.string.every_day_asks
    },
)

@Composable
private fun gives(challenge: Challenge) =
    pluralStringResource(R.plurals.gives_stamps, challenge.stamps, challenge.stamps)

/** How the challenge that is going on stands. */
@Composable
private fun Standing(ledger: Ledger, attempt: Attempt, now: Instant) {
    val context = LocalContext.current
    val challenge = attempt.challenge
    val part = attempt.part(now)
    val done = minOf(ledger.walkedFor(attempt, now), challenge.minutes)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp)) {
            Text(
                if (challenge.daily) {
                    stringResource(R.string.walked_on_day, part.number, challenge.days)
                } else {
                    stringResource(R.string.walked_in_challenge)
                },
                Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                stringResource(R.string.of, done, challenge.minutes),
                style = MaterialTheme.typography.bodyMedium.typed(),
                color = MaterialTheme.colorScheme.primary,
            )
        }
        LinearProgressIndicator(
            progress = { done.toFloat() / challenge.minutes },
            modifier = Modifier.fillMaxWidth(),
            strokeCap = StrokeCap.Butt,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
    }
    if (challenge.daily) Days(ledger, attempt, part.number)
    Quiet(
        when {
            now >= attempt.until -> stringResource(R.string.last_steps)
            challenge.daily -> stringResource(
                R.string.day_ends,
                dayAndTime(context, part.until, now),
                dayAndTime(context, attempt.until, now),
            )
            else -> stringResource(R.string.challenge_ends, dayAndTime(context, attempt.until, now))
        },
    )
}

/** Each day of a daily challenge: those walked enough are checked, and today's is ringed. */
@Composable
private fun Days(ledger: Ledger, attempt: Attempt, today: Int) {
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
        for (day in 1..attempt.challenge.days) {
            val start = attempt.from + Duration.ofDays(day - 1L)
            val met = ledger.walkedFor(attempt, start) >= attempt.challenge.minutes
            val label = stringResource(
                when {
                    met -> R.string.day_done
                    day == today -> R.string.day_today
                    else -> R.string.day_ahead
                },
                day,
            )
            val colors = MaterialTheme.colorScheme
            Surface(
                Modifier.size(32.dp).testTag("day $day").clearAndSetSemantics { contentDescription = label },
                color = if (met) colors.primary else colors.surfaceContainerHighest,
                border = BorderStroke(2.dp, colors.primary).takeIf { day == today },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (met) {
                        Icon(painterResource(R.drawable.ic_check), null, Modifier.size(18.dp))
                    } else {
                        Text("$day", style = MaterialTheme.typography.labelLarge.typed())
                    }
                }
            }
        }
    }
}

/** The challenge that is going on, with how it stands. */
@Composable
fun StandingCard(ledger: Ledger, attempt: Attempt, now: Instant, modifier: Modifier = Modifier) {
    Form(modifier) {
        Text(title(attempt.challenge), style = MaterialTheme.typography.titleLarge)
        Standing(ledger, attempt, now)
        Quiet(gives(attempt.challenge))
    }
}

/** A challenge to take on, or the one going on, which [giveUp] is offered for if it isn't null. */
@Composable
fun ChallengeCard(
    ledger: Ledger,
    challenge: Challenge,
    now: Instant,
    start: () -> Unit,
    giveUp: (() -> Unit)? = null,
) {
    val attempt = ledger.goingOn?.takeIf { it.challenge == challenge }
    Form(Modifier.padding(bottom = 12.dp), spacing = 8.dp) {
        Text(title(challenge), style = MaterialTheme.typography.titleMedium)
        Text(asks(challenge), style = MaterialTheme.typography.bodyMedium)
        Quiet(gives(challenge))
        if (attempt != null) {
            Standing(ledger, attempt, now)
            if (giveUp != null) {
                QuietButton(stringResource(R.string.give_up), Modifier.align(Alignment.End), giveUp)
            }
        } else if (ledger.challengesAreOpen) {
            MainButton(
                stringResource(R.string.start),
                Modifier.fillMaxWidth().testTag("start ${challenge.name}"),
                enabled = ledger.goingOn == null,
                act = start,
            )
        }
    }
}

/** How a challenge that has ended went, until a person has seen it. */
@Composable
fun OutcomeCard(attempt: Attempt, seen: () -> Unit) {
    val done = attempt.result == Result.DONE
    val name = title(attempt.challenge)
    AskCard(
        stringResource(if (done) R.string.challenge_done else R.string.challenge_failed, name),
        Modifier.testTag("outcome"),
    ) {
        Text(
            if (done) {
                pluralStringResource(R.plurals.got_stamps, attempt.challenge.stamps, attempt.challenge.stamps)
            } else {
                stringResource(R.string.nothing_lost)
            },
            style = MaterialTheme.typography.bodyMedium,
        )
        MainButton(stringResource(R.string.ok), act = seen)
    }
}

/** Asks before a challenge is started. */
@Composable
fun StartChallengeDialog(challenge: Challenge, close: () -> Unit, start: () -> Unit) {
    AskDialog(
        title = title(challenge),
        text = "${asks(challenge)} ${gives(challenge)}",
        confirm = stringResource(R.string.start),
        close = close,
        act = start,
    )
}
