package ie.setu.ui

import ie.setu.services.MovieService
import ie.setu.services.WatchlistEntryService
import ie.setu.services.WatchlistService

/**
 * Main menu of app, all options open other menus (movies, watchlists) or save. Print, read the number and repeat is
 * done in Menu.
 */
class MainMenu(
    movieService: MovieService,
    watchlistService: WatchlistService,
    entryService: WatchlistEntryService,
    private val saveAll: () -> Boolean
) : Menu("CineLog", exitLabel = "Save and exit") {

    private val movieMenu = MovieMenu(movieService, entryService)
    private val watchlistMenu = WatchlistMenu(watchlistService, entryService, movieService)

    override val options = listOf(
        MenuOption("Movies", movieMenu::run),
        MenuOption("Watchlists", watchlistMenu::run),
        MenuOption("Save now", ::save)
    )

    private fun save() {
        if (saveAll()) Messages.success("All data saved.") else Messages.error("Could not save the data.")
    }
}
