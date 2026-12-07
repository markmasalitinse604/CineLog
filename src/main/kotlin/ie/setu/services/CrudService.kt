package ie.setu.services

import ie.setu.models.Identifiable
import ie.setu.persistence.Serializer
import kotlinx.serialization.SerializationException
import java.io.IOException

/**
 * Parent class of services, realised keep in memory list, id, search, save and load, using for avoid a doubling a
 * code.
 */
abstract class CrudService<T : Identifiable>(private val serializer: Serializer<T>) {

    protected val items: MutableList<T> = mutableListOf()

    fun findAll(): List<T> = items.toList()

    fun findById(id: Int): T? = items.find { it.id == id }

    fun exists(id: Int): Boolean = items.any { it.id == id }

    fun count(): Int = items.size

    fun isEmpty(): Boolean = items.isEmpty()

    fun replaceAll(newItems: List<T>) {
        items.clear()
        items.addAll(newItems)
    }

    /** Load data from file, return false if failed. */
    fun load(): Boolean = try {
        replaceAll(serializer.read())
        true
    } catch (ignored: IOException) {
        false
    } catch (ignored: SerializationException) {
        false
    }

    /** Save data to file, return false if failed. */
    fun store(): Boolean = try {
        serializer.write(findAll())
        true
    } catch (ignored: IOException) {
        false
    }

    /** Generator of new id (max + 1 to avoid a repeating). */
    protected fun nextId(): Int = (items.maxOfOrNull { it.id } ?: 0) + 1

    protected fun insert(item: T): T {
        items.add(item)
        return item
    }

    protected fun replace(updated: T): Boolean {
        val index = items.indexOfFirst { it.id == updated.id }
        if (index == -1) return false
        items[index] = updated
        return true
    }

    protected fun removeById(id: Int): Boolean = items.removeIf { it.id == id }

    protected fun removeWhere(predicate: (T) -> Boolean): Int {
        val before = items.size
        items.removeAll(predicate)
        return before - items.size
    }

    protected fun searchBy(query: String, field: (T) -> String): List<T> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        return items.filter { field(it).contains(trimmed, ignoreCase = true) }
    }
}
