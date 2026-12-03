# Event Management System

A role-based event management application built in Java. Users can create and manage events, invite participants (individuals or organizations), and track invitation status — all through a console interface backed by MySQL.

## Features

- **Role-based access control** — three roles with distinct permissions:
  - **Super Admin** — full system access, can manage admins
  - **Admin** — create/edit events, manage invitations
  - **Participant** — view events, respond to invitations
- **Event management** — create, update, cancel, and complete events with title, description, location, time range, and capacity
- **Participant management** — register individuals or organizations as participants
- **Invitations** — invite participants to events, with capacity enforcement, duplicate detection, and accept/decline workflow
- **BCrypt password hashing** — passwords are never stored in plain text
- **Automatic database initialization** — the schema is applied and a default super-admin account is created on first run

## Tech Stack

| Component | Technology |
|---|---|
| Language | Java 27 |
| Build tool | Maven |
| Database | MySQL 8+ |
| JDBC driver | `mysql-connector-j` 9.5.0 |
| Password hashing | BCrypt (`jbcrypt` 0.4) |
| UI | Console (terminal) |

No web framework or Dependency Injection Container is used — dependencies are hand-wired in `Main`.

## Project Structure

```
app.management.event
├── Main.java                 Entry point — wires all components and starts the console loop
├── model/                    Domain entities and enums
│   ├── User, UserRole
│   ├── Participant, Individual, Organization
│   ├── Event, EventStatus
│   └── Invitation, InvitationStatus
├── repository/               Persistence layer (interface + implementation per entity)
├── service/                  Business logic (interface + implementation)
├── ui/                       Console menus per role
│   ├── ConsoleMenu           Main menu / login
│   ├── ApplicationController  Shared controller
│   ├── AdminMenu
│   ├── SuperAdminMenu
│   ├── EventMenu
│   ├── InvitationMenu
│   └── ParticipantMenu
├── database/                 Database connection and initialization
│   ├── DatabaseConnection
│   └── DatabaseInitializer   Runs schema.sql, seeds default admin
├── exception/                Domain-specific exceptions and a central handler
└── util/                     Helpers (DateTimeUtil, InputValidator, PasswordUtil)
```

## Prerequisites

- **Java 27** (JDK)
- **Maven**
- **MySQL 8+** running on `localhost:3306` (or configurable via environment variables)

## Configuration

Database credentials are read from environment variables with sensible defaults:

| Variable | Default | Description |
|---|---|---|
| `DB_USER` | `root` | MySQL username |
| `DB_PASSWORD` | `1234` | MySQL password |

To override, set the environment variables before running:

```bash
# Linux / macOS
export DB_USER=myuser
export DB_PASSWORD=mypassword

# Windows (PowerShell)
$env:DB_USER = "myuser"
$env:DB_PASSWORD = "mypassword"
```

## Getting Started

### 1. Build

```bash
mvn compile
```

### 2. Run

```bash
mvn exec:java
```

On first launch the application will:
1. Connect to the MySQL server.
2. Create the `event_management` database and all tables (if they don't exist).
3. Seed a default **Super Admin** account.

### 3. Log in

Default super-admin credentials (created on first run):

| Username | Password |
|---|---|
| `admin` | `1234` |

> **Note:** These are placeholder credentials for development. Change them before any real use.

## Database Schema

The schema is defined in [`src/main/resources/schema.sql`](src/main/resources/schema.sql) and is applied automatically at startup. It creates four tables:

| Table | Purpose |
|---|---|
| `participants` | Individuals and organizations that can be invited to events |
| `users` | Login accounts, linked to an optional participant record |
| `events` | Events with title, time range, location, capacity, and status |
| `invitations` | Join table linking events to participants with an acceptance status |

Key constraints:
- Each participant has a **unique email**.
- Each user can be linked to **at most one participant** (`participant_id` is unique).
- Events enforce `capacity > 0` and `end_time > start_time`.
- Only **one invitation** per (event, participant) pair (`UNIQUE` constraint).
- Event deletion is **restricted** if invitations exist; invitation rows cascade-delete with their event.

## Domain Model

```
User 1 ─── 0..* Event
User 0..1 ─── 0..1 Participant

Event 1 ─── 0..* Invitation
Participant 1 ─── 0..* Invitation

Participant <── Individual
Participant <── Organization
```

| Enum | Values |
|---|---|
| `UserRole` | `SUPER_ADMIN`, `ADMIN`, `PARTICIPANT` |
| `EventStatus` | `UPCOMING`, `CANCELLED`, `COMPLETED` |
| `InvitationStatus` | `PENDING`, `ACCEPTED`, `DECLINED` |

## Exception Handling

The application defines its own exception hierarchy for domain errors:

| Exception | Thrown when… |
|---|---|
| `AuthenticationException` | Login fails or the user is not found |
| `CapacityExceededException` | An event's capacity would be exceeded |
| `DuplicateInvitationException` | A participant is invited to the same event twice |
| `EventValidationException` | Event data fails validation (time range, capacity, etc.) |
| `DatabaseException` | A database connection or initialization problem |

A central [`ExceptionHandler`](src/main/java/app/management/event/exception/ExceptionHandler.java) maps each exception to a user-friendly console message.
