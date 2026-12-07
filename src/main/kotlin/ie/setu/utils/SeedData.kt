package ie.setu.utils

import ie.setu.models.Genre
import ie.setu.models.Movie
import ie.setu.models.WatchStatus
import ie.setu.models.Watchlist
import ie.setu.models.WatchlistEntry
import ie.setu.services.MovieService
import ie.setu.services.WatchlistEntryService
import ie.setu.services.WatchlistService

/** Demo data, 20 movies, 4 lists, 17 links between them, loadInto replace data on demo-pack through replaceAll. */
object SeedData {

    val movies: List<Movie> = listOf(
        Movie(1, "The Shawshank Redemption", 1994, "Frank Darabont", Genre.DRAMA, 142),
        Movie(2, "The Godfather", 1972, "Francis Ford Coppola", Genre.DRAMA, 175),
        Movie(3, "The Dark Knight", 2008, "Christopher Nolan", Genre.ACTION, 152),
        Movie(4, "Inception", 2010, "Christopher Nolan", Genre.SCI_FI, 148),
        Movie(5, "Interstellar", 2014, "Christopher Nolan", Genre.SCI_FI, 169),
        Movie(6, "Pulp Fiction", 1994, "Quentin Tarantino", Genre.THRILLER, 154),
        Movie(7, "Spirited Away", 2001, "Hayao Miyazaki", Genre.ANIMATION, 125),
        Movie(8, "Toy Story", 1995, "John Lasseter", Genre.ANIMATION, 81),
        Movie(9, "The Matrix", 1999, "The Wachowskis", Genre.SCI_FI, 136),
        Movie(10, "Alien", 1979, "Ridley Scott", Genre.HORROR, 117),
        Movie(11, "Get Out", 2017, "Jordan Peele", Genre.HORROR, 104),
        Movie(12, "The Shining", 1980, "Stanley Kubrick", Genre.HORROR, 146),
        Movie(13, "Superbad", 2007, "Greg Mottola", Genre.COMEDY, 113),
        Movie(14, "The Grand Budapest Hotel", 2014, "Wes Anderson", Genre.COMEDY, 99),
        Movie(15, "Parasite", 2019, "Bong Joon-ho", Genre.THRILLER, 132),
        Movie(16, "Mad Max: Fury Road", 2015, "George Miller", Genre.ACTION, 120),
        Movie(17, "Free Solo", 2018, "Jimmy Chin", Genre.DOCUMENTARY, 100),
        Movie(18, "Up", 2009, "Pete Docter", Genre.ANIMATION, 96),
        Movie(19, "Gladiator", 2000, "Ridley Scott", Genre.ACTION, 155),
        Movie(20, "Back to the Future", 1985, "Robert Zemeckis", Genre.SCI_FI, 116)
    )

    val watchlists: List<Watchlist> = listOf(
        Watchlist(1, "Weekend Picks", "Easy watching for Saturday night"),
        Watchlist(2, "Nolan Marathon", "Every Christopher Nolan film in the catalogue"),
        Watchlist(3, "Halloween Horror"),
        Watchlist(4, "Movie Night with Friends", "Crowd-pleasers for a group")
    )

    val entries: List<WatchlistEntry> = listOf(
        WatchlistEntry(1, 1, 14, WatchStatus.WATCHED, 8),
        WatchlistEntry(2, 1, 18, WatchStatus.WATCHED, 9),
        WatchlistEntry(3, 1, 8, WatchStatus.PLANNED),
        WatchlistEntry(4, 1, 13, WatchStatus.DROPPED),
        WatchlistEntry(5, 1, 7, WatchStatus.PLANNED),
        WatchlistEntry(6, 2, 3, WatchStatus.WATCHED, 10),
        WatchlistEntry(7, 2, 4, WatchStatus.WATCHED, 9),
        WatchlistEntry(8, 2, 5, WatchStatus.WATCHING),
        WatchlistEntry(9, 3, 10, WatchStatus.WATCHED, 8),
        WatchlistEntry(10, 3, 11, WatchStatus.PLANNED),
        WatchlistEntry(11, 3, 12, WatchStatus.WATCHED, 7),
        WatchlistEntry(12, 4, 9, WatchStatus.WATCHED, 9),
        WatchlistEntry(13, 4, 16, WatchStatus.PLANNED),
        WatchlistEntry(14, 4, 20, WatchStatus.WATCHED, 8),
        WatchlistEntry(15, 4, 3, WatchStatus.WATCHED, 9),
        WatchlistEntry(16, 4, 6, WatchStatus.DROPPED),
        WatchlistEntry(17, 4, 15, WatchStatus.PLANNED)
    )

    fun loadInto(movieService: MovieService, watchlistService: WatchlistService, entryService: WatchlistEntryService) {
        movieService.replaceAll(movies)
        watchlistService.replaceAll(watchlists)
        entryService.replaceAll(entries)
    }
}
