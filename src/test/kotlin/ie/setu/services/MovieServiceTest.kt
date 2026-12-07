package ie.setu.services

import ie.setu.models.Genre
import ie.setu.models.Movie
import ie.setu.testutil.FakeSerializer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class MovieServiceTest {

    private lateinit var serializer: FakeSerializer<Movie>
    private lateinit var movies: MovieService

    @BeforeEach
    fun setup() {
        serializer = FakeSerializer()
        movies = MovieService(serializer, currentYear = 2026)
        movies.add("Inception", 2010, "Christopher Nolan", Genre.SCI_FI, 148)
        movies.add("Up", 2009, "Pete Docter", Genre.ANIMATION, 96)
        movies.add("Alien", 1979, "Ridley Scott", Genre.HORROR, 117)
        movies.add("Gladiator", 2000, "Ridley Scott", Genre.ACTION, 155)
    }

    @Nested
    inner class Adding {
        @Test
        fun `adding a valid movie increases the count and assigns the next id`() {
            val added = movies.add("Parasite", 2019, "Bong Joon-ho", Genre.THRILLER, 132)

            assertNotNull(added)
            assertEquals(5, added!!.id)
            assertEquals(5, movies.count())
        }

        @Test
        fun `adding a movie trims the title and director`() {
            val added = movies.add("  Toy Story  ", 1995, " John Lasseter ", Genre.ANIMATION, 81)

            assertEquals("Toy Story", added!!.title)
            assertEquals("John Lasseter", added.director)
        }

        @Test
        fun `adding a movie with a blank title is rejected`() {
            assertNull(movies.add("   ", 2000, "Someone", Genre.DRAMA, 100))
            assertEquals(4, movies.count())
        }

        @Test
        fun `adding a movie with a blank director is rejected`() {
            assertNull(movies.add("Title", 2000, "", Genre.DRAMA, 100))
        }

        @Test
        fun `adding a movie released before 1888 is rejected but 1888 is accepted`() {
            assertNull(movies.add("Too Early", 1887, "Someone", Genre.DOCUMENTARY, 1))
            assertNotNull(movies.add("Roundhay Garden Scene", 1888, "Louis Le Prince", Genre.DOCUMENTARY, 1))
        }

        @Test
        fun `adding a movie more than one year in the future is rejected`() {
            assertNotNull(movies.add("Next Year", 2027, "Someone", Genre.DRAMA, 100))
            assertNull(movies.add("Two Years Away", 2028, "Someone", Genre.DRAMA, 100))
        }

        @Test
        fun `adding a movie with a runtime outside 1 to 600 minutes is rejected`() {
            assertNull(movies.add("Zero", 2000, "Someone", Genre.DRAMA, 0))
            assertNull(movies.add("Endless", 2000, "Someone", Genre.DRAMA, 601))
            assertNotNull(movies.add("Long", 2000, "Someone", Genre.DRAMA, 600))
        }

        @Test
        fun `adding the same title and year again is rejected ignoring case`() {
            assertNull(movies.add("INCEPTION", 2010, "Christopher Nolan", Genre.SCI_FI, 148))
            assertEquals(4, movies.count())
        }

        @Test
        fun `adding the same title with a different year is allowed for remakes`() {
            assertNotNull(movies.add("Alien", 2024, "Someone Else", Genre.HORROR, 110))
        }
    }

    @Nested
    inner class Updating {
        @Test
        fun `updating an existing movie changes its details`() {
            val original = movies.findById(2)!!

            val result = movies.update(original.copy(title = "Up (2009)", runtimeMinutes = 100))

            assertTrue(result)
            assertEquals("Up (2009)", movies.findById(2)!!.title)
            assertEquals(100, movies.findById(2)!!.runtimeMinutes)
        }

        @Test
        fun `updating a movie that does not exist returns false`() {
            assertFalse(movies.update(Movie(99, "Ghost", 2000, "Nobody", Genre.DRAMA, 90)))
        }

        @Test
        fun `updating with an invalid year returns false and keeps the original`() {
            val original = movies.findById(1)!!

            assertFalse(movies.update(original.copy(year = 1500)))
            assertEquals(2010, movies.findById(1)!!.year)
        }

        @Test
        fun `updating a movie so it duplicates another movie returns false`() {
            val up = movies.findById(2)!!

            assertFalse(movies.update(up.copy(title = "Inception", year = 2010)))
        }

        @Test
        fun `updating a movie without changing its title is not treated as a duplicate`() {
            val alien = movies.findById(3)!!

            assertTrue(movies.update(alien.copy(runtimeMinutes = 116)))
        }
    }

    @Nested
    inner class Deleting {
        @Test
        fun `deleting an existing movie removes it`() {
            assertTrue(movies.delete(1))
            assertNull(movies.findById(1))
            assertEquals(3, movies.count())
        }

        @Test
        fun `deleting a movie that does not exist returns false`() {
            assertFalse(movies.delete(99))
            assertEquals(4, movies.count())
        }

        @Test
        fun `ids are not reused after the newest movie is deleted while others remain`() {
            movies.delete(2)

            val added = movies.add("Parasite", 2019, "Bong Joon-ho", Genre.THRILLER, 132)

            assertEquals(5, added!!.id)
        }
    }

    @Nested
    inner class SearchingAndFiltering {
        @Test
        fun `searching by title ignores case and matches part of the title`() {
            val found = movies.searchByTitle("INCEP")

            assertEquals(listOf("Inception"), found.map { it.title })
        }

        @Test
        fun `searching with a blank query returns nothing`() {
            assertTrue(movies.searchByTitle("   ").isEmpty())
        }

        @Test
        fun `searching for a title that does not exist returns nothing`() {
            assertTrue(movies.searchByTitle("Titanic").isEmpty())
        }

        @Test
        fun `searching by director finds all of that director's movies`() {
            val found = movies.searchByDirector("ridley")

            assertEquals(setOf("Alien", "Gladiator"), found.map { it.title }.toSet())
        }

        @Test
        fun `filtering by genre returns only that genre`() {
            assertEquals(listOf("Up"), movies.filterByGenre(Genre.ANIMATION).map { it.title })
            assertTrue(movies.filterByGenre(Genre.COMEDY).isEmpty())
        }

        @Test
        fun `filtering by decade accepts any year inside the decade`() {
            val fromStart = movies.filterByDecade(2000).map { it.title }.toSet()
            val fromMiddle = movies.filterByDecade(2005).map { it.title }.toSet()

            assertEquals(setOf("Up", "Gladiator"), fromStart)
            assertEquals(fromStart, fromMiddle)
        }

        @Test
        fun `filtering by max runtime includes movies exactly at the limit`() {
            val found = movies.filterByMaxRuntime(117)

            assertEquals(setOf("Up", "Alien"), found.map { it.title }.toSet())
        }

        @Test
        fun `sorting by year lists the oldest movie first`() {
            assertEquals(listOf(1979, 2000, 2009, 2010), movies.sortedByYear().map { it.year })
        }
    }

    @Nested
    inner class Persistence {
        @Test
        fun `stored movies are loaded back by a new service`() {
            assertTrue(movies.store())

            val reloaded = MovieService(serializer, currentYear = 2026)
            assertTrue(reloaded.load())

            assertEquals(movies.findAll(), reloaded.findAll())
        }

        @Test
        fun `new ids continue after the highest loaded id`() {
            movies.store()
            val reloaded = MovieService(serializer, currentYear = 2026)
            reloaded.load()

            val added = reloaded.add("Parasite", 2019, "Bong Joon-ho", Genre.THRILLER, 132)

            assertEquals(5, added!!.id)
        }

        @Test
        fun `a failed load returns false and keeps the current movies`() {
            val failing = MovieService(FakeSerializer(failOnRead = true), currentYear = 2026)
            failing.add("Up", 2009, "Pete Docter", Genre.ANIMATION, 96)

            assertFalse(failing.load())
            assertEquals(1, failing.count())
        }

        @Test
        fun `a failed store returns false`() {
            val failing = MovieService(FakeSerializer(failOnWrite = true), currentYear = 2026)

            assertFalse(failing.store())
        }
    }
}
