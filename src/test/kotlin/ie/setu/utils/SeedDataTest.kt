package ie.setu.utils

import ie.setu.services.MovieService
import ie.setu.services.ReportService
import ie.setu.services.WatchlistEntryService
import ie.setu.services.WatchlistService
import ie.setu.testutil.FakeSerializer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SeedDataTest {

    @Test
    fun `every sample movie passes validation`() {
        SeedData.movies.forEach {
            assertTrue(Validation.isValidName(it.title), it.title)
            assertTrue(Validation.isValidYear(it.year), it.title)
            assertTrue(Validation.isValidRuntime(it.runtimeMinutes), it.title)
        }
    }

    @Test
    fun `sample ids are unique`() {
        assertEquals(SeedData.movies.size, SeedData.movies.map { it.id }.toSet().size)
        assertEquals(SeedData.watchlists.size, SeedData.watchlists.map { it.id }.toSet().size)
        assertEquals(SeedData.entries.size, SeedData.entries.map { it.id }.toSet().size)
    }

    @Test
    fun `every sample entry points at an existing movie and watchlist, at most once per list`() {
        val movieIds = SeedData.movies.map { it.id }.toSet()
        val watchlistIds = SeedData.watchlists.map { it.id }.toSet()

        SeedData.entries.forEach {
            assertTrue(it.movieId in movieIds, "entry ${it.id}")
            assertTrue(it.watchlistId in watchlistIds, "entry ${it.id}")
        }
        val pairs = SeedData.entries.map { it.watchlistId to it.movieId }
        assertEquals(pairs.size, pairs.toSet().size)
    }

    @Test
    fun `loading sample data fills the services and makes the reports non-empty`() {
        val movies = MovieService(FakeSerializer())
        val watchlists = WatchlistService(FakeSerializer())
        val entries = WatchlistEntryService(FakeSerializer(), movies, watchlists)

        SeedData.loadInto(movies, watchlists, entries)

        assertEquals(SeedData.movies.size, movies.count())
        assertEquals(SeedData.watchlists.size, watchlists.count())
        assertEquals(SeedData.entries.size, entries.count())
        assertFalse(ReportService(movies, watchlists, entries).topRatedMovies().isEmpty())
    }
}
