package app.dnbg.walktatorship

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource

/** What a rank is called, what is said of it, and its lapel pin. */
enum class Rank(@param:StringRes val title: Int, @param:StringRes val line: Int, @param:DrawableRes val pin: Int) {
    SUBJECT(R.string.rank_subject, R.string.rank_subject_line, R.drawable.pin_subject),
    RESIDENT(R.string.rank_resident, R.string.rank_resident_line, R.drawable.pin_resident),
    CITIZEN(R.string.rank_citizen, R.string.rank_citizen_line, R.drawable.pin_citizen),
    GOOD_NEIGHBOR(R.string.rank_good_neighbor, R.string.rank_good_neighbor_line, R.drawable.pin_good_neighbor),
    MODEL_CITIZEN(R.string.rank_model_citizen, R.string.rank_model_citizen_line, R.drawable.pin_model_citizen),
    PUBLIC_PACESETTER(R.string.rank_public_pacesetter, R.string.rank_public_pacesetter_line, R.drawable.pin_public_pacesetter),
    DISTINGUISHED_STRIDER(R.string.rank_distinguished_strider, R.string.rank_distinguished_strider_line, R.drawable.pin_distinguished_strider),
    HERO_OF_THE_PEOPLE(R.string.rank_hero_of_the_people, R.string.rank_hero_of_the_people_line, R.drawable.pin_hero_of_the_people),
}

/** The rank that goes with a number from 1, in the order of the counting's PERMITS. */
fun rank(number: Int): Rank = Rank.entries[number - 1]

/** The lapel pin of [rank]. It stands beside its name, so it says nothing itself. */
@Composable
fun Pin(rank: Rank, modifier: Modifier = Modifier, faded: Boolean = false) {
    Image(painterResource(rank.pin), null, if (faded) modifier.alpha(0.3f) else modifier)
}
