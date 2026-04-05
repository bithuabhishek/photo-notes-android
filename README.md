# Photo Notes

An Android app to capture or pick images, attach notes to them, view EXIF metadata, and search through everything later. Built as part of a take-home assignment, but tried to keep the code as close to production-quality as I could.

---

## What it does

- Pick an image from gallery or take one with camera
- Automatically reads EXIF metadata (capture date, GPS coordinates if available)
- Attach a text note to the image
- All notes saved locally with Room — works fully offline
- Search through notes with any characters including special ones (é, #, @, etc.)
- Sort by newest, oldest, name A→Z or Z→A
- Two-column grid layout so images are front and center
- Swipe left on any card to delete it
- Tap any note to edit the text or swap the image

---

## Tech stack

| What | Why |
|------|-----|
| Kotlin + Coroutines | Modern async, no callback hell |
| Jetpack Compose | Declarative UI, less boilerplate than XML |
| StateFlow | Single source of truth for each screen |
| Hilt | Dependency injection — keeps things testable |
| Room | Local persistence with Flow support |
| Navigation Compose | Single-activity, type-safe routes |
| Coil | Efficient image loading and caching |
| ExifInterface | Extract date/GPS from image files |
| Material 3 | Dynamic theming, modern components |

---

## Architecture

Clean Architecture with three layers. Each layer only talks to the one below it — UI never touches the database directly.

```
presentation/
    ui/          → Compose screens
    viewmodel/   → StateFlow, business logic glue

domain/
    model/       → PhotoNote, ExifData, SortOrder
    repository/  → interface only, no implementation
    usecase/     → one class per operation

data/
    local/       → Room Entity, DAO, Database
    mapper/      → converts Entity ↔ Domain model
    repository/  → implements domain interface
    utils/       → ExifExtractor, ImageCompressor

di/              → Hilt modules
```

The domain layer has zero Android dependencies. You could theoretically run use case logic on a server.

---

## Project structure

```
app/src/main/java/com/abhishek/photonotes/
├── PhotoNotesApp.kt
├── MainActivity.kt
├── data/
│   ├── local/
│   │   ├── PhotoNoteDatabase.kt
│   │   ├── PhotoNoteDao.kt
│   │   └── PhotoNoteEntity.kt
│   ├── mapper/
│   │   └── PhotoNoteMapper.kt
│   ├── repository/
│   │   └── PhotoNoteRepositoryImpl.kt
│   └── utils/
│       ├── ExifExtractor.kt
│       └── ImageCompressor.kt
├── di/
│   ├── DatabaseModule.kt
│   └── RepositoryModule.kt
├── domain/
│   ├── model/
│   │   ├── PhotoNote.kt
│   │   ├── ExifData.kt
│   │   └── SortOrder.kt
│   ├── repository/
│   │   └── PhotoNoteRepository.kt
│   └── usecase/
│       ├── GetAllNotesUseCase.kt
│       ├── GetNoteByIdUseCase.kt
│       ├── SaveNoteUseCase.kt
│       ├── DeleteNoteUseCase.kt
│       └── SearchNotesUseCase.kt
└── presentation/
    ├── ui/
    │   ├── NoteListScreen.kt
    │   ├── AddEditScreen.kt
    │   └── PhotoNotesNavGraph.kt
    └── viewmodel/
        ├── NoteListViewModel.kt
        └── AddEditViewModel.kt
```

---

## How to run

1. Clone the repo
2. Open in Android Studio Hedgehog or newer
3. Let Gradle sync finish
4. Run on a device or emulator with API 26+

No API keys needed, no backend, fully self-contained.

---

## Permissions

- `CAMERA` — optional, app works with gallery only if denied
- `READ_MEDIA_IMAGES` (API 33+) or `READ_EXTERNAL_STORAGE` (older) — for gallery access

Both are requested at runtime when the user taps the relevant button.

---

## A few decisions worth mentioning

**Image compression before saving** — gallery images can easily be 4–8 MB. Before saving to local storage, the app scales them down to max 1080px width and compresses to 80% JPEG quality. Keeps the app from eating storage on older devices.

**EXIF error handling** — not every image has metadata. Some gallery images are stripped of EXIF entirely. The app handles missing date and GPS gracefully instead of crashing.

**Search with `flatMapLatest` + `debounce`** — search cancels in-flight DB queries when you type a new character. With 300ms debounce it hits the DB roughly once per word rather than once per keystroke.

**`createdAt` preserved on edit** — when you update a note's text, the original creation timestamp is kept. This matters for the "oldest" sort to stay consistent.

**In-memory sort vs SQL ORDER BY** — sorting is done in the ViewModel after the Room query returns. Slightly less efficient for very large datasets but keeps the DAO clean and makes it trivial to change sort logic without touching SQL.

---

## Known limitations

- No pagination — if someone has thousands of notes it'll load all of them at once
- No markdown rendering in notes, just plain text
- Edit mode doesn't show a "last modified" timestamp, only original creation time
- No cloud sync

---

## Tests

Basic unit tests cover model defaults, sort logic correctness, search edge cases, and the `createdAt` preservation bug. Run them with:

```bash
./gradlew test
```

---

## Requirements met

| Requirement | Status |
|-------------|--------|
| Camera / gallery capture | done |
| EXIF date + location | done |
| Add / edit notes | done |
| Room persistence | done |
| Search with special characters | done |
| Dynamic filtering | done |
| List with thumbnail, note, date | done (grid layout) |
| Image compression | done |
| Sorting by date / name | done |
| MVVM + StateFlow | done |
| Hilt DI | done |
| Coroutines + Flow | done |
| Error handling | done |
| Null safety | done |
