# Train Reservation System (Java Swing + JDBC + SQLite)

A desktop GUI app for booking and cancelling train tickets. Uses SQLite,
so there's no separate database server to install — the whole database
lives in one file (`reservation.db`) that's created automatically the
first time you run the app.

## Requirements

- JDK 11 or newer (tested with JDK 21)
- The two jars already included in `lib/`:
  - `sqlite-jdbc.jar` — the JDBC driver
  - `slf4j-api.jar` — a logging dependency the driver needs on the classpath
    (you'll get a `NoClassDefFoundError` without it; a harmless "no-op
    logger" warning at startup is normal)

No Maven/Gradle needed — everything compiles with plain `javac`.

## How to run

```bash
./build.sh   # compiles src/ into out/
./run.sh     # launches the app
```

Or manually:

```bash
mkdir -p out
javac -cp "lib/sqlite-jdbc.jar:lib/slf4j-api.jar" -d out $(find src -name "*.java")
java  -cp "out:lib/sqlite-jdbc.jar:lib/slf4j-api.jar" com.reservation.Main
```

**Note:** this is a GUI app (Swing), so it needs a display. On a headless
server/container it won't show a window — run it on your local machine.

## Default login

| Username | Password  |
|----------|-----------|
| admin    | admin123  |

Seeded automatically on first run, along with 5 sample trains. Add more
users/trains by inserting rows into the `users` / `trains` tables, or by
extending `DBHelper.seedDefaultUser` / `seedTrains`.

## Project layout

```
reservation-system/
├── build.sh, run.sh
├── schema.sql                     # documentation of the DB schema
├── lib/                           # sqlite-jdbc.jar, slf4j-api.jar
└── src/com/reservation/
    ├── Main.java                  # entry point, DB init
    ├── DBHelper.java              # all JDBC access (PreparedStatement only)
    ├── Reservation.java           # plain data holder
    ├── LoginForm.java             # username/password screen
    ├── MainMenuForm.java          # post-login menu
    ├── ReservationForm.java       # booking screen
    └── CancellationForm.java      # PNR lookup + cancel screen
```

## Feature checklist → where it's implemented

- **Login form, access denied on bad credentials** — `LoginForm.java`,
  checked against the `users` table with a `PreparedStatement`.
- **Reservation form** (passenger name, train number, train name
  auto-populated, class, date, source, destination) — `ReservationForm.java`.
  Train number is a dropdown of known trains; picking one immediately
  looks up and fills in the train name (read-only field) via
  `DBHelper.getTrainName`.
- **Book button, saves to DB, generates PNR** —
  `DBHelper.insertReservation` generates a unique 10-digit PNR
  (`generateUniquePNR`, re-rolls on collision) and inserts the row.
- **Confirmation dialog** — shown right after a successful booking with
  all the details, via `JOptionPane`.
- **Cancellation form, fetch by PNR** — `CancellationForm.java`, the
  Fetch button loads the full row and displays it in a text area.
- **Confirm cancellation dialog, removes from DB** — a Yes/No
  `JOptionPane` guards the delete; `DBHelper.deleteReservation` removes
  the row only after confirmation.
- **Input validation** — required fields can't be blank, train number
  must be numeric, source ≠ destination, and the journey date comes from
  a `JSpinner` date picker so it's always a valid date (no manual date
  parsing/format errors possible).
- **SQL injection prevention** — every single query in `DBHelper.java`
  uses `PreparedStatement` with bound parameters; no string
  concatenation into SQL anywhere.

## Extending to MySQL

Everything goes through `DBHelper.getConnection()`, so switching
databases is a one-line change plus a driver swap:

```java
private static final String DB_URL =
    "jdbc:mysql://localhost:3306/reservation_db?user=root&password=yourpass";
```

Swap `lib/sqlite-jdbc.jar` for a MySQL Connector/J jar, and adjust the
`CREATE TABLE` statements in `DBHelper.initializeDatabase()` if you want
MySQL-specific types (e.g. `AUTO_INCREMENT`, `VARCHAR` lengths) — the
SQL used here is plain ANSI SQL and works on both engines as-is.

