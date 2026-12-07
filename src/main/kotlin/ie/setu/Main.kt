package ie.setu

import ie.setu.models.Movie
import ie.setu.models.Watchlist
import ie.setu.models.WatchlistEntry
import ie.setu.persistence.JSONSerializer
import ie.setu.services.MovieService
import ie.setu.services.ReportService
import ie.setu.services.WatchlistEntryService
import ie.setu.services.WatchlistService
import ie.setu.ui.EndOfInputException
import ie.setu.ui.MainMenu
import ie.setu.ui.Messages
import ie.setu.ui.ScannerInput
import ie.setu.utils.SeedData
import java.io.File

private val dataDir = File("data")

/** Entrypoint to the app, create a services, provide a dependences, load data, start ui and save data before exit. */
fun main() {
    val movieService = MovieService(JSONSerializer(File(dataDir, "movies.json"), Movie.serializer()))
    val watchlistService = WatchlistService(JSONSerializer(File(dataDir, "watchlists.json"), Watchlist.serializer()))
    val entryService = WatchlistEntryService(
        JSONSerializer(File(dataDir, "entries.json"), WatchlistEntry.serializer()),
        movieService,
        watchlistService
    )
    val reportService = ReportService(movieService, watchlistService, entryService)
    val saveAll = { listOf(movieService, watchlistService, entryService).all { it.store() } }

    println("Welcome to CineLog - your movies and watchlists.")
    if (!listOf(movieService, watchlistService, entryService).all { it.load() }) {
        Messages.error("Saved data could not be read, so CineLog is starting empty.")
        listOf(movieService, watchlistService, entryService).forEach { it.replaceAll(emptyList()) }
    }

    try {
        if (movieService.isEmpty() && ScannerInput.readYesNo("No movies yet. Load sample data? (y/n): ")) {
            SeedData.loadInto(movieService, watchlistService, entryService)
        }
        MainMenu(movieService, watchlistService, entryService, reportService, saveAll).run()
    } catch (ignored: EndOfInputException) {
        println()
    }

    if (saveAll()) Messages.success("Saved. Goodbye!") else Messages.error("Could not save your data.")
}
