# CricArena — Cricket Tournament Management System

A Java Swing desktop application for managing cricket teams, scheduled matches, match results, tournament standings, and a live-scoring demonstration. The project is structured as an Apache NetBeans Ant-based Java application and uses a PHP API with MySQL for account and tournament-data persistence.

> **Academic project:** Data Structures and Algorithms (DSA) — Java / NetBeans  
> **Repository note:** The Java source code and existing application resources are preserved from the submitted project archive. Documentation and GitHub configuration are the additions in this repository.

## Project Overview

CricArena provides a desktop interface to register teams, browse and search registered teams, schedule matches, record results, view standings, and operate a live-scoring screen. The Java application communicates with a PHP API; the API uses MySQL tables for users, tokens, teams, matches, and result-undo records.

The project includes custom Java implementations of an array, singly linked list, circular array queue, and array-based stack. These structures are connected to application operations and are also described in the existing DSA guide.

## Project Objectives

- Provide a desktop interface for basic cricket tournament administration.
- Manage team registration and scheduled match records.
- Record match results and support undo of the latest saved result.
- Display standings calculated from completed matches.
- Demonstrate core data structures through application operations.
- Demonstrate a basic live match scoring workflow.

## Main Features Verified in the Project

- Account registration and login through the PHP API.
- Team registration, team listing, search, and deletion.
- Match scheduling and deletion.
- Match result entry, result history, and undo of the latest result.
- Tournament overview, recent matches, upcoming matches, points table, and winner summary.
- FIFO ordering for the next scheduled match in the results workflow.
- Live DSA activity monitor in the dashboard and NetBeans Output.
- Live-scoring screen with custom overs, two Playing XIs, batter/bowler selection, delivery entry, ball undo, batting/bowling figures, and final team-score saving.

### Tournament format — implementation note

The inspected source provides match scheduling, results, points, and a winner summary. It does **not** establish a complete, enforced League Stage → Semi-Finals → Final bracket or automatic knockout progression. Therefore, this README does not claim that those stages are implemented.

## Technologies Used

- **Java** (source/target level configured as Java 21)
- **Java Swing** for the desktop GUI
- **Apache NetBeans** project structure
- **Apache Ant** build system
- **PHP** API
- **MySQL** database
- **XAMPP** as a convenient local Apache/MySQL/PHP environment

## Data Structures Implemented

| Data structure | Implementation | Application role |
|---|---|---|
| Array | `TeamArray` | Stores registered teams in a fixed-size array; supports add, find/search, access, and removal. |
| Singly linked list | `MatchLinkedList` | Stores match nodes and supports insertion, search, traversal from the head, and removal. |
| Circular array queue | `MatchQueue` | Maintains upcoming matches in FIFO order. |
| Array-based stack | `MatchStack` | Tracks saved match results in LIFO order for undo operations. |

The structures are custom Java classes under `src/cricarena/dsa/`. See [`docs/DSA_GUIDE.md`](docs/DSA_GUIDE.md) for operation details and complexity notes.

## Application Screenshots

The following screenshots were supplied from the CricArena application. They show the dashboard, team list, match scheduling, live scoring, results, points table, and tournament winner screens.

### Dashboard
![CricArena Dashboard](screenshots/dashboard.webp)

### Registered Teams
![Registered Teams](screenshots/teams.webp)

### Match Scheduling
![Match Scheduling](screenshots/match-scheduling.webp)

### Live Match Scoring
![Live Match Scoring](screenshots/live-scoring.webp)

### Match Results
![Match Results](screenshots/results.webp)

### Tournament Points Table
![Tournament Points Table](screenshots/points-table.webp)

### Tournament Winner
![Tournament Winner](screenshots/winner.webp)

## Project Structure

