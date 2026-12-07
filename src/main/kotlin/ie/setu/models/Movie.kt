package ie.setu.models

import kotlinx.serialization.Serializable

/** A movie in the catalogue. */
@Serializable
data class Movie(
    override val id: Int,
    val title: String,
    val year: Int,
    val director: String,
    val genre: Genre,
    val runtimeMinutes: Int
) : Identifiable
