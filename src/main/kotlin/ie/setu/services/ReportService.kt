package ie.setu.services

import ie.setu.models.Movie
import ie.setu.models.RatedMovie
import ie.setu.models.WatchStatus
import ie.setu.models.WatchlistSummary

/** Build a reports from 3 services, read-only. */
class ReportService(
    private val movieService: MovieService,
    private val watchlistService: WatchlistService,
    private val entryService: WatchlistEntryService
) {

    /** Stats of one list, return null if dont exist. */
    fun watchlistSummary(watchlistId: Int): WatchlistSummary? {
        val watchlist = watchlistService.findById(watchlistId) ?: return null
        val listItems = entryService.itemsInWatchlist(watchlistId)
        val ratings = listItems.mapNotNull { it.entry.rating }
        return WatchlistSummary(
            watchlist = watchlist,
            totalMovies = listItems.size,
            countByStatus = WatchStatus.entries.associateWith { status ->
                listItems.count { it.entry.status == status }
            },
            totalRuntimeMinutes = listItems.sumOf { it.movie.runtimeMinutes },
            remainingRuntimeMinutes = listItems
                .filter { it.entry.status in STILL_TO_WATCH }
                .sumOf { it.movie.runtimeMinutes },
            averageRating = if (ratings.isEmpty()) null else ratings.average()
        )
    }

    /** The best movies by rating, sorting by alphabet with same rating. */
    fun topRatedMovies(limit: Int = DEFAULT_LIMIT): List<RatedMovie> = ratingsByMovie()
        .map { (movie, ratings) -> RatedMovie(movie, ratings.average(), ratings.size) }
        .sortedWith(compareByDescending<RatedMovie> { it.averageRating }.thenBy { it.movie.title })
        .take(limit)

    fun moviesNotInAnyWatchlist(): List<Movie> =
        movieService.findAll().filter { entryService.entriesForMovie(it.id).isEmpty() }

    fun droppedMovies(): List<Movie> {
        val droppedIds = entryService.findAll().filter { it.status == WatchStatus.DROPPED }.map { it.movieId }.toSet()
        return movieService.findAll().filter { it.id in droppedIds }
    }

    private fun ratingsByMovie(): Map<Movie, List<Int>> = entryService.findAll()
        .mapNotNull { entry ->
            val rating = entry.rating ?: return@mapNotNull null
            movieService.findById(entry.movieId)?.let { movie -> movie to rating }
        }
        .groupBy({ it.first }, { it.second })

    private companion object {
        const val DEFAULT_LIMIT = 5
        val STILL_TO_WATCH = setOf(WatchStatus.PLANNED, WatchStatus.WATCHING)
    }
}
