package ie.setu.models

import kotlinx.serialization.Serializable

/** Links one movie to one watchlist with its status and rating (many-to-many). */
@Serializable
data class WatchlistEntry(
    override val id: Int,
    val watchlistId: Int,
    val movieId: Int,
    val status: WatchStatus = WatchStatus.PLANNED,
    val rating: Int? = null
) : Identifiable
