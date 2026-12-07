package ie.setu.services

import ie.setu.models.Watchlist
import ie.setu.testutil.FakeSerializer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class WatchlistServiceTest {

    private lateinit var watchlists: WatchlistService

    @BeforeEach
    fun setup() {
        watchlists = WatchlistService(FakeSerializer())
        watchlists.add("Weekend Picks", "Easy watching")
        watchlists.add("Halloween Horror")
    }

    @Test
    fun `adding a valid watchlist assigns the next id`() {
        val added = watchlists.add("Classics", "Old favourites")

        assertEquals(3, added!!.id)
        assertEquals(3, watchlists.count())
    }

    @Test
    fun `adding a watchlist without a description is allowed`() {
        assertEquals("", watchlists.findById(2)!!.description)
    }

    @Test
    fun `adding a watchlist with a blank name is rejected`() {
        assertNull(watchlists.add("  "))
    }

    @Test
    fun `adding a watchlist with a name already in use is rejected ignoring case`() {
        assertNull(watchlists.add("weekend PICKS"))
        assertEquals(2, watchlists.count())
    }

    @Test
    fun `adding a watchlist with a description over 200 characters is rejected`() {
        assertNull(watchlists.add("Long", "x".repeat(201)))
        assertNotNull(watchlists.add("Just Right", "x".repeat(200)))
    }

    @Test
    fun `updating a watchlist changes its name and description`() {
        assertTrue(watchlists.update(Watchlist(2, "Spooky Season", "October only")))
        assertEquals("Spooky Season", watchlists.findById(2)!!.name)
    }

    @Test
    fun `renaming a watchlist to a name already in use returns false`() {
        assertFalse(watchlists.update(Watchlist(2, "Weekend Picks")))
    }

    @Test
    fun `updating a watchlist that does not exist returns false`() {
        assertFalse(watchlists.update(Watchlist(9, "Ghost")))
    }

    @Test
    fun `deleting a watchlist removes it and deleting a missing one returns false`() {
        assertTrue(watchlists.delete(1))
        assertFalse(watchlists.delete(1))
        assertEquals(1, watchlists.count())
    }

    @Test
    fun `searching by name ignores case`() {
        assertEquals(listOf("Halloween Horror"), watchlists.searchByName("HORROR").map { it.name })
        assertTrue(watchlists.searchByName("").isEmpty())
    }
}
