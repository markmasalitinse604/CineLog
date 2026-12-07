package ie.setu.models

import kotlinx.serialization.Serializable

/** Possible genres of movie with users output. */
@Serializable
enum class Genre(val displayName: String) {
    ACTION("Action"),
    COMEDY("Comedy"),
    DRAMA("Drama"),
    HORROR("Horror"),
    SCI_FI("Sci-Fi"),
    ANIMATION("Animation"),
    THRILLER("Thriller"),
    DOCUMENTARY("Documentary")
}
