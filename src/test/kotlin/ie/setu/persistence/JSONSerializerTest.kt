package ie.setu.persistence

import ie.setu.models.Genre
import ie.setu.models.Movie
import ie.setu.models.WatchStatus
import ie.setu.models.WatchlistEntry
import kotlinx.serialization.SerializationException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class JSONSerializerTest {

    @TempDir
    lateinit var tempDir: File

    private val movies = listOf(
        Movie(1, "Inception", 2010, "Christopher Nolan", Genre.SCI_FI, 148),
        Movie(2, "Up", 2009, "Pete Docter", Genre.ANIMATION, 96)
    )

    @Test
    fun `movies written to a file are read back unchanged`() {
        val serializer = JSONSerializer(File(tempDir, "movies.json"), Movie.serializer())

        serializer.write(movies)

        assertEquals(movies, serializer.read())
    }

    @Test
    fun `entries keep their status and a missing rating`() {
        val entries = listOf(
            WatchlistEntry(1, 1, 1, WatchStatus.WATCHED, 9),
            WatchlistEntry(2, 1, 2, WatchStatus.PLANNED, null)
        )
        val serializer = JSONSerializer(File(tempDir, "entries.json"), WatchlistEntry.serializer())

        serializer.write(entries)

        assertEquals(entries, serializer.read())
    }

    @Test
    fun `reading a file that does not exist returns an empty list`() {
        val serializer = JSONSerializer(File(tempDir, "missing.json"), Movie.serializer())

        assertTrue(serializer.read().isEmpty())
    }

    @Test
    fun `reading a blank file returns an empty list`() {
        val file = File(tempDir, "blank.json").apply { writeText("  \n") }

        assertTrue(JSONSerializer(file, Movie.serializer()).read().isEmpty())
    }

    @Test
    fun `reading a corrupt file throws a serialization exception`() {
        val file = File(tempDir, "corrupt.json").apply { writeText("{ this is not json") }

        assertThrows(SerializationException::class.java) {
            JSONSerializer(file, Movie.serializer()).read()
        }
    }

    @Test
    fun `writing creates missing parent folders`() {
        val file = File(tempDir, "nested/folder/movies.json")

        JSONSerializer(file, Movie.serializer()).write(movies)

        assertTrue(file.exists())
    }
}
