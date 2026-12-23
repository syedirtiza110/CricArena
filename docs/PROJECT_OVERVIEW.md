# CricArena — Project Overview

## Architecture

The inspected application follows this request and persistence flow:

```text
Java Swing GUI
     |
     v
ApiClient (HTTP / JSON)
     |
     v
PHP API (php_api/api.php)
     |
     v
MySQL database (cricarena_db)
```

The Java application also maintains custom in-memory DSA structures in `TournamentData`:

- `TeamArray` stores loaded and newly registered teams.
- `MatchLinkedList` stores match records.
- `MatchQueue` maintains scheduled, incomplete matches in FIFO order.
- `MatchStack` tracks result changes for LIFO undo behaviour.

`DsaActivityMonitor` reports selected operations to the dashboard and standard output. Database hydration uses dedicated `load()` methods and does not log those loads as new user operations.

## Source organization

- `gui/`: welcome, dashboard, and live-scoring windows.
- `components/`: reusable sidebar and header panels.
- `dsa/`: custom data structure implementations.
- `models/`: `Team` and `Match` model classes.
- `services/`: Java HTTP API client.
- `utils/`: JSON parser, theme constants, tournament state, and DSA activity monitor.
- `php_api/`: PHP endpoints and database configuration.
- `database/`: MySQL schema.

## Verified application scope

The source includes account registration/login, team management, match scheduling/deletion, result entry and undo, standings, and a live-scoring interface. The source does not establish an automatic league/semi-final/final tournament bracket. Live ball-by-ball details are not persisted; the final team scores are sent to the existing API.

## Configuration

The NetBeans project metadata specifies Java source and target level 21 and main class `cricarena.main.Main`. The project is an Ant-based NetBeans Java SE project. Configure the PHP API and MySQL database as described in the repository README before using network-backed features.
