# CineLog

![CI](https://github.com/markmasalitinse604/CineLog/actions/workflows/ci.yml/badge.svg)

CineLog is a Kotlin console app for keeping track of movies and the watchlists they belong to.

## Features

- movies: add, list, update and delete (title, year, director, genre, runtime)
- search movies by title or director
- filter movies by genre or by decade
- watchlists: create, list, update and delete
- add movies to watchlists, one movie can be in many lists (many-to-many)
- set status (planned, watching, watched, dropped) and rating 1-10
- see in which lists a movie is, deleting a movie or a list also removes its entries
- reports: list summary, top rated movies, movies not in any list, dropped movies
- sample data to try the app fast, it asks on first start and its also in main menu
- all data is saved to json files in `data/`

## Getting started

Requires JDK 17+.

```bash
./gradlew run                       # run from source
./gradlew build                     # compile, test, lint and build the jar
java -jar build/libs/cinelog-1.0.0.jar
```

## Tooling

| Tool | Task |
|---|---|
| JUnit 5 + JaCoCo | `./gradlew test` (coverage report in `build/reports/jacoco`) |
| ktlint | `./gradlew ktlintCheck` / `./gradlew ktlintFormat` |
| Dokka | `./gradlew dokkaGenerate` (KDoc site in `build/dokka/html`) |

Every push and pull request is built and tested by GitHub Actions.

When a release is published GitHub Actions builds the app and adds the jar to the release.
