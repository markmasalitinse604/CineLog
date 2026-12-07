package ie.setu.models

import kotlinx.serialization.Serializable

/** A named list of movies. */
@Serializable
data class Watchlist(override val id: Int, val name: String, val description: String = "") : Identifiable
