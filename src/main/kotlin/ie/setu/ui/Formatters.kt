package ie.setu.ui

import ie.setu.models.Movie

fun Movie.toRow(): String =
    "%3d | %-32s | %4d | %-22s | %-11s | %3d min".format(id, title, year, director, genre.displayName, runtimeMinutes)

fun <T> printRows(rows: List<T>, emptyMessage: String, toRow: (T) -> String) {
    if (rows.isEmpty()) Messages.info(emptyMessage) else rows.forEach { println(toRow(it)) }
}
