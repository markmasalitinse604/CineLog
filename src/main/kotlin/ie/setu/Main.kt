package ie.setu

import ie.setu.models.Movie
import ie.setu.models.Watchlist
import ie.setu.persistence.JSONSerializer
import ie.setu.services.MovieService
import ie.setu.services.WatchlistService
import ie.setu.ui.EndOfInputException
import ie.setu.ui.MainMenu
import ie.setu.ui.Messages
import java.io.File

private val dataDir = File("data")

/** Entrypoint to the app, create a services, provide a dependences, load data, start ui and save data before exit. */
fun main() {
    val movieService = MovieService(JSONSerializer(File(dataDir, "movies.json"), Movie.serializer()))
    val watchlistService = WatchlistService(JSONSerializer(File(dataDir, "watchlists.json"), Watchlist.serializer()))
    val saveAll = { listOf(movieService, watchlistService).all { it.store() } }

    println("Welcome to CineLog - your movies and watchlists.")
    if (!listOf(movieService, watchlistService).all { it.load() }) {
        Messages.error("Saved data could not be read, so CineLog is starting empty.")
        movieService.replaceAll(emptyList())
        watchlistService.replaceAll(emptyList())
    }

    try {
        MainMenu(movieService, watchlistService, saveAll).run()
    } catch (ignored: EndOfInputException) {
        println()
    }

    if (saveAll()) Messages.success("Saved. Goodbye!") else Messages.error("Could not save your data.")
}
