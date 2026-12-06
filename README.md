# ApiApplication

An offline-first Android companion app for a student portal. It pulls **scores**, **PDF documents**, and **new courses** from a REST API, persists everything locally with Room, and presents it in a polished Material 3 interface with a real calendar view, light/dark themes, and pull-to-refresh.

The app is built with **Jetpack Compose**, **Kotlin 2.3**, **Room (KSP)**, **Retrofit**, and **Coil**, and follows a clean layered architecture with unidirectional data flow.

---

## Table of Contents

- [Features](#features)
- [Architecture](#architecture)
  - [High-Level Overview](#high-level-overview)
  - [Layer Responsibilities](#layer-responsibilities)
  - [Sync Data Flow](#sync-data-flow)
  - [Screen Structure](#screen-structure)
- [Project Structure](#project-structure)
- [Tech Stack](#tech-stack)
- [Data Layer](#data-layer)
  - [API Contract](#api-contract)
  - [Room Schema](#room-schema)
  - [Type Converters](#type-converters)
- [Jalali Calendar Engine](#jalali-calendar-engine)
- [Theming](#theming)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Running the Backend](#running-the-backend)
  - [Connecting the App](#connecting-the-app)
  - [Build & Test](#build--test)
- [Design Decisions](#design-decisions)
- [Roadmap](#roadmap)

---

## Features

| Feature | Description |
|---|---|
| **Offline-first data** | Every fetch is written to Room in a transaction; the UI renders from the database, never directly from the network. Data survives process death and works offline. |
| **Three dedicated screens** | Scores, PDFs, and New Courses each have their own screen, ViewModel, and local table, reachable from a Material 3 `NavigationBar`. |
| **Expandable score cards** | Grade badge, animated average progress, GPA, homework completion, semesters, and attendance details per subject. |
| **True attendance calendar** | A real 7-column calendar grid (Saturday-first) generated from Solar Hijri (Jalali) dates. Present days are filled, absent days are outlined in error red. |
| **Material You theming** | Hand-crafted light and dark palettes with full surface-container tokens, plus a runtime theme toggle in the top app bar. |
| **Pull-to-refresh** | Material 3 `PullToRefreshBox` on every screen with snackbar error reporting. |
| **Course imagery** | Coil loads course thumbnails; titles are overlaid with a gradient scrim and a floating start-date chip. |
| **Verified date math** | The Jalali conversion is unit-tested against `java.time` across 1,700+ dates plus known Nowruz anchors. |

---

## Architecture

### High-Level Overview

```mermaid
flowchart TB
    subgraph UI["UI Layer · Jetpack Compose + Material 3"]
        direction TB
        AR["AppRoot<br/>Scaffold · TopAppBar · NavigationBar"]
        subgraph SCREENS["Screens (stateless where possible)"]
            direction LR
            SS["ScoresScreen"]
            PS["PdfsScreen"]
            CS["CoursesScreen"]
        end
        subgraph VMS["ViewModels"]
            direction LR
            SVM["ScoresViewModel"]
            PVM["PdfsViewModel"]
            CVM["CoursesViewModel"]
        end
        COMP["Shared components<br/>MonthCalendar · HeroHeader · GradeBadge"]
    end

    subgraph DATA["Data Layer"]
        REPO["AppRepository"]
        API["ApiService<br/>(Retrofit)"]
        DB[("Room Database<br/>api_app_database")]
        UTIL["JalaliCalendar<br/>(pure Kotlin)"]
    end

    SERVER[("REST API<br/>http://localhost:3000")]

    AR --> SS & PS & CS
    SS --> SVM
    PS --> PVM
    CS --> CVM
    SS -.-> COMP
    SVM --> REPO
    PVM --> REPO
    CVM --> REPO
    REPO -- "HTTP GET" --> API
    API <--> SERVER
    REPO -- "replaceAll() in @Transaction" --> DB
    DB -- "Flow&lt;List&lt;Entity&gt;&gt;" --> REPO
    REPO -- "Flow" --> VMS
    SS -.-> UTIL
```

### Layer Responsibilities

```mermaid
flowchart LR
    A["UI<br/>Compose screens"] -->|"user intent<br/>(refresh, expand)"| B["ViewModel<br/>StateFlow + viewModelScope"]
    B -->|"suspend calls"| C["Repository<br/>single source of truth"]
    C -->|"Retrofit GET"| D["Remote API"]
    C -->|"upsert / replace"| E[("Room")]
    E -->|"Flow emissions"| C
    C -->|"Flow&lt;List&lt;Entity&gt;&gt;"| B
    B -->|"StateFlow&lt;UiState&gt;"| A
```

| Layer | Responsibility | Key Types |
|---|---|---|
| **UI** | Rendering, gestures, navigation, theming. Screens collect `StateFlow` with `collectAsStateWithLifecycle()`. | `AppRoot`, `ScoresScreen`, `PdfsScreen`, `CoursesScreen`, `MonthCalendar`, `HeroHeader` |
| **ViewModel** | Screen-scoped state machines. Kicks off an initial sync, exposes `StateFlow` of DB data and a `SyncState`. | `ScoresViewModel`, `PdfsViewModel`, `CoursesViewModel`, `SyncState` |
| **Repository** | Single source of truth. Fetches from the network and writes to Room; exposes database `Flow`s upward. | `AppRepository` |
| **Data (remote)** | Typed Retrofit endpoints and response models. | `ApiService`, `ApiClient`, `Score`, `Pdf`, `NewCourse` |
| **Data (local)** | Room entities, DAOs, and JSON type converters for nested objects. | `ScoreEntity`, `PdfEntity`, `CourseEntity`, `ScoreDao`, `PdfDao`, `CourseDao`, `Converters` |
| **Domain util** | Pure, testable date math for the attendance calendar. | `JalaliCalendar` |

### Sync Data Flow

The UI is **never** populated directly from a network response — it is always populated from Room.

```mermaid
sequenceDiagram
    autonumber
    participant VM as ViewModel
    participant R as AppRepository
    participant API as Retrofit
    participant DB as Room
    participant UI as Compose

    Note over VM: init { refresh() }
    VM->>VM: SyncState = Loading
    VM->>R: syncScores()
    R->>API: GET /scores
    API-->>R: List<Score>
    R->>DB: @Transaction { deleteAll(); insertAll(mapped) }
    DB-->>R: Flow emits new list
    R-->>VM: StateFlow update
    VM->>VM: SyncState = Success
    DB-->>UI: Recomposition with fresh data
    Note over VM,UI: On IOException → SyncState.Error<br/>UI keeps showing last cached data + snackbar
```

**Error resilience:** because rendering reads from Room, a failed network call shows a snackbar but the previously cached data remains visible. The `SyncState` machine is `Idle → Loading → Success | Error`.

### Screen Structure

```mermaid
flowchart TB
    MA["MainActivity<br/>theme state + edge-to-edge"] --> TH["ApiApplicationTheme<br/>(light / dark palette)"]
    TH --> AR["AppRoot"]
    AR --> TB["CenterAlignedTopAppBar + theme toggle"]
    AR --> NB["NavigationBar<br/>Scores · PDFs · Courses"]
    AR --> CF["Crossfade(page)"]
    CF --> S1["ScoresScreen<br/>HeroHeader + expandable ScoreCards<br/>└ Attendance MonthCalendar<br/>└ Homework · Semesters"]
    CF --> S2["PdfsScreen<br/>HeroHeader + PdfCards"]
    CF --> S3["CoursesScreen<br/>HeroHeader + image CourseCards"]
```

---

## Project Structure

```
app/src/main/java/com/example/apiapplication/
├── MainActivity.kt                     # Edge-to-edge host, theme state + toggle
├── data/
│   ├── api/
│   │   ├── ApiClient.kt                # Retrofit singleton, BASE_URL
│   │   └── ApiService.kt               # GET /scores, /pdfs, /new_courses
│   ├── db/
│   │   ├── AppDatabase.kt              # Room database singleton
│   │   ├── Daos.kt                     # ScoreDao, PdfDao, CourseDao
│   │   ├── Converters.kt               # JSON ↔ List<...> type converters
│   │   └── Entities.kt                 # ScoreEntity, PdfEntity, CourseEntity
│   ├── model/
│   │   └── Models.kt                   # API DTOs (snake_case wire format)
│   ├── repository/
│   │   └── AppRepository.kt            # Fetch → persist → observe; DTO → entity mapping
│   └── util/
│       └── JalaliCalendar.kt           # Solar Hijri ↔ JDN ↔ Gregorian, weekdays
└── ui/
    ├── AppRoot.kt                      # Scaffold, bottom nav, crossfade
    ├── components/
    │   ├── AttendanceCalendar.kt       # 7-column MonthCalendar + legend
    │   └── Common.kt                   # HeroHeader, GradeBadge, EmptyState, RefreshableBox
    ├── screens/
    │   ├── ScoresScreen.kt             # Expandable cards + calendar grouping
    │   ├── PdfsScreen.kt               # Document library cards
    │   └── CoursesScreen.kt            # Image cards with scrim overlay
    ├── theme/
    │   ├── Color.kt                    # Light + dark Material You tokens
    │   ├── Theme.kt                    # ApiApplicationTheme
    │   └── Type.kt                     # Typography
    └── viewmodel/
        └── AppViewModels.kt            # Scores/Pdfs/Courses ViewModels + SyncState
app/src/test/java/com/example/apiapplication/
├── ExampleUnitTest.kt
└── JalaliCalendarTest.kt               # Weekday/Nowruz/round-trip verification
```

---

## Tech Stack

| Concern | Choice | Version |
|---|---|---|
| Language | Kotlin | 2.3.21 |
| Build | AGP (built-in Kotlin) | 9.2.1 |
| UI toolkit | Jetpack Compose + Material 3 (BOM) | 2026.02.01 |
| Navigation | State-driven `NavigationBar` + `Crossfade` | — |
| Architecture | ViewModel + StateFlow + Repository | lifecycle 2.9.4 |
| Networking | Retrofit + Gson converter | 3.0.0 |
| Persistence | Room (runtime / ktx / compiler via KSP) | 2.8.5 |
| Codegen | KSP | 2.3.13 |
| Images | Coil Compose | 2.7.0 |
| Async | Kotlin Coroutines + Flow | (bundled) |
| Tests | JUnit 4 | 4.13.2 |

Dependency versions are centralized in [`gradle/libs.versions.toml`](gradle/libs.versions.toml).

---

## Data Layer

### API Contract

Base URL: `http://10.0.2.2:3000/` (emulator alias for the host machine's `localhost`).

| Method | Endpoint | Returns |
|---|---|---|
| `GET` | `/scores` | `List<Score>` |
| `GET` | `/pdfs` | `List<Pdf>` |
| `GET` | `/new_courses` | `List<NewCourse>` |

`Score` objects are rich and nested:

```jsonc
{
  "subject": "IRC",
  "student": "mustafa",
  "category": "English",
  "subject_average": 88,
  "subject_grade": "B",
  "subject_gpa": 3,
  "ShowMonoTab": "IRC",
  "monograph":   [ /* id, title, nic, amount, status, ... */ ],
  "attendance":  [ /* id, month, attendees, teacher, time, created_at, ... */ ],
  "semesters":   [ /* semester_name, semester_avg, scores[] */ ],
  "homework":    [ /* id, note, is_completed, created_at */ ],
  "homework_count": 2,
  "homework_completed_count": 0,
  "homework_completion_rate": 0
}
```

The `attendees` field is either `null` (absent) or a JSON string such as:

```json
[{"status": "present", "full_date": "1405-06-09"}]
```

### Room Schema

Database: `api_app_database` (version 1)

| Table | Primary Key | Notes |
|---|---|---|
| `scores` | `subject` | Nested lists stored via `TypeConverters` as JSON columns |
| `pdfs` | `id` | Flat rows sorted by `createdAt DESC` in the DAO |
| `new_courses` | `id` | Sorted by `startAt ASC` in the DAO |

All DAOs expose:

```kotlin
fun observeAll(): Flow<List<Entity>>     // UI reads this
suspend fun insertAll(items: List<Entity>) // REPLACE conflict strategy
suspend fun deleteAll()
@Transaction suspend fun replaceAll(items) // atomic refresh
```

### Type Converters

`ScoreEntity` keeps its nested collections strongly typed. A single Gson instance converts `List<Monograph>`, `List<Attendance>`, `List<Semester>`, and `List<Homework>` to and from JSON strings behind the scenes:

```kotlin
@TypeConverter fun attendanceToJson(list: List<Attendance>): String = toJson(list)
@TypeConverter fun jsonToAttendance(json: String): List<Attendance> = fromJson(json)
```

The UI therefore consumes fully typed models (`score.attendance`, `score.homework`, ...) without ever handling raw JSON.

---

## Jalali Calendar Engine

The attendance data uses the Solar Hijri calendar (`1405-06-09`). To position days correctly in a grid, `JalaliCalendar` implements the classical jalaali conversion (Julian Day Number based):

```kotlin
JalaliCalendar.toJdn(1405, 6, 9)        // Julian Day Number
JalaliCalendar.fromJdn(jdn)             // → JalaliDate(1405, 6, 9)
JalaliCalendar.toGregorian(1405, 1, 1)  // → GregorianDate(2026, 3, 21)
JalaliCalendar.daysInMonth(1405, 6)     // 31
JalaliCalendar.dayOfWeek(1405, 6, 9)    // 0 = Saturday ... 6 = Friday
```

Unit tests (`JalaliCalendarTest`) verify:

- Nowruz anchors: `1400-01-01 → 2021-03-21`, `1405-01-01 → 2026-03-21`
- Weekday parity against `java.time.LocalDate` across `1400..1410` x `1..12` x representative days
- Month-length structure and JDN round-trips for every year edge case

The UI groups attendance rows by `YYYY-MM` (from `created_at`), derives a `Map<dayOfMonth, PRESENT|ABSENT>`, and renders one `MonthCalendar` per month.

---

## Theming

`ApiApplicationTheme` ships two complete, hand-authored Material You palettes:

| Token group | Light | Dark |
|---|---|---|
| Primary | `#6750A4` | `#D0BCFF` |
| Background / Surface | `#FDF8FF` | `#141218` |
| Surface containers | `#F7F2FA` → `#E6E0E9` | `#0F0D13` → `#36343B` |
| Error | `#B3261E` | `#F2B8B5` |

The app intentionally does **not** use dynamic color, so branding is identical on every device. The theme is toggled from the top app bar; status/navigation bar icon contrast follows it via `SystemBarStyle`.

---

## Getting Started

### Prerequisites

- Android Studio (latest stable) with a JDK 17+ toolchain
- Android SDK 36 (compile/target), minimum SDK 24
- A running backend that serves `scores`, `pdfs`, and `new_courses` on port `3000`

### Running the Backend

Serve the sample payload (see [`ulfat.json`](ulfat.json)) with any static server:

```bash
npx json-server --watch ulfat.json --port 3000
```

### Connecting the App

The base URL lives in [`ApiClient.kt`](app/src/main/java/com/example/apiapplication/data/api/ApiClient.kt):

```kotlin
const val BASE_URL = "http://10.0.2.2:3000/"
```

| Target | Setup |
|---|---|
| **Emulator** | Works as-is — `10.0.2.2` is the host's loopback |
| **Physical device (USB)** | `adb reverse tcp:3000 tcp:3000`, then change `BASE_URL` to `http://localhost:3000/` |
| **Physical device (Wi-Fi)** | Change `BASE_URL` to your machine's LAN IP, e.g. `http://192.168.1.20:3000/` |

Cleartext HTTP is enabled for local development (`android:usesCleartextTraffic="true"`). Remove it and use HTTPS for production builds.

### Build & Test

```bash
# Build the debug APK
./gradlew :app:assembleDebug

# Run unit tests (includes JalaliCalendar verification)
./gradlew :app:testDebugUnitTest
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`

---

## Design Decisions

- **Room as the source of truth.** Screens observe database `Flow`s, not network responses. Refresh swaps data atomically inside a transaction, which prevents flicker and partial states.
- **No DI framework.** The database and Retrofit client are singletons; the repository is constructed once in `AppRoot`. This keeps the footprint small — Hilt/Koin can be added later without touching the data layer's shape.
- **Typed persistence.** Nested API collections are stored through explicit `TypeConverter`s rather than blindly persisting raw payloads, so the UI stays type-safe.
- **ViewModels own sync.** Each screen fetches its own route on creation, keeping screens independent and fast to load.
- **Testable date logic.** All Jalali math is pure Kotlin with no Android dependencies, allowing fast JVM tests.
- **State-driven navigation.** With only three top-level destinations, a `NavigationBar` + `Crossfade` avoids the overhead of a nav graph while still keeping one composable per screen.

---

## Roadmap

- Persist the theme preference with DataStore across cold starts
- Withdraw/add course actions and document open/download intents
- Search and filter chips per screen
- Paging for large document libraries
- Migrate local-server samples to a versioned API contract
- Introduce Hilt and a Navigation-Compose graph as the app grows

---

## License

This project is provided for educational purposes. Add a license of your choice before distributing.
