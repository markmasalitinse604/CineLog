package ie.setu.ui

import ie.setu.models.Movie
import ie.setu.models.Watchlist

fun Movie.toRow(): String =
    "%3d | %-32s | %4d | %-22s | %-11s | %3d min".format(id, title, year, director, genre.displayName, runtimeMinutes)

fun Watchlist.toRow(): String {
    val details = if (description.isBlank()) "" else " - $description"
    return "%3d | %s%s".format(id, name, details)
}

fun <T> printRows(rows: List<T>, emptyMessage: String, toRow: (T) -> String) {
    if (rows.isEmpty()) Messages.info(emptyMessage) else rows.forEach { println(toRow(it)) }
}
