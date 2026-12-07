package ie.setu.ui

import ie.setu.models.Watchlist
import ie.setu.services.WatchlistService

/** Lists menu, control lists through WatchlistService. */
class WatchlistMenu(private val watchlistService: WatchlistService) : Menu("Watchlists") {

    override val options = listOf(
        MenuOption("List all watchlists", ::listAll),
        MenuOption("Create a watchlist", ::create),
        MenuOption("Update a watchlist", ::update),
        MenuOption("Delete a watchlist", ::delete)
    )

    private fun listAll() = printRows(watchlistService.findAll(), "There are no watchlists yet.") { it.toRow() }

    private fun create() {
        val name = ScannerInput.readNonBlank("Name: ")
        val description = ScannerInput.readLine("Description (optional): ")
        val watchlist = watchlistService.add(name, description)
        if (watchlist != null) {
            Messages.success("Created \"${watchlist.name}\" with id ${watchlist.id}.")
        } else {
            Messages.error("A watchlist called \"$name\" already exists, or a value is too long.")
        }
    }

    private fun update() {
        val watchlist = selectWatchlist() ?: return
        Messages.info("Press Enter to keep the current value.")
        val name = ScannerInput.readLine("Name [${watchlist.name}]: ").ifBlank { watchlist.name }
        val description = ScannerInput.readLine("Description [${watchlist.description}]: ")
            .ifBlank { watchlist.description }
        val updated = watchlist.copy(name = name, description = description)
        if (watchlistService.update(updated)) {
            Messages.success("Watchlist updated.")
        } else {
            Messages.error("Not updated: that name is taken or a value is too long.")
        }
    }

    private fun delete() {
        val watchlist = selectWatchlist() ?: return
        if (!ScannerInput.readYesNo("Delete \"${watchlist.name}\"? (y/n): ")) {
            Messages.info("Nothing deleted.")
            return
        }
        watchlistService.delete(watchlist.id)
        Messages.success("Deleted \"${watchlist.name}\".")
    }

    private fun selectWatchlist(): Watchlist? {
        if (watchlistService.isEmpty()) {
            Messages.info("There are no watchlists yet.")
            return null
        }
        listAll()
        val id = ScannerInput.readInt("Watchlist id: ")
        return watchlistService.findById(id) ?: run {
            Messages.error("There is no watchlist with id $id.")
            null
        }
    }
}
