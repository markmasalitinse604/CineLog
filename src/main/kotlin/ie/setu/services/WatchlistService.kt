package ie.setu.services

import ie.setu.models.Watchlist
import ie.setu.persistence.Serializer
import ie.setu.utils.Validation

/** Child service of CrudService (add, change, delete, search by name). Names are unique and not case sensitive. */
class WatchlistService(serializer: Serializer<Watchlist>) : CrudService<Watchlist>(serializer) {

    /** Creator of list, cut spaces, get a new id, check the length and existing name. */
    fun add(name: String, description: String = ""): Watchlist? {
        val watchlist = Watchlist(nextId(), name.trim(), description.trim())
        return if (isValid(watchlist) && !isDuplicate(watchlist)) insert(watchlist) else null
    }

    fun update(updated: Watchlist): Boolean {
        val watchlist = updated.copy(name = updated.name.trim(), description = updated.description.trim())
        return exists(watchlist.id) && isValid(watchlist) && !isDuplicate(watchlist) && replace(watchlist)
    }

    fun delete(id: Int): Boolean = removeById(id)

    fun searchByName(query: String): List<Watchlist> = searchBy(query) { it.name }

    private fun isValid(watchlist: Watchlist): Boolean =
        Validation.isValidName(watchlist.name) && Validation.isValidDescription(watchlist.description)

    private fun isDuplicate(watchlist: Watchlist): Boolean =
        items.any { it.id != watchlist.id && it.name.equals(watchlist.name, ignoreCase = true) }
}
