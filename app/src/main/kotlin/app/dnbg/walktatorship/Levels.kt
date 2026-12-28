package app.dnbg.walktatorship

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.dnbg.walktatorship.counting.Attempt
import app.dnbg.walktatorship.counting.COUPON_MINUTES
import app.dnbg.walktatorship.counting.Challenge
import app.dnbg.walktatorship.counting.Goals
import app.dnbg.walktatorship.counting.LEVELS
import app.dnbg.walktatorship.counting.Ledger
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

// The level and its goals on the main screen, the list of levels and
// challenges, and the screen for having moved up.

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

/** The level, its goals and how far along they are. A tap leads to all the levels. */
@Composable
fun LevelCard(ledger: Ledger, now: Instant, seeAll: () -> Unit, moveUp: () -> Unit) {
    val level = ledger.level
    val attempt = ledger.goingOn
    val numbers = attempt?.challenge?.replacing(ledger.levelNumbers) ?: ledger.levelNumbers
    Card(
        onClick = seeAll,
        modifier = Modifier.fillMaxWidth().testTag("level"),
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(Modifier.padding(20.dp), Arrangement.spacedBy(12.dp)) {
            Column {
                Text(stringResource(R.string.level, level), style = MaterialTheme.typography.titleLarge)
                Quiet(inShort(numbers))
            }
            val asked = LEVELS[level - 1].goals
            val done = ledger.progress(now, ZoneId.systemDefault())
            if (asked != null && done != null) {
                GoalRows(done, asked)
                if (ledger.mayMoveUp(now, ZoneId.systemDefault())) {
                    Text(stringResource(R.string.level_open, level + 1), style = MaterialTheme.typography.titleMedium)
                    val next = LEVELS[level].numbers
                    Quiet(stringResource(R.string.level_open_text, rate(next.halvesPerMinute), lasting(next.lasts)))
                    MainButton(stringResource(R.string.move_up, level + 1), Modifier.fillMaxWidth(), moveUp)
                }
            } else if (attempt != null) {
                Text(title(attempt.challenge), style = MaterialTheme.typography.titleMedium)
                Standing(ledger, attempt, now)
            } else {
                Quiet(stringResource(R.string.top_level))
            }
            Text(
                stringResource(if (ledger.challengesAreOpen) R.string.see_challenges else R.string.see_levels),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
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
fun CouponCard(coupons: Int, use: () -> Unit) {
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

/** All the levels, and the challenges that the top one opens. */
@Composable
fun AllLevels(ledger: Ledger, now: Instant, takeOn: (Challenge) -> Unit, giveUp: () -> Unit, back: () -> Unit) {
    var starting by rememberSaveable { mutableStateOf<Challenge?>(null) }
    var givingUp by rememberSaveable { mutableStateOf(false) }
    val open = ledger.challengesAreOpen

    BackHandler(onBack = back)
    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
            IconAction(R.drawable.ic_back, stringResource(R.string.back), act = back)
        }
        LazyColumn(
            Modifier.fillMaxSize().testTag("levels"),
            contentPadding = PaddingValues(start = SCREEN_EDGE, end = SCREEN_EDGE, bottom = 32.dp),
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
                        ChallengeCard(ledger, challenge, now, { starting = challenge }, { givingUp = true })
                    }
                }
            }
            // Where they can be taken on, they come first.
            if (open) challenges()
            item { Heading(stringResource(R.string.levels)) }
            itemsIndexed(LEVELS) { index, level ->
                val number = index + 1
                val current = number == ledger.level
                Column(
                    Modifier.listRow(index, LEVELS.size).padding(horizontal = 20.dp, vertical = 14.dp),
                    Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        when {
                            current -> stringResource(R.string.level_current, number)
                            number < ledger.level -> stringResource(R.string.level_passed, number)
                            else -> stringResource(R.string.level, number)
                        },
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
            }
            if (!open) challenges()
        }
    }

    starting?.let { challenge ->
        AskDialog(
            title = title(challenge),
            text = "${asks(challenge)} ${gives(challenge)}",
            confirm = stringResource(R.string.start),
            close = { starting = null },
        ) {
            starting = null
            takeOn(challenge)
        }
    }
    if (givingUp && ledger.goingOn != null) {
        AskDialog(
            title = stringResource(R.string.give_up_title),
            text = stringResource(R.string.give_up_text),
            confirm = stringResource(R.string.give_up),
            close = { givingUp = false },
            destructive = true,
        ) {
            givingUp = false
            giveUp()
        }
    }
}

@Composable
private fun Heading(text: String) {
    Text(
        text,
        Modifier.padding(start = 4.dp, top = 20.dp, bottom = 12.dp),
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
