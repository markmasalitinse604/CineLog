package ie.setu.ui

import ie.setu.models.Movie
import ie.setu.models.Watchlist
import ie.setu.models.WatchlistItem

private const val MINUTES_PER_HOUR = 60

fun Movie.toRow(): String =
    "%3d | %-32s | %4d | %-22s | %-11s | %3d min".format(id, title, year, director, genre.displayName, runtimeMinutes)

fun Watchlist.toRow(movieCount: Int): String {
    val details = if (description.isBlank()) "" else " - $description"
    return "%3d | %s (%d movies)%s".format(id, name, movieCount, details)
}

fun WatchlistItem.toRow(): String {
    val rating = entry.rating?.let { "$it/10" } ?: "-"
    return "entry %3d | %-32s | %-9s | %5s".format(entry.id, movie.title, entry.status.displayName, rating)
}

fun formatDuration(minutes: Int): String = "${minutes / MINUTES_PER_HOUR}h ${minutes % MINUTES_PER_HOUR}m"

fun formatRating(rating: Double?): String = rating?.let { "%.1f".format(it) } ?: "-"

fun <T> printRows(rows: List<T>, emptyMessage: String, toRow: (T) -> String) {
    if (rows.isEmpty()) Messages.info(emptyMessage) else rows.forEach { println(toRow(it)) }
}
