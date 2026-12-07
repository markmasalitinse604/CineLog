# Module CineLog

A Kotlin console application for managing movies and the watchlists they belong to.

The code is organised in layers:

* `ie.setu.models` – plain data classes (no logic).
* `ie.setu.persistence` – the `Serializer` abstraction and its JSON implementation.
* `ie.setu.services` – business rules, validation, the many-to-many link and reports.
* `ie.setu.ui` – console menus and keyboard input (the only layer that prints).
* `ie.setu.utils` – validation rules and sample data.
