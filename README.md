# CineLog

![CI](https://github.com/markmasalitinse604/CineLog/actions/workflows/ci.yml/badge.svg)

CineLog is a Kotlin console app for keeping track of movies and the watchlists they belong to.

## Features

- movies: add, list, update and delete (title, year, director, genre, runtime)
- search movies by title or director
- filter movies by genre or by decade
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
