package ie.setu.ui

import ie.setu.services.EntryResult

/** All types of messages to user (success, error, info), easy to reuse. */
object Messages {
    fun success(message: String) = println(message)

    fun error(message: String) = println("Error: $message")

    fun info(message: String) = println(message)

    fun header(title: String) = println("\n===== $title =====")

    fun describe(result: EntryResult): String = when (result) {
        EntryResult.SUCCESS -> "Done."
        EntryResult.WATCHLIST_NOT_FOUND -> "There is no watchlist with that id."
        EntryResult.MOVIE_NOT_FOUND -> "There is no movie with that id."
        EntryResult.ENTRY_NOT_FOUND -> "That movie is not in this watchlist."
        EntryResult.ALREADY_IN_WATCHLIST -> "That movie is already in this watchlist."
        EntryResult.INVALID_RATING -> "Rating must be between 1 and 10."
        EntryResult.RATING_REQUIRES_WATCHED -> "Only watched movies can be rated."
    }

    fun report(result: EntryResult) {
        if (result == EntryResult.SUCCESS) success(describe(result)) else error(describe(result))
    }
}
