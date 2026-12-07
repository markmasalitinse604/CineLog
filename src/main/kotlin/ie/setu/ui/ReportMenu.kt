package ie.setu.ui

import ie.setu.services.ReportService
import ie.setu.services.WatchlistService

/** Call and printing menu and result of report methods. */
class ReportMenu(private val reportService: ReportService, private val watchlistService: WatchlistService) :
    Menu("Reports") {

    override val options = listOf(
        MenuOption("Watchlist summary", ::watchlistSummary),
        MenuOption("Top rated movies", ::topRated),
        MenuOption("Movies not in any watchlist", ::notInAnyWatchlist),
        MenuOption("Dropped movies", ::dropped)
    )

    private fun watchlistSummary() {
        if (watchlistService.isEmpty()) {
            Messages.info("There are no watchlists yet.")
            return
        }
        val watchlist = ScannerInput.readChoice("Watchlist: ", watchlistService.findAll()) { it.name }
        val summary = reportService.watchlistSummary(watchlist.id) ?: return
        Messages.header("Summary: ${summary.watchlist.name}")
        println("Movies:          ${summary.totalMovies}")
        summary.countByStatus.forEach { (status, count) -> println("  %-13s  %d".format(status.displayName, count)) }
        println("Complete:        ${summary.completionPercent}%")
        println("Total runtime:   ${formatDuration(summary.totalRuntimeMinutes)}")
        println("Still to watch:  ${formatDuration(summary.remainingRuntimeMinutes)}")
        println("Average rating:  ${formatRating(summary.averageRating)}")
    }

    private fun topRated() {
        val limit = ScannerInput.readIntInRange("How many? (1-20): ", 1..MAX_TOP)
        printRows(reportService.topRatedMovies(limit), "No movies have been rated yet.") {
            "%-32s  %s/10  (%d rating(s))".format(it.movie.title, formatRating(it.averageRating), it.ratingCount)
        }
    }

    private fun notInAnyWatchlist() =
        printRows(reportService.moviesNotInAnyWatchlist(), "Every movie is in at least one watchlist.") { it.toRow() }

    private fun dropped() = printRows(reportService.droppedMovies(), "No dropped movies.") { it.toRow() }

    private companion object {
        const val MAX_TOP = 20
    }
}
