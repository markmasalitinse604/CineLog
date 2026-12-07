package ie.setu.testutil

import ie.setu.persistence.Serializer
import java.io.IOException

/** Fake serializer for tests, keep list in memory instead of json, can simulate errors. */
class FakeSerializer<T>(
    var stored: List<T> = emptyList(),
    private val failOnRead: Boolean = false,
    private val failOnWrite: Boolean = false
) : Serializer<T> {

    override fun read(): List<T> {
        if (failOnRead) throw IOException("read failed")
        return stored
    }

    override fun write(items: List<T>) {
        if (failOnWrite) throw IOException("write failed")
        stored = items
    }
}
