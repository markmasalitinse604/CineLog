package ie.setu.services

import ie.setu.models.Genre
import ie.setu.models.WatchStatus
import ie.setu.testutil.FakeSerializer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class WatchlistEntryServiceTest {

    private lateinit var movies: MovieService
    private lateinit var watchlists: WatchlistService
    private lateinit var entries: WatchlistEntryService

    private val inception = 1
    private val up = 2
    private val alien = 3
    private val weekend = 1
    private val horror = 2

    @BeforeEach
    fun setup() {
        movies = MovieService(FakeSerializer(), currentYear = 2026)
        watchlists = WatchlistService(FakeSerializer())
        entries = WatchlistEntryService(FakeSerializer(), movies, watchlists)

        movies.add("Inception", 2010, "Christopher Nolan", Genre.SCI_FI, 148)
        movies.add("Up", 2009, "Pete Docter", Genre.ANIMATION, 96)
        movies.add("Alien", 1979, "Ridley Scott", Genre.HORROR, 117)
        watchlists.add("Weekend Picks")
        watchlists.add("Halloween Horror")
    }

    @Nested
    inner class AddingMovies {
        @Test
        fun `adding a movie to a watchlist succeeds with status planned by default`() {
            val result = entries.addMovieToWatchlist(weekend, up)

            assertEquals(EntryResult.SUCCESS, result)
            val entry = entries.entriesForWatchlist(weekend).single()
            assertEquals(WatchStatus.PLANNED, entry.status)
            assertNull(entry.rating)
        }

        @Test
        fun `adding to a watchlist that does not exist is rejected`() {
            assertEquals(EntryResult.WATCHLIST_NOT_FOUND, entries.addMovieToWatchlist(99, up))
            assertEquals(0, entries.count())
        }

        @Test
        fun `adding a movie that does not exist is rejected`() {
            assertEquals(EntryResult.MOVIE_NOT_FOUND, entries.addMovieToWatchlist(weekend, 99))
        }

        @Test
        fun `adding the same movie twice to one watchlist is rejected`() {
            entries.addMovieToWatchlist(weekend, up)

            assertEquals(EntryResult.ALREADY_IN_WATCHLIST, entries.addMovieToWatchlist(weekend, up))
            assertEquals(1, entries.count())
        }

        @Test
        fun `the same movie can be in several watchlists`() {
            assertEquals(EntryResult.SUCCESS, entries.addMovieToWatchlist(weekend, alien))
            assertEquals(EntryResult.SUCCESS, entries.addMovieToWatchlist(horror, alien))

            assertEquals(2, entries.entriesForMovie(alien).size)
        }

        @Test
        fun `a watched movie can be added with a rating`() {
            assertEquals(EntryResult.SUCCESS, entries.addMovieToWatchlist(weekend, up, WatchStatus.WATCHED, 9))
            assertEquals(9, entries.findAll().single().rating)
        }

        @Test
        fun `a movie that is not watched cannot be rated`() {
            assertEquals(
                EntryResult.RATING_REQUIRES_WATCHED,
                entries.addMovieToWatchlist(weekend, up, WatchStatus.PLANNED, 8)
            )
        }

        @Test
        fun `ratings must be between 1 and 10 inclusive`() {
            assertEquals(EntryResult.INVALID_RATING, entries.addMovieToWatchlist(weekend, up, WatchStatus.WATCHED, 0))
            assertEquals(EntryResult.INVALID_RATING, entries.addMovieToWatchlist(weekend, up, WatchStatus.WATCHED, 11))
            assertEquals(EntryResult.SUCCESS, entries.addMovieToWatchlist(weekend, up, WatchStatus.WATCHED, 1))
            assertEquals(EntryResult.SUCCESS, entries.addMovieToWatchlist(horror, up, WatchStatus.WATCHED, 10))
        }
    }

    @Nested
    inner class UpdatingAndRemoving {
        @BeforeEach
        fun addEntry() {
            entries.addMovieToWatchlist(weekend, up)
        }

        @Test
        fun `marking an entry as watched with a rating updates it`() {
            val entryId = entries.findAll().single().id

            assertEquals(EntryResult.SUCCESS, entries.updateStatus(entryId, WatchStatus.WATCHED, 8))

            val updated = entries.findById(entryId)!!
            assertEquals(WatchStatus.WATCHED, updated.status)
            assertEquals(8, updated.rating)
        }

        @Test
        fun `moving an entry away from watched clears its rating`() {
            val entryId = entries.findAll().single().id
            entries.updateStatus(entryId, WatchStatus.WATCHED, 8)

            entries.updateStatus(entryId, WatchStatus.WATCHING)

            assertNull(entries.findById(entryId)!!.rating)
        }

        @Test
        fun `an invalid rating leaves the entry unchanged`() {
            val entryId = entries.findAll().single().id

            assertEquals(EntryResult.INVALID_RATING, entries.updateStatus(entryId, WatchStatus.WATCHED, 42))
            assertEquals(WatchStatus.PLANNED, entries.findById(entryId)!!.status)
        }

        @Test
        fun `updating an entry that does not exist is rejected`() {
            assertEquals(EntryResult.ENTRY_NOT_FOUND, entries.updateStatus(99, WatchStatus.WATCHED, 5))
        }

        @Test
        fun `removing an entry keeps the movie and the watchlist`() {
            val entryId = entries.findAll().single().id

            assertTrue(entries.removeEntry(entryId))

            assertFalse(entries.isInWatchlist(weekend, up))
            assertTrue(movies.exists(up))
            assertTrue(watchlists.exists(weekend))
        }
    }

    @Nested
    inner class Queries {
        @BeforeEach
        fun addEntries() {
            entries.addMovieToWatchlist(weekend, up, WatchStatus.WATCHED, 9)
            entries.addMovieToWatchlist(weekend, inception)
            entries.addMovieToWatchlist(horror, alien, WatchStatus.WATCHED, 8)
            entries.addMovieToWatchlist(horror, inception, WatchStatus.DROPPED)
        }

        @Test
        fun `items in a watchlist pair each entry with its movie`() {
            val titles = entries.itemsInWatchlist(weekend).map { it.movie.title }

            assertEquals(listOf("Up", "Inception"), titles)
        }

        @Test
        fun `watchlists containing a movie lists every watchlist it is in`() {
            val names = entries.watchlistsContaining(inception).map { it.name }

            assertEquals(listOf("Weekend Picks", "Halloween Horror"), names)
        }

        @Test
        fun `a movie in no watchlist is contained in none`() {
            movies.add("Parasite", 2019, "Bong Joon-ho", Genre.THRILLER, 132)

            assertTrue(entries.watchlistsContaining(4).isEmpty())
        }
    }

    @Nested
    inner class CascadeDeletes {
        @BeforeEach
        fun addEntries() {
            entries.addMovieToWatchlist(weekend, inception)
            entries.addMovieToWatchlist(horror, inception)
            entries.addMovieToWatchlist(horror, alien)
        }

        @Test
        fun `deleting a movie also removes it from every watchlist`() {
            assertTrue(entries.deleteMovie(inception))

            assertFalse(movies.exists(inception))
            assertTrue(entries.entriesForMovie(inception).isEmpty())
            assertEquals(1, entries.count())
        }

        @Test
        fun `deleting a watchlist removes its entries but keeps the movies`() {
            assertTrue(entries.deleteWatchlist(horror))

            assertFalse(watchlists.exists(horror))
            assertEquals(1, entries.count())
            assertTrue(movies.exists(alien))
        }

        @Test
        fun `deleting a movie that does not exist changes nothing`() {
            assertFalse(entries.deleteMovie(99))
            assertEquals(3, entries.count())
        }

        @Test
        fun `deleting a watchlist that does not exist changes nothing`() {
            assertFalse(entries.deleteWatchlist(99))
            assertEquals(3, entries.count())
        }
    }
}
