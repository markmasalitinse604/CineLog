package ie.setu.services

import ie.setu.models.Genre
import ie.setu.models.WatchStatus
import ie.setu.testutil.FakeSerializer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ReportServiceTest {

    private lateinit var movies: MovieService
    private lateinit var watchlists: WatchlistService
    private lateinit var entries: WatchlistEntryService
    private lateinit var reports: ReportService

    /**
     * Test data for reports:
     * Movies: 1 Inception (Sci-Fi, 148, Nolan), 2 Interstellar (Sci-Fi, 169, Nolan), 3 Up (Animation, 96),
     *         4 Alien (Horror, 117), 5 Get Out (Horror, 104), 6 Superbad (Comedy, 113) - in no watchlist.
     * Watchlist 1 "Mixed": Inception WATCHED 9, Up WATCHED 7, Interstellar PLANNED, Alien WATCHING, Get Out DROPPED
     * Watchlist 2 "Rewatch": Inception WATCHED 10, Get Out PLANNED
     * Watchlist 3 "Empty": nothing
     */
    @BeforeEach
    fun setup() {
        movies = MovieService(FakeSerializer(), currentYear = 2026)
        watchlists = WatchlistService(FakeSerializer())
        entries = WatchlistEntryService(FakeSerializer(), movies, watchlists)
        reports = ReportService(movies, watchlists, entries)

        movies.add("Inception", 2010, "Christopher Nolan", Genre.SCI_FI, 148)
        movies.add("Interstellar", 2014, "Christopher Nolan", Genre.SCI_FI, 169)
        movies.add("Up", 2009, "Pete Docter", Genre.ANIMATION, 96)
        movies.add("Alien", 1979, "Ridley Scott", Genre.HORROR, 117)
        movies.add("Get Out", 2017, "Jordan Peele", Genre.HORROR, 104)
        movies.add("Superbad", 2007, "Greg Mottola", Genre.COMEDY, 113)

        watchlists.add("Mixed")
        watchlists.add("Rewatch")
        watchlists.add("Empty")

        entries.addMovieToWatchlist(1, 1, WatchStatus.WATCHED, 9)
        entries.addMovieToWatchlist(1, 3, WatchStatus.WATCHED, 7)
        entries.addMovieToWatchlist(1, 2, WatchStatus.PLANNED)
        entries.addMovieToWatchlist(1, 4, WatchStatus.WATCHING)
        entries.addMovieToWatchlist(1, 5, WatchStatus.DROPPED)
        entries.addMovieToWatchlist(2, 1, WatchStatus.WATCHED, 10)
        entries.addMovieToWatchlist(2, 5, WatchStatus.PLANNED)
    }

    @Nested
    inner class WatchlistSummaryReport {
        @Test
        fun `summary counts the movies in each status`() {
            val summary = reports.watchlistSummary(1)!!

            assertEquals(5, summary.totalMovies)
            assertEquals(2, summary.countByStatus[WatchStatus.WATCHED])
            assertEquals(1, summary.countByStatus[WatchStatus.PLANNED])
            assertEquals(1, summary.countByStatus[WatchStatus.WATCHING])
            assertEquals(1, summary.countByStatus[WatchStatus.DROPPED])
        }

        @Test
        fun `summary adds up total and remaining runtime`() {
            val summary = reports.watchlistSummary(1)!!

            assertEquals(148 + 96 + 169 + 117 + 104, summary.totalRuntimeMinutes)
            assertEquals(169 + 117, summary.remainingRuntimeMinutes)
        }

        @Test
        fun `summary averages the ratings and works out completion`() {
            val summary = reports.watchlistSummary(1)!!

            assertEquals(8.0, summary.averageRating!!, 0.001)
            assertEquals(40, summary.completionPercent)
        }

        @Test
        fun `summary of an empty watchlist has zeros and no average`() {
            val summary = reports.watchlistSummary(3)!!

            assertEquals(0, summary.totalMovies)
            assertEquals(0, summary.totalRuntimeMinutes)
            assertEquals(0, summary.completionPercent)
            assertNull(summary.averageRating)
            assertTrue(summary.countByStatus.values.all { it == 0 })
        }

        @Test
        fun `summary of a watchlist that does not exist is null`() {
            assertNull(reports.watchlistSummary(99))
        }
    }

    @Nested
    inner class RatingReports {
        @Test
        fun `top rated averages a movie's ratings across watchlists`() {
            val top = reports.topRatedMovies()

            assertEquals(listOf("Inception", "Up"), top.map { it.movie.title })
            assertEquals(9.5, top.first().averageRating, 0.001)
            assertEquals(2, top.first().ratingCount)
        }

        @Test
        fun `top rated respects the limit`() {
            assertEquals(1, reports.topRatedMovies(1).size)
        }
    }

    @Nested
    inner class OtherReports {
        @Test
        fun `movies not in any watchlist are listed`() {
            assertEquals(listOf("Superbad"), reports.moviesNotInAnyWatchlist().map { it.title })
        }

        @Test
        fun `dropped movies are listed once`() {
            entries.addMovieToWatchlist(3, 5, WatchStatus.DROPPED)

            assertEquals(listOf("Get Out"), reports.droppedMovies().map { it.title })
        }
    }
}
