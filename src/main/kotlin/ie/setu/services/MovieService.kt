package ie.setu.services

import ie.setu.models.Genre
import ie.setu.models.Movie
import ie.setu.persistence.Serializer
import ie.setu.utils.Validation
import java.time.Year

/** Service to manipulate with movies: add, change, delete, year is become from outside to be stable in tests. */
class MovieService(serializer: Serializer<Movie>, private val currentYear: Int = Year.now().value) :
    CrudService<Movie>(serializer) {

    /** Adding a movie with trim of strings and validation if movie already exist or data is incorrect. */
    fun add(title: String, year: Int, director: String, genre: Genre, runtimeMinutes: Int): Movie? {
        val movie = Movie(nextId(), title.trim(), year, director.trim(), genre, runtimeMinutes)
        return if (isValid(movie) && !isDuplicate(movie)) insert(movie) else null
    }

    /** Change the existing movie with existing id. */
    fun update(updated: Movie): Boolean {
        val movie = updated.copy(title = updated.title.trim(), director = updated.director.trim())
        return exists(movie.id) && isValid(movie) && !isDuplicate(movie) && replace(movie)
    }

    /** Deleting movie only without changes in lists (using by WatchlistEntryService). */
    fun delete(id: Int): Boolean = removeById(id)

    fun sortedByYear(): List<Movie> = items.sortedWith(compareBy({ it.year }, { it.title }))

    private fun isValid(movie: Movie): Boolean = Validation.isValidName(movie.title) &&
        Validation.isValidName(movie.director) &&
        Validation.isValidYear(movie.year, currentYear) &&
        Validation.isValidRuntime(movie.runtimeMinutes)

    private fun isDuplicate(movie: Movie): Boolean = items.any {
        it.id != movie.id && it.year == movie.year && it.title.equals(movie.title, ignoreCase = true)
    }
}