```text
CricArena/
├── database/
│   └── cricarena_db.sql
├── docs/
│   ├── DSA_GUIDE.md
│   ├── LIVE_SCORING_GUIDE.md
│   ├── PROJECT_OVERVIEW.md
│   └── TEST_REPORT.md
├── nbproject/                 # NetBeans project metadata and Ant build files
├── php_api/
│   ├── api.php
│   └── config.php
├── screenshots/               # Supplied application screenshots (WebP)
├── src/
│   └── cricarena/
│       ├── components/
│       ├── dsa/
│       ├── gui/
│       ├── main/
│       ├── models/
│       ├── services/
│       └── utils/
├── .gitignore
├── build.xml
├── manifest.mf
└── README.md
```

## Requirements

- JDK 21
- Apache NetBeans with Java SE and Ant project support
- XAMPP (or an equivalent local environment providing Apache, PHP, and MySQL)
- PHP PDO MySQL extension enabled

## Installation and Setup

### 1. Prepare the database

1. Start **Apache** and **MySQL** from the XAMPP Control Panel.
2. Open `http://localhost/phpmyadmin`.
3. Import `database/cricarena_db.sql`.
4. Confirm that the `cricarena_db` database and its tables were created.

### 2. Configure the PHP API

1. Copy the repository's `php_api` folder into the XAMPP web root, normally `C:\xampp\htdocs\`.
2. For the default Java API URL, name the copied folder `cricarena_api`, so the API file is at `C:\xampp\htdocs\cricarena_api\api.php`.
3. Keep `api.php` and `config.php` together.
4. Review `config.php` and set the local MySQL credentials if they differ from the XAMPP defaults. Do not commit real passwords or production credentials.
5. Open `http://localhost/cricarena_api/api.php` in a browser to check the API response.

The Java API client also tries the fallback paths documented in `ApiClient.java`. For a different folder or port, the client supports the JVM property `cricarena.api.url`, for example:

```text
-Dcricarena.api.url=http://localhost:8080/cricarena_api/api.php
```

Configure this as a VM option in the NetBeans project run settings if needed.

### 3. Open and run in NetBeans

1. Extract or clone this repository.
2. Open Apache NetBeans.
3. Select **File → Open Project**.
4. Select the `CricArena` repository folder (the folder containing `nbproject/` and `build.xml`).
5. Configure the project to use JDK 21.
6. Start XAMPP Apache and MySQL and confirm the PHP API responds.
7. Select **Clean and Build**, then **Run**.

The configured main class is `cricarena.main.Main`.

## Documentation

- [`docs/PROJECT_OVERVIEW.md`](docs/PROJECT_OVERVIEW.md) — architecture and verified scope.
- [`docs/DSA_GUIDE.md`](docs/DSA_GUIDE.md) — custom structures and operation complexity.
- [`docs/LIVE_SCORING_GUIDE.md`](docs/LIVE_SCORING_GUIDE.md) — live-scoring workflow and limitations.
- [`docs/TEST_REPORT.md`](docs/TEST_REPORT.md) — verification notes supplied with the project archive.

## Team Members

1. **Syed Irtiza Haider Kazmi**
2. **Liaqat Ali**

## Academic Project Information

- **Project:** CricArena — Cricket Tournament Management System
- **Category:** University Data Structures and Algorithms project
- **Language:** Java
- **IDE:** Apache NetBeans
- **Build system:** Apache Ant

## Important Notes and Limitations

- The Java custom data structures are in-memory structures; MySQL is used for persistent account and tournament records.
- Live-scoring Playing XI names and ball-by-ball details are held in memory for the current live-scoring window. The final team scores and winner are saved through the PHP API.
- Player profiles, persistent ball-by-ball history, innings-two delivery entry, and advanced cricket-law edge cases are not implemented according to the supplied live-scoring guide.
- The application requires the PHP API and database to be configured for account and tournament operations.
- The repository includes seven supplied application screenshots in `screenshots/`.

## License

No license file was present in the supplied project. Add a license only after the project owners decide which license they want to apply.
