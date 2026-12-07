package ie.setu.ui

import ie.setu.services.MovieService

/**
 * Main menu of app, all options open other menus (movies) or save. Print, read the number and repeat is
 * done in Menu.
 */
class MainMenu(movieService: MovieService, private val saveAll: () -> Boolean) :
    Menu("CineLog", exitLabel = "Save and exit") {

    private val movieMenu = MovieMenu(movieService)

    override val options = listOf(
        MenuOption("Movies", movieMenu::run),
        MenuOption("Save now", ::save)
    )

    private fun save() {
        if (saveAll()) Messages.success("All data saved.") else Messages.error("Could not save the data.")
    }
}
