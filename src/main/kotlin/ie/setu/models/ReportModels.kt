package ie.setu.models

private const val PERCENT = 100

/** Movie with status and rating for fancy output. */
data class WatchlistItem(val entry: WatchlistEntry, val movie: Movie)

/** Stats of list, number of movies, statuses, total duration, how much left to watch, average rating. */
data class WatchlistSummary(
    val watchlist: Watchlist,
    val totalMovies: Int,
    val countByStatus: Map<WatchStatus, Int>,
    val totalRuntimeMinutes: Int,
    val remainingRuntimeMinutes: Int,
    val averageRating: Double?
) {
    val completionPercent: Int
        get() = if (totalMovies == 0) 0 else countByStatus.getValue(WatchStatus.WATCHED) * PERCENT / totalMovies
}

/** Movie with average of all ratings it has received. */
data class RatedMovie(val movie: Movie, val averageRating: Double, val ratingCount: Int)
