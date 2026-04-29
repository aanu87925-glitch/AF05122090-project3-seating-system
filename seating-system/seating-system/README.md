# Exam Hall Seating Arrangement System (Java + JDBC + MySQL)

A console-based Java application that automatically assigns exam seats to students, supports department-wise allocation, prevents conflicts (one seat per student per date, unique seat per hall per date), and produces seating charts.

## Features (12 operations)

1. Add Student
2. Add Exam Hall
3. Assign Seat (Automatic, picks the next free seat in the chosen hall)
4. View Seating Arrangement (per hall + date)
5. Search Student Seat (by roll no + exam date)
6. Swap Seats (atomic transaction, never violates uniqueness)
7. Department-wise Allocation (fills halls sequentially)
8. Check Hall Capacity (used / free per hall, per date)
9. Generate Full Seating Report (every hall, every seat for a date)
10. Delete / Update Allocation
11. List All Students
12. List All Halls

## Project Layout

```
seating-system/
├── README.md
├── database/
│   └── schema.sql                   # MySQL DDL + sample data
├── lib/                             # Drop mysql-connector-j-8.x.x.jar here
└── src/
    └── com/seating/
        ├── Main.java                # Console menu / entry point
        ├── db/DBConnection.java
        ├── model/   (Student, ExamHall, SeatingAllocation)
        ├── dao/     (StudentDAO, ExamHallDAO, SeatingDAO)
        ├── service/ (SeatingService, ReportService)
        └── util/InputUtil.java
```

## Database Setup

1. Install MySQL and start the server.
2. Run the schema:
   ```bash
   mysql -u root -p < database/schema.sql
   ```
   This creates the `seating_db` database with sample halls and 10 sample students across CSE / ECE / MECH / CIVIL.
3. Edit `src/com/seating/db/DBConnection.java` and update `URL`, `USER`, `PASSWORD` to match your MySQL credentials.

## Required JAR

Download the MySQL JDBC driver and place it in `lib/`:

- `mysql-connector-j-8.x.x.jar` — https://dev.mysql.com/downloads/connector/j/

## Compile & Run

### Linux / macOS
```bash
cd seating-system
javac -cp "lib/*" -d out $(find src -name "*.java")
java  -cp "out:lib/*" com.seating.Main
```

### Windows (cmd)
```bat
cd seating-system
dir /s /b src\*.java > sources.txt
javac -cp "lib/*" -d out @sources.txt
java -cp "out;lib/*" com.seating.Main
```

### Eclipse
1. File → New → Java Project, uncheck "Use default location", point at `seating-system/`.
2. Mark `src` as the source folder.
3. Right-click project → Build Path → Add External JARs → select the MySQL connector JAR from `lib/`.
4. Run `com.seating.Main`.

## Sample Workflow

```
1. Run the application.
2. Choose 12 to view halls (Hall A/B/C) and 11 to view sample students.
3. Choose 7 (Department-wise Allocation), enter "CSE", date e.g. 2026-05-10.
4. Choose 7 again, enter "ECE", same date.
5. Choose 9 (Generate Full Seating Report) for that date.
6. Choose 5 (Search Student Seat), enter roll "CSE001" and the date.
7. Choose 6 (Swap Seats) with two seat IDs from the report.
8. Choose 8 (Check Hall Capacity) to see used vs free.
```

## Database Constraints That Enforce Correctness

- `UNIQUE (hall_id, seat_number, exam_date)` — no two students on the same seat.
- `UNIQUE (student_id, exam_date)` — a student can only sit in one place per exam day.
- `ON DELETE CASCADE` on student / hall removal cleans up allocations.

## Notes

- All DAO methods use `PreparedStatement` to prevent SQL injection.
- `swapSeats()` uses a JDBC transaction with a temporary seat number to avoid violating the unique key during the swap.
- `nextAvailableSeat()` returns the lowest free seat number, so seating is contiguous.
