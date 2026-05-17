# INCERIA: Incident Management and Emergency Disptach System

A **JavaFX desktop application** for reporting, tracking, and resolving emergency incidents across city locations — with role-based access for Citizens, Admins, and Response Teams.

---

## Overview

The system allows citizens to report emergencies (fire, theft, accidents), admins to manage and assign response teams, and teams to update incident status in real time. All actions by any actor are instantly reflected across the system through a **shared SQL Server database**, ensuring every user always sees the latest state.

---

## Project Structure

```
├── UILayer.java          # Presentation layer — JavaFX UI (dark/light mode)
├── BusinessLayer.java    # Business logic — controllers, services, facade
├── DataLayer.java        # Data layer — models, repositories, DB handler
└── README.md
```

---

## Architecture — 3-Layer Design

| Layer | File | Responsibility |
|---|---|---|
| **UI Layer** | `UILayer.java` | All JavaFX screens and user interactions |
| **Business Layer** | `BusinessLayer.java` | Controllers, map service, validation, rules |
| **Data Layer** | `DataLayer.java` | Models, repositories, SQL Server connection |

---

## Shared Database — Real-Time Sync Across All Actors

The system uses a **single shared Microsoft SQL Server database** accessed via JDBC. This means:

- Any incident reported by a **Citizen** is immediately visible to the **Admin** and the assigned **Response Team**
- Any status update made by a **Team** (e.g. marking arrival or resolution) is instantly reflected in the **Citizen's** view
- Any dispute raised or resolved by any actor updates the same record — no stale data, no manual sync needed

The `DBHandler` class manages the connection as a **Singleton**, so all repositories across the app share one live connection to the same database instance. If the DB is unreachable, the app gracefully falls back to in-memory storage so it remains functional offline.

---

##  Actors & Their Roles

| Actor | Capabilities |
|---|---|
| **Citizen** | Register, report incidents, confirm team arrival/resolution, raise disputes, earn reward points |
| **Admin** | View all incidents, assign/auto-dispatch teams, manage disputes, block citizens |
| **Response Team** | View assigned incidents, mark arrival, mark resolution, raise team disputes |

---

## Design Patterns Used

- **Singleton** — `DBHandler` and `SystemFacade` ensure one shared instance across the entire app
- **Observer** — `SystemObserver` / `ObservableSystem` notify all active UI panels when incidents or map points change
- **Facade** — `SystemFacade` provides a single clean entry point to all business logic
- **Repository** — Separate repository class per entity (`IncidentRepository`, `TeamRepository`, `CitizenRepository`, etc.)
- **Inheritance & Abstraction** — `ResponseTeam` is abstract; `FireBrigadeTeam`, `PoliceTeam`, `RescueTeam` extend it

---

## Incident Lifecycle

```
Reported → Pending → Team Assigned → In Progress → [Under Review] → Resolved
```

- Disputes can be raised by **Citizens** or **Teams** at key steps, moving the incident to `UNDER_REVIEW`
- Admin resolves or invalidates disputes; invalid disputes can result in a citizen being **blocked**
- Citizens earn **reward points** upon confirming successful resolution

---

##  Locations

Four city zones are tracked on a live map:
- City Center
- Green Valley
- Western Bridge
- Seon's Alley

Each location's map status auto-updates based on the worst active incident at that location.

---

##  Tech Stack

- **Java** — core language
- **JavaFX** — UI (no FXML; fully code-based)
- **Microsoft SQL Server** — shared relational database (JDBC via `mssql-jdbc`)
- **SQL Server Express** — instance name `SQLEXPRESS`

---

## How to Run

### Prerequisites
- JDK 11 or above
- JavaFX SDK
- Microsoft SQL Server (Express or full)
- [`mssql-jdbc`](https://learn.microsoft.com/en-us/sql/connect/jdbc/download-microsoft-jdbc-driver-for-sql-server) driver JAR

### Steps

1. Set up SQL Server and note its IP address
2. In `DataLayer.java`, update the connection string if needed:
   ```java
   "jdbc:sqlserver://<YOUR_IP>:1433;instanceName=SQLEXPRESS;" + ...
   ```
3. Compile all three files together:
   ```bash
   javac --module-path /path/to/javafx/lib --add-modules javafx.controls \
         -cp mssql-jdbc.jar DataLayer.java BusinessLayer.java UILayer.java
   ```
4. Run:
   ```bash
   java --module-path /path/to/javafx/lib --add-modules javafx.controls \
        -cp .:mssql-jdbc.jar UILayer
   ```

> **Note:** The DB auto-creates all tables and seeds initial team data on first run via `initSchema()` and `seedData()` in `DBHandler`.

---

## UI Features

- Dark / Light mode toggle (defaults to dark)
- Real-time incident and map updates via Observer pattern
- Role-specific dashboards for Citizen, Admin, and Team
- Input validation with live feedback
- Reward points tracker for citizens

---

> **Course:** Software Development and Architecture
