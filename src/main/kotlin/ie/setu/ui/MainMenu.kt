package ie.setu.ui

import ie.setu.services.MovieService
import ie.setu.services.ReportService
import ie.setu.services.WatchlistEntryService
import ie.setu.services.WatchlistService
import ie.setu.utils.SeedData

/**
 * Main menu of app, all options open other menus (movies, watchlists, reports) or save. Print, read the number and
 * repeat is done in Menu.
 */
class MainMenu(
    private val movieService: MovieService,
    private val watchlistService: WatchlistService,
    private val entryService: WatchlistEntryService,
    reportService: ReportService,
    private val saveAll: () -> Boolean
) : Menu("CineLog", exitLabel = "Save and exit") {

    private val movieMenu = MovieMenu(movieService, entryService)
    private val watchlistMenu = WatchlistMenu(watchlistService, entryService, movieService)
    private val reportMenu = ReportMenu(reportService, watchlistService)

    override val options = listOf(
        MenuOption("Movies", movieMenu::run),
        MenuOption("Watchlists", watchlistMenu::run),
        MenuOption("Reports", reportMenu::run),
        MenuOption("Save now", ::save),
        MenuOption("Load sample data (replaces current data)", ::loadSampleData)
    )

    private fun save() {
        if (saveAll()) Messages.success("All data saved.") else Messages.error("Could not save the data.")
    }

    private fun loadSampleData() {
        if (ScannerInput.readYesNo("Replace all current data with the sample data? (y/n): ")) {
            SeedData.loadInto(movieService, watchlistService, entryService)
            val loaded = "${movieService.count()} movies, ${watchlistService.count()} watchlists"
            Messages.success("Sample data loaded: $loaded.")
        }
    }
}
