package ie.setu.ui

import ie.setu.models.WatchStatus
import ie.setu.models.Watchlist
import ie.setu.models.WatchlistItem
import ie.setu.services.MovieService
import ie.setu.services.WatchlistEntryService
import ie.setu.services.WatchlistService
import ie.setu.utils.Validation

/**
 * Lists menu, control lists through WatchlistService (first 4 options), rest manage movies in the lists through
 * WatchlistEntryService.
 */
class WatchlistMenu(
    private val watchlistService: WatchlistService,
    private val entryService: WatchlistEntryService,
    private val movieService: MovieService
) : Menu("Watchlists") {

    override val options = listOf(
        MenuOption("List all watchlists", ::listAll),
        MenuOption("Create a watchlist", ::create),
        MenuOption("Update a watchlist", ::update),
        MenuOption("Delete a watchlist", ::delete),
        MenuOption("View the movies in a watchlist", ::viewMovies),
        MenuOption("Add a movie to a watchlist", ::addMovie),
        MenuOption("Change a movie's status / rating", ::changeStatus),
        MenuOption("Remove a movie from a watchlist", ::removeMovie)
    )

    private fun listAll() = printRows(watchlistService.findAll(), "There are no watchlists yet.") {
        it.toRow(entryService.entriesForWatchlist(it.id).size)
    }

    private fun create() {
        val name = ScannerInput.readNonBlank("Name: ")
        val description = ScannerInput.readLine("Description (optional): ")
        val watchlist = watchlistService.add(name, description)
        if (watchlist != null) {
            Messages.success("Created \"${watchlist.name}\" with id ${watchlist.id}.")
        } else {
            Messages.error("A watchlist called \"$name\" already exists, or a value is too long.")
        }
    }

    private fun update() {
        val watchlist = selectWatchlist() ?: return
        Messages.info("Press Enter to keep the current value.")
        val name = ScannerInput.readLine("Name [${watchlist.name}]: ").ifBlank { watchlist.name }
        val description = ScannerInput.readLine("Description [${watchlist.description}]: ")
            .ifBlank { watchlist.description }
        val updated = watchlist.copy(name = name, description = description)
        if (watchlistService.update(updated)) {
            Messages.success("Watchlist updated.")
        } else {
            Messages.error("Not updated: that name is taken or a value is too long.")
        }
    }

    private fun delete() {
        val watchlist = selectWatchlist() ?: return
        val count = entryService.entriesForWatchlist(watchlist.id).size
        if (!ScannerInput.readYesNo("Delete \"${watchlist.name}\" and its $count entries? Movies are kept. (y/n): ")) {
            Messages.info("Nothing deleted.")
            return
        }
        entryService.deleteWatchlist(watchlist.id)
        Messages.success("Deleted \"${watchlist.name}\".")
    }

    private fun viewMovies() {
        val watchlist = selectWatchlist() ?: return
        showItems(entryService.itemsInWatchlist(watchlist.id), "\"${watchlist.name}\" is empty.")
    }

    private fun addMovie() {
        val watchlist = selectWatchlist() ?: return
        if (movieService.isEmpty()) {
            Messages.info("Add some movies first.")
            return
        }
        printRows(movieService.sortedByYear(), "") { it.toRow() }
        val movieId = ScannerInput.readInt("Movie id: ")
        val status = readStatus()
        val rating = readRatingIfWatched(status)
        Messages.report(entryService.addMovieToWatchlist(watchlist.id, movieId, status, rating))
    }

    private fun changeStatus() {
        val item = selectItem() ?: return
        val status = readStatus()
        val rating = readRatingIfWatched(status)
        Messages.report(entryService.updateStatus(item.entry.id, status, rating))
    }

    private fun removeMovie() {
        val item = selectItem() ?: return
        if (ScannerInput.readYesNo("Remove \"${item.movie.title}\" from this watchlist? (y/n): ")) {
            entryService.removeEntry(item.entry.id)
            Messages.success("Removed \"${item.movie.title}\".")
        } else {
            Messages.info("Nothing removed.")
        }
    }

    private fun selectWatchlist(): Watchlist? {
        if (watchlistService.isEmpty()) {
            Messages.info("There are no watchlists yet.")
            return null
        }
        listAll()
        val id = ScannerInput.readInt("Watchlist id: ")
        return watchlistService.findById(id) ?: run {
            Messages.error("There is no watchlist with id $id.")
            null
        }
    }

    private fun selectItem(): WatchlistItem? {
        val watchlist = selectWatchlist() ?: return null
        val listItems = entryService.itemsInWatchlist(watchlist.id)
        if (listItems.isEmpty()) {
            Messages.info("\"${watchlist.name}\" is empty.")
            return null
        }
        showItems(listItems, "")
        val entryId = ScannerInput.readInt("Entry id: ")
        return listItems.find { it.entry.id == entryId } ?: run {
            Messages.error("There is no entry $entryId in \"${watchlist.name}\".")
            null
        }
    }

    private fun showItems(listItems: List<WatchlistItem>, emptyMessage: String) =
        printRows(listItems, emptyMessage) { it.toRow() }

    private fun readStatus(): WatchStatus = ScannerInput.readChoice("Status: ", WatchStatus.entries) { it.displayName }

    private fun readRatingIfWatched(status: WatchStatus): Int? = if (status == WatchStatus.WATCHED) {
        ScannerInput.readIntInRange("Rating (1-10): ", Validation.MIN_RATING..Validation.MAX_RATING)
    } else {
        null
    }
}
