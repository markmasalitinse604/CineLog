package ie.setu.utils

import java.time.Year

/** Validator for values (year, duration, rating, names length), all called methods return boolean. */
object Validation {
    /** Min possible year, first movie in history was in 1888 (Roundhay Garden Scene). */
    const val MIN_YEAR = 1888

    const val MAX_RUNTIME = 600

    const val MIN_RATING = 1

    const val MAX_RATING = 10

    const val MAX_NAME_LENGTH = 100

    const val MAX_DESCRIPTION_LENGTH = 200

    fun isValidName(text: String): Boolean = text.isNotBlank() && text.trim().length <= MAX_NAME_LENGTH

    fun isValidDescription(text: String): Boolean = text.trim().length <= MAX_DESCRIPTION_LENGTH

    /** Year validator, from 1888 to current year + 1 for announced movies. */
    fun isValidYear(year: Int, currentYear: Int = Year.now().value): Boolean = year in MIN_YEAR..currentYear + 1

    fun isValidRuntime(minutes: Int): Boolean = minutes in 1..MAX_RUNTIME

    fun isValidRating(rating: Int): Boolean = rating in MIN_RATING..MAX_RATING
}
