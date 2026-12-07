# CineLog

![CI](https://github.com/markmasalitinse604/CineLog/actions/workflows/ci.yml/badge.svg)

CineLog is a console app in Kotlin to keep your movies and watchlists in one place.

## Why

I always had lists of movies to watch in notes and chats and could never find them.
With CineLog you have one catalogue of movies and you can put them in as many watchlists as you want,
mark what you watched, give a rating and see some stats. It works offline in the terminal.

## Features

| Part | What you can do |
|---|---|
| Movies | add, list, update, delete, search by title or director, filter by genre or decade |
| Watchlists | create, list, update, delete (movies stay when a list is deleted) |
| Movies in watchlists | add a movie to a list, change status and rating, remove it, see all lists of a movie |
| Reports | list summary, top rated, movies not in any list, dropped movies |
| Data | saved to json on exit and loaded on start, sample data for a quick demo |

Input is checked everywhere: wrong numbers are asked again, year must be 1888 to next year,
runtime 1-600 min, rating 1-10 and only for watched movies, no duplicate movies or list names,
and delete asks to confirm.

## How it is built

- `models` - data classes: Movie, Watchlist, WatchlistEntry (the link between movie and list)
- `persistence` - Serializer interface and JSONSerializer to save and load lists
- `services` - all logic and rules, CrudService is the parent so code is not repeated
- `ui` - menus and keyboard input, the only part that prints
- `utils` - validation rules and sample data

`Main.kt` creates all services and gives each one what it needs, so every service can be tested alone with a fake serializer.

## Getting started

You need JDK 17 or newer.

    ./gradlew run          # run the app
    ./gradlew build        # compile, test, lint and make the jar
    java -jar build/libs/cinelog-1.0.0.jar

Data is saved in `data/`. On first start the app asks if you want to load sample data.
Every [release](https://github.com/markmasalitinse604/CineLog/releases) has a ready jar.

## Tests and tools

| Tool | Command | What for |
|---|---|---|
| JUnit 5 | `./gradlew test` | 83 tests for services, saving, validation and sample data |
| JaCoCo | `./gradlew jacocoTestReport` | coverage report |
| ktlint | `./gradlew ktlintCheck` | code style |
| Dokka | `./gradlew dokkaGenerate` | docs from comments, published to GitHub Pages |

GitHub Actions builds and tests every push and pull request. When a release is published the jar is added to it.

## How it was developed

Every feature started as an issue, was done on its own branch with small commits
and merged with a pull request after CI was green, then the branch was deleted.

| Issue | Branch | Release |
|---|---|---|
| #1 Set up project | `project-setup` | |
| #2 Movie CRUD | `movie-crud` | |
| #3 Search and filter movies | `movie-search` | V1.0 |
| #4 Watchlist CRUD | `watchlist-crud` | |
| #5 Movies in watchlists (many-to-many) | `watchlist-entries` | V2.0 |
| #6 Reports | `reports` | V3.0 |
| #7 Sample data | `sample-data` | |
| #8 Release workflow | `release-workflow` | V4.0 |
| #9 README | `documentation` | V5.0 |

## Help

If something does not work open an [issue](https://github.com/markmasalitinse604/CineLog/issues)
and write what you did and what happened.

## Maintainer

[@markmasalitinse604](https://github.com/markmasalitinse604), app assignment for Software Development Tools at SETU.
