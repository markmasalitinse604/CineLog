package ie.setu.ui

import ie.setu.models.Genre
import ie.setu.models.Movie
import ie.setu.services.MovieService
import ie.setu.services.WatchlistEntryService
import ie.setu.utils.Validation

/** Movie menu, just ask user and call the matching method of MovieService. */
class MovieMenu(private val movieService: MovieService, private val entryService: WatchlistEntryService) :
    Menu("Movies") {

    override val options = listOf(
        MenuOption("List all movies", ::listAll),
        MenuOption("Add a movie", ::add),
        MenuOption("Update a movie", ::update),
        MenuOption("Delete a movie", ::delete),
        MenuOption("Search by title", ::searchByTitle),
        MenuOption("Search by director", ::searchByDirector),
        MenuOption("Filter by genre", ::filterByGenre),
        MenuOption("Filter by decade", ::filterByDecade),
        MenuOption("Show the watchlists a movie is in", ::showWatchlists)
    )

    private fun listAll() = show(movieService.sortedByYear(), "There are no movies yet.")

    private fun add() {
        val title = ScannerInput.readNonBlank("Title: ")
        val year = readYear()
        val director = ScannerInput.readNonBlank("Director: ")
        val genre = readGenre()
        val runtime = readRuntime()
        val movie = movieService.add(title, year, director, genre, runtime)
        if (movie != null) {
            Messages.success("Added \"${movie.title}\" with id ${movie.id}.")
        } else {
            Messages.error("\"$title\" ($year) is already in the catalogue, or a value is invalid.")
        }
    }

    private fun update() {
        val movie = selectMovie() ?: return
        Messages.info("Press Enter to keep the current value.")
        val title = ScannerInput.readLine("Title [${movie.title}]: ").ifBlank { movie.title }
        val year = ScannerInput.readOptionalInt("Year [${movie.year}]: ") ?: movie.year
        val director = ScannerInput.readLine("Director [${movie.director}]: ").ifBlank { movie.director }
        val changeGenre = ScannerInput.readYesNo("Change genre (${movie.genre.displayName})? (y/n): ")
        val genre = if (changeGenre) readGenre() else movie.genre
        val runtime = ScannerInput.readOptionalInt("Runtime [${movie.runtimeMinutes}]: ") ?: movie.runtimeMinutes
        val updated = movie.copy(
            title = title,
            year = year,
            director = director,
            genre = genre,
            runtimeMinutes = runtime
        )
        if (movieService.update(updated)) {
            Messages.success("Movie updated.")
        } else {
            Messages.error("Not updated: a value is invalid or it duplicates another movie.")
        }
    }

    private fun delete() {
        val movie = selectMovie() ?: return
        val entryCount = entryService.entriesForMovie(movie.id).size
        val warning = if (entryCount > 0) " It will also be removed from $entryCount watchlist(s)." else ""
        if (!ScannerInput.readYesNo("Delete \"${movie.title}\"?$warning (y/n): ")) {
            Messages.info("Nothing deleted.")
            return
        }
        entryService.deleteMovie(movie.id)
        Messages.success("Deleted \"${movie.title}\".")
    }

    private fun searchByTitle() =
        show(movieService.searchByTitle(ScannerInput.readNonBlank("Title contains: ")), "No movies match.")

    private fun searchByDirector() =
        show(movieService.searchByDirector(ScannerInput.readNonBlank("Director contains: ")), "No movies match.")

    private fun filterByGenre() {
        val genre = readGenre()
        show(movieService.filterByGenre(genre), "No ${genre.displayName} movies.")
    }

    private fun filterByDecade() {
        val year = ScannerInput.readIntInRange("Decade (e.g. 1990): ", Validation.MIN_YEAR..MAX_DECADE)
        show(movieService.filterByDecade(year), "No movies from that decade.")
    }

    private fun showWatchlists() {
        val movie = selectMovie() ?: return
        val lists = entryService.watchlistsContaining(movie.id)
        printRows(lists, "\"${movie.title}\" is not in any watchlist.") { "  - ${it.name}" }
    }

    private fun selectMovie(): Movie? {
        if (movieService.isEmpty()) {
            Messages.info("There are no movies yet.")
            return null
        }
        listAll()
        val id = ScannerInput.readInt("Movie id: ")
        return movieService.findById(id) ?: run {
            Messages.error("There is no movie with id $id.")
            null
        }
    }

    private fun show(movies: List<Movie>, emptyMessage: String) = printRows(movies, emptyMessage) { it.toRow() }

    private fun readYear(): Int = ScannerInput.readIntInRange("Year: ", Validation.MIN_YEAR..MAX_DECADE)

    private fun readRuntime(): Int = ScannerInput.readIntInRange("Runtime in minutes: ", 1..Validation.MAX_RUNTIME)

    private fun readGenre(): Genre = ScannerInput.readChoice("Genre: ", Genre.entries) { it.displayName }

    private companion object {
        const val MAX_DECADE = 2100
    }
}
