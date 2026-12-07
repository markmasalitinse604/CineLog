package ie.setu.services

import ie.setu.models.WatchStatus
import ie.setu.models.Watchlist
import ie.setu.models.WatchlistEntry
import ie.setu.models.WatchlistItem
import ie.setu.persistence.Serializer
import ie.setu.utils.Validation

/**
 * Control links between lists and movies (WatchlistEntry). Just this service knows about movies and lists, handles
 * rules (existing id, repeated movies, rating could be only on watched, deleting delete from everywhere by cascade).
 */
class WatchlistEntryService(
    serializer: Serializer<WatchlistEntry>,
    private val movieService: MovieService,
    private val watchlistService: WatchlistService
) : CrudService<WatchlistEntry>(serializer) {

    /**
     * Adding movie to list, check is list exist, is movie exist, is movie not in list already, is rating valid.
     * Returns SUCCESS or the reason.
     */
    fun addMovieToWatchlist(
        watchlistId: Int,
        movieId: Int,
        status: WatchStatus = WatchStatus.PLANNED,
        rating: Int? = null
    ): EntryResult {
        val result = when {
            !watchlistService.exists(watchlistId) -> EntryResult.WATCHLIST_NOT_FOUND
            !movieService.exists(movieId) -> EntryResult.MOVIE_NOT_FOUND
            isInWatchlist(watchlistId, movieId) -> EntryResult.ALREADY_IN_WATCHLIST
            else -> checkRating(status, rating)
        }
        if (result == EntryResult.SUCCESS) {
            insert(WatchlistEntry(nextId(), watchlistId, movieId, status, rating))
        }
        return result
    }

    /** Update movie status and rating, deleting rating if movie not watched anymore. */
    fun updateStatus(entryId: Int, status: WatchStatus, rating: Int? = null): EntryResult {
        val entry = findById(entryId) ?: return EntryResult.ENTRY_NOT_FOUND
        val result = checkRating(status, rating)
        if (result == EntryResult.SUCCESS) {
            replace(entry.copy(status = status, rating = rating))
        }
        return result
    }

    fun removeEntry(entryId: Int): Boolean = removeById(entryId)

    fun isInWatchlist(watchlistId: Int, movieId: Int): Boolean =
        items.any { it.watchlistId == watchlistId && it.movieId == movieId }

    fun entriesForWatchlist(watchlistId: Int): List<WatchlistEntry> = items.filter { it.watchlistId == watchlistId }

    fun entriesForMovie(movieId: Int): List<WatchlistEntry> = items.filter { it.movieId == movieId }

    fun itemsInWatchlist(watchlistId: Int): List<WatchlistItem> = entriesForWatchlist(watchlistId).mapNotNull { entry ->
        movieService.findById(entry.movieId)?.let { movie -> WatchlistItem(entry, movie) }
    }

    fun watchlistsContaining(movieId: Int): List<Watchlist> =
        entriesForMovie(movieId).mapNotNull { watchlistService.findById(it.watchlistId) }

    /** Delete a movie, cascade check everywhere and delete all entries linked with this movie. */
    fun deleteMovie(movieId: Int): Boolean {
        if (!movieService.delete(movieId)) return false
        removeWhere { it.movieId == movieId }
        return true
    }

    /**
     * Deleting a list, cascade check everywhere and delete all entries linked to this list, but doesnt touch movies.
     */
    fun deleteWatchlist(watchlistId: Int): Boolean {
        if (!watchlistService.delete(watchlistId)) return false
        removeWhere { it.watchlistId == watchlistId }
        return true
    }

    private fun checkRating(status: WatchStatus, rating: Int?): EntryResult = when {
        rating == null -> EntryResult.SUCCESS
        status != WatchStatus.WATCHED -> EntryResult.RATING_REQUIRES_WATCHED
        !Validation.isValidRating(rating) -> EntryResult.INVALID_RATING
        else -> EntryResult.SUCCESS
    }
}
