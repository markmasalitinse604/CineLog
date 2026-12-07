package ie.setu.services

/** Possible result of entry data. */
enum class EntryResult {
    SUCCESS,
    WATCHLIST_NOT_FOUND,
    MOVIE_NOT_FOUND,
    ENTRY_NOT_FOUND,
    ALREADY_IN_WATCHLIST,
    INVALID_RATING,
    RATING_REQUIRES_WATCHED
}
