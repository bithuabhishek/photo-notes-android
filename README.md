# Photo Notes

An Android app to capture or pick images, attach notes, view EXIF metadata, and search through everything later. Built as part of a take-home assignment.

---

## What it does

- Pick one or multiple images from gallery, or take one with camera
- Reads EXIF metadata automatically (capture date, GPS if embedded)
- Attach a text note to each image
- Everything saved locally with Room, works offline
- Search notes including special characters (é, #, @, etc.)
- Sort by newest, oldest, A→Z, Z→A
- Two-column grid layout
- Swipe left to delete, tap to edit
- Paginated list — loads 20 at a time, fetches more as you scroll

---

## Stack

| Library | Usage |
|---------|-------|
| Kotlin + Coroutines | Async, no callbacks |
| Jetpack Compose | UI |
| StateFlow | Screen state management |
| Hilt | Dependency injection |
| Room + Paging 3 | Local DB with paginated queries |
| Navigation Compose | Single-activity navigation |
| Coil | Image loading |
| ExifInterface | Date/GPS extraction |
| Material 3 | Theming and components |

---

## Architecture

Three layers, each only talks to the one below it.

```
presentation/
    ui/          → Compose screens
    viewmodel/   → StateFlow + paging logic

domain/
    model/       → PhotoNote, ExifData, SortOrder
    repository/  → interface
    usecase/     → one class per operation

data/
    local/       → Room Entity, DAO, Database
    mapper/      → Entity ↔ Domain
    repository/  → implements domain interface
    utils/       → ExifExtractor, ImageCompressor

di/              → Hilt modules
```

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
│       ├── GetPagedNotesUseCase.kt
│       ├── SaveNoteUseCase.kt
│       ├── DeleteNoteUseCase.kt
│       ├── SearchNotesUseCase.kt
│       └── SearchNotesPagedUseCase.kt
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
3. Wait for Gradle sync
4. Run on device or emulator (API 26+)

No API keys, no backend.

---

## Permissions

- `CAMERA` — optional, gallery still works without it
- `READ_MEDIA_IMAGES` (API 33+) or `READ_EXTERNAL_STORAGE` — for gallery

Both requested at runtime when needed.

---

## Some decisions

**Pagination** — Room's `PagingSource` feeds Paging 3 directly. Each sort order has its own `ORDER BY` query so sort happens in SQL, not in memory. `SearchParams` combines query + sort into one signal so `flatMapLatest` fires a single new `PagingSource` whenever either changes.

**Multi-select gallery** — `GetMultipleContents` replaces `GetContent`. Picking one image shows the preview as before. Picking multiple saves each as a separate note in sequence, then navigates back with a count snackbar.

**Image compression** — images are scaled to max 1080px and saved as 80% JPEG before going into Room. Prevents the app from eating storage on older devices.

**EXIF handling** — missing date or GPS is handled gracefully. A lot of gallery images have EXIF stripped, especially screenshots and downloads.

**`createdAt` preserved on edit** — the original timestamp is stored in state when loading an existing note and passed back on save. Editing a note doesn't reset its position in the "oldest" sort.

**Sort in SQL not memory** — the DAO has separate queries per sort order. In-memory sort on `PagingData` isn't straightforward and would break pagination semantics.

---

## Limitations

- No markdown in notes, plain text only
- No cloud backup
- Multi-select saves with the same note text for all images — you'd edit them individually after

---

## Tests

```bash
./gradlew test
```

Covers model defaults, sort correctness, search edge cases including special characters, and timestamp preservation on edit.

---

## Requirements

| Requirement | Status |
|-------------|--------|
| Camera / gallery | done |
| Multi-select gallery | done |
| EXIF date + GPS | done |
| Add / edit notes | done |
| Room persistence | done |
| Pagination (Paging 3) | done |
| Search with special chars | done |
| Sort by date / name | done |
| Grid layout | done |
| Image compression | done |
| MVVM + StateFlow | done |
| Hilt DI | done |
| Coroutines + Flow | done |
| Error handling | done |
