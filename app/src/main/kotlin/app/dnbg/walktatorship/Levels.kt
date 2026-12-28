package app.dnbg.walktatorship

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.dnbg.walktatorship.counting.Attempt
import app.dnbg.walktatorship.counting.COUPON_MINUTES
import app.dnbg.walktatorship.counting.Challenge
import app.dnbg.walktatorship.counting.Goals
import app.dnbg.walktatorship.counting.LEVELS
import app.dnbg.walktatorship.counting.Ledger
import app.dnbg.walktatorship.counting.Level
import app.dnbg.walktatorship.counting.Numbers
import app.dnbg.walktatorship.counting.Result
import app.dnbg.walktatorship.counting.challengesAreOpen
import app.dnbg.walktatorship.counting.goingOn
import app.dnbg.walktatorship.counting.level
import app.dnbg.walktatorship.counting.levelNumbers
import app.dnbg.walktatorship.counting.mayMoveUp
import app.dnbg.walktatorship.counting.part
import app.dnbg.walktatorship.counting.progress
import app.dnbg.walktatorship.counting.walkedFor
import java.time.Duration
import java.time.Instant
import java.time.ZoneId

// What to aim for on the main screen, the levels screen, and the screen for
// having moved up.

/** What a minute earns: "4", or "1.5". */
fun rate(halves: Int): String = if (halves % 2 == 0) "${halves / 2}" else "${halves / 2}.5"

/** How long minutes last: "5 days", or "12 hours". */
@Composable
fun lasting(time: Duration): String {
    val hours = time.toHours().toInt()
    return if (hours % 24 == 0) {
        pluralStringResource(R.plurals.days, hours / 24, hours / 24)
    } else {
        pluralStringResource(R.plurals.hours, hours, hours)
    }
}

@Composable
private fun inShort(numbers: Numbers) =
    stringResource(R.string.numbers_in_short, rate(numbers.halvesPerMinute), lasting(numbers.lasts))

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
    pluralStringResource(R.plurals.gives_coupons, challenge.coupons, challenge.coupons)

@Composable
private fun Quiet(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun Goal(label: String, done: Int, asked: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp)) {
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Text(
                stringResource(R.string.of, done, asked),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        LinearProgressIndicator(
            progress = { done.toFloat() / asked },
            modifier = Modifier.fillMaxWidth(),
            drawStopIndicator = {},
        )
    }
}

@Composable
private fun GoalRows(done: Goals, asked: Goals) {
    Goal(stringResource(R.string.goal_days), done.days, asked.days)
    Goal(stringResource(R.string.goal_longest), done.longest, asked.longest)
    Goal(stringResource(R.string.goal_total), done.total, asked.total)
}

/** How the challenge that is going on stands. */
@Composable
private fun Standing(ledger: Ledger, attempt: Attempt, now: Instant) {
    val context = LocalContext.current
    val challenge = attempt.challenge
    val part = attempt.part(now)
    Goal(
        if (challenge.daily) {
            stringResource(R.string.walked_on_day, part.number, challenge.days)
        } else {
            stringResource(R.string.walked_in_challenge)
        },
        minOf(ledger.walkedFor(attempt, now), challenge.minutes),
        challenge.minutes,
    )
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

/**
 * What to aim for: below the top level its goals, and at the top the challenges
 * to pick from, or how the one that is going on stands.
 */
@Composable
fun NextUp(ledger: Ledger, now: Instant, moveUp: () -> Unit, start: (Challenge) -> Unit) {
    val level = ledger.level
    val attempt = ledger.goingOn
    val asked = LEVELS[level - 1].goals
    val done = ledger.progress(now, ZoneId.systemDefault())
    if (asked != null && done != null) {
        NextCard(Modifier.testTag("goals")) {
            Text(stringResource(R.string.to_reach, level + 1), style = MaterialTheme.typography.titleLarge)
            GoalRows(done, asked)
            if (ledger.mayMoveUp(now, ZoneId.systemDefault())) {
                Text(stringResource(R.string.level_open, level + 1), style = MaterialTheme.typography.titleMedium)
                Quiet(stringResource(R.string.level_open_text))
                MainButton(stringResource(R.string.move_up, level + 1), Modifier.fillMaxWidth(), moveUp)
            }
        }
    } else if (attempt != null) {
        NextCard(Modifier.testTag("standing")) {
            Text(title(attempt.challenge), style = MaterialTheme.typography.titleLarge)
            Standing(ledger, attempt, now)
            Quiet(gives(attempt.challenge))
        }
    } else {
        Column(Modifier.testTag("pick")) {
            Heading(stringResource(R.string.challenges), top = 4)
            Challenge.entries.forEach { ChallengeCard(ledger, it, now, { start(it) }, {}) }
        }
    }
}

@Composable
private fun NextCard(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(Modifier.padding(20.dp), Arrangement.spacedBy(12.dp), content = content)
    }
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
                shape = CircleShape,
                color = if (met) colors.primary else colors.surfaceContainerHighest,
                border = BorderStroke(2.dp, colors.primary).takeIf { day == today },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (met) {
                        Icon(painterResource(R.drawable.ic_check), null, Modifier.size(18.dp))
                    } else {
                        Text("$day", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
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
                pluralStringResource(R.plurals.got_coupons, attempt.challenge.coupons, attempt.challenge.coupons)
            } else {
                stringResource(R.string.nothing_lost)
            },
            style = MaterialTheme.typography.bodyMedium,
        )
        MainButton(stringResource(R.string.ok), act = seen)
    }
}

/** The coupons there are, and the button to use one. */
@Composable
private fun CouponCard(coupons: Int, use: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().testTag("coupons"),
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Row(Modifier.padding(20.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    pluralStringResource(R.plurals.coupons, coupons, coupons),
                    style = MaterialTheme.typography.titleMedium,
                )
                Quiet(stringResource(R.string.coupon_gives, COUPON_MINUTES))
            }
            FilledTonalButton(use) { Text(stringResource(R.string.use_coupon)) }
        }
    }
}

/** Celebrates a new level, and offers to save its coupon or use it now. */
@Composable
fun MovedUp(level: Int, save: () -> Unit, use: () -> Unit) {
    BackHandler(onBack = save)
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(32.dp)
            .testTag("movedUp"),
        Arrangement.Center,
        Alignment.CenterHorizontally,
    ) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
            Text(
                "$level",
                Modifier.padding(horizontal = 48.dp, vertical = 16.dp),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                style = MaterialTheme.typography.displayLarge,
            )
        }
        Text(
            stringResource(R.string.moved_up, level),
            Modifier.padding(top = 32.dp),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            inShort(LEVELS[level - 1].numbers),
            Modifier.padding(top = 12.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(R.string.moved_up_coupon, COUPON_MINUTES),
            Modifier.padding(top = 24.dp, bottom = 40.dp),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        MainButton(stringResource(R.string.save_coupon), Modifier.fillMaxWidth(), save)
        TextButton(use, Modifier.padding(top = 8.dp)) { Text(stringResource(R.string.use_now)) }
    }
}

/** All the levels, the coupons, and the challenges that the top level opens. */
@Composable
fun AllLevels(
    ledger: Ledger,
    now: Instant,
    useCoupon: () -> Unit,
    start: (Challenge) -> Unit,
    giveUp: () -> Unit,
) {
    val open = ledger.challengesAreOpen
    LazyColumn(
        Modifier.fillMaxSize().testTag("levels"),
        contentPadding = PaddingValues(start = SCREEN_EDGE, end = SCREEN_EDGE, bottom = 24.dp),
    ) {
        fun challenges() {
            item { Heading(stringResource(R.string.challenges)) }
            if (!open) {
                item {
                    Quiet(
                        stringResource(R.string.challenges_locked, LEVELS.size),
                        Modifier.padding(start = 4.dp, bottom = 12.dp),
                    )
                }
            }
            Challenge.entries.forEach { challenge ->
                item(key = challenge.name) {
                    ChallengeCard(ledger, challenge, now, { start(challenge) }, giveUp)
                }
            }
        }
        item { Title(stringResource(R.string.levels)) }
        // Where they can be taken on, they come first.
        if (open) {
            challenges()
            item { Heading(stringResource(R.string.all_levels)) }
        }
        itemsIndexed(LEVELS) { index, level -> LevelRow(index, level, ledger.level) }
        if (ledger.coupons > 0) {
            item { Box(Modifier.padding(top = 20.dp)) { CouponCard(ledger.coupons, useCoupon) } }
        }
        if (!open) challenges()
    }
}

@Composable
private fun LevelRow(index: Int, level: Level, reached: Int) {
    val number = index + 1
    val current = number == reached
    val (icon, label) = when {
        current -> R.drawable.ic_walk to R.string.level_current
        number < reached -> R.drawable.ic_check to R.string.level_passed
        else -> R.drawable.ic_lock to R.string.level_locked
    }
    val accent = if (number <= reached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    Row(
        Modifier.listRow(index, LEVELS.size).testTag("level $number").padding(horizontal = 20.dp, vertical = 14.dp),
        Arrangement.spacedBy(16.dp),
        Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
            Text(
                stringResource(R.string.level, number),
                style = MaterialTheme.typography.titleMedium,
                color = if (current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )
            Text(inShort(level.numbers), style = MaterialTheme.typography.bodyMedium)
            val goals = level.goals
            Quiet(
                if (goals == null) {
                    stringResource(R.string.top_level)
                } else {
                    stringResource(R.string.goals_in_short, goals.days, goals.longest, goals.total)
                },
            )
        }
        Icon(painterResource(icon), stringResource(label), Modifier.size(24.dp), tint = accent)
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

@Composable
private fun Heading(text: String, top: Int = 20) {
    Text(
        text,
        Modifier.padding(start = 4.dp, top = top.dp, bottom = 12.dp),
        style = MaterialTheme.typography.titleLarge,
    )
}

@Composable
private fun ChallengeCard(ledger: Ledger, challenge: Challenge, now: Instant, start: () -> Unit, giveUp: () -> Unit) {
    val attempt = ledger.goingOn?.takeIf { it.challenge == challenge }
    Card(
        Modifier.fillMaxWidth().padding(bottom = 12.dp),
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(Modifier.padding(20.dp), Arrangement.spacedBy(8.dp)) {
            Text(title(challenge), style = MaterialTheme.typography.titleMedium)
            Text(asks(challenge), style = MaterialTheme.typography.bodyMedium)
            Quiet(gives(challenge))
            if (attempt != null) {
                Standing(ledger, attempt, now)
                TextButton(giveUp, Modifier.align(Alignment.End)) { Text(stringResource(R.string.give_up)) }
            } else if (ledger.challengesAreOpen) {
                Button(
                    start,
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("start ${challenge.name}"),
                    enabled = ledger.goingOn == null,
                ) { Text(stringResource(R.string.start)) }
            }
        }
    }
}
