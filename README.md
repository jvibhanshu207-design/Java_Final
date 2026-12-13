# Smart Library Management System

> Advanced Java Console Application | 3rd Semester CSE Project

---

## Prerequisites

| Requirement | Version |
|---|---|
| Java JDK | 8 or above |
| MySQL Server | 8.0 or above |
| MySQL Connector/J | 8.x (download below) |

---

## Setup Instructions (Step by Step)

### Step 1 — Start MySQL Server
Make sure MySQL is running on your machine (port 3306).

### Step 2 — Create the Database
Open a terminal and run:
```
mysql -u root -p < database/schema.sql
```
Or open MySQL Workbench, open `database/schema.sql`, and execute it.

This will:
- Create the `smart_library` database
- Create all 7 tables
- Insert default admin, librarian, and 5 sample books

### Step 3 — Configure Database Password
Open `src/database/DatabaseConnection.java` and change line:
```java
private static final String DB_PASSWORD = "root";  // <-- change this
```
to match your MySQL root password.

### Step 4 — Download MySQL Connector JAR
1. Go to: https://dev.mysql.com/downloads/connector/j/
2. Select Platform: **Platform Independent**
3. Download the ZIP file
4. Extract it
5. Copy the `.jar` file (e.g. `mysql-connector-j-8.x.x.jar`) into the **`lib/`** folder of this project

Create the `lib/` folder if it doesn't exist.

### Step 5 — Compile & Run

#### On Windows:
```
compile_run.bat
```
Or manually:
```
mkdir out
javac -cp "lib\*" -d out src\database\DatabaseConnection.java src\model\*.java src\util\*.java src\service\*.java src\Main.java
java -cp "out;lib\*" Main
```

#### On Linux / Mac:
```
chmod +x compile_run.sh
./compile_run.sh
```
Or manually:
```
mkdir -p out
javac -cp "lib/*" -d out src/database/DatabaseConnection.java src/model/*.java src/util/*.java src/service/*.java src/Main.java
java -cp "out:lib/*" Main
```

---

## Default Login Credentials

| Role | Username / ID | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Librarian | `librarian` | `lib123` |
| Student | Register first → then use Student ID | (set during registration) |

---

## Project Folder Structure

```
javaProject/
├── src/
│   ├── Main.java                   ← Entry point + all dashboards
│   ├── database/
│   │   └── DatabaseConnection.java ← Singleton JDBC connection
│   ├── model/
│   │   ├── User.java               ← Abstract user base class
│   │   ├── Admin.java
│   │   ├── Librarian.java
│   │   ├── Student.java
│   │   ├── Book.java
│   │   ├── IssueRecord.java
│   │   ├── Reservation.java
│   │   └── FineRecord.java
│   ├── service/
│   │   ├── Searchable.java         ← Interface for book search
│   │   ├── AuthService.java
│   │   ├── UserService.java
│   │   ├── BookService.java
│   │   ├── IssueService.java
│   │   ├── FineService.java
│   │   ├── ReservationService.java
│   │   ├── RecommendationService.java
│   │   ├── AnalyticsService.java
│   │   └── AuditService.java
│   └── util/
│       ├── ConsoleUI.java
│       ├── InputValidator.java
│       └── OverdueChecker.java
├── database/
│   └── schema.sql                  ← Run this first in MySQL
├── lib/
│   └── mysql-connector-j-*.jar     ← Place JAR here
├── out/                            ← Compiled .class files (auto-created)
├── TEAM_CONTRIBUTIONS.md
├── README.md
├── compile_run.bat                 ← Windows build script
└── compile_run.sh                  ← Linux/Mac build script
```

---

## Features

- **3 Role Dashboards:** Admin, Librarian, Student
- **Book Management:** Add, remove, update, search (by title/author/ISBN/category)
- **Student Management:** Register, update, search, remove students
- **Issue & Return:** With borrowing limit (3 books), 14-day due period
- **Automatic Fines:** Rs. 5/day, auto-calculated on overdue
- **Reservation Queue:** FIFO waiting list; auto-fulfilled on return
- **Recommendations:** Category-based, based on borrowing history
- **Analytics Dashboard:** 8 live statistics
- **Audit Logs:** All actions logged; exportable to `audit_log.txt`
- **Background Thread:** Auto-marks overdue books every 60 seconds
- **Professional UI:** ANSI colors, tables, banners, styled menus

---

## Sample Test Cases

| Test | Steps | Expected Result |
|---|---|---|
| Admin Login | Username: admin, Password: admin123 | Admin dashboard opens |
| Wrong Password | Enter wrong password 3 times | "Too many failed attempts" message |
| Add Book | Admin → Manage Books → Add Book | Book saved to DB |
| Duplicate ISBN | Try adding book with existing ISBN | Error: ISBN already exists |
| Issue Book | Librarian → Issue Book (STU001, BK001) | Record IR001 created |
| Borrow Limit | Student issues 3 books, tries 4th | "Borrow limit reached" error |
| Return Overdue | Return a book after due date | Fine created: days × Rs.5 |
| Reserve Book | Student reserves unavailable book | Added to FIFO queue |
| Auto-Fulfill | First reservation fulfilled on book return | Console notification shown |
| Analytics | Admin → Analytics Dashboard | Live stats shown as cards |

---

## Troubleshooting

| Problem | Solution |
|---|---|
| `SQLException: Access denied` | Check DB password in `DatabaseConnection.java` |
| `ClassNotFoundException: Driver` | Put MySQL Connector JAR in `lib/` folder |
| `Table doesn't exist` | Run `database/schema.sql` in MySQL first |
| Garbled text (no colors) | Use Windows Terminal or IntelliJ terminal instead of plain CMD |
| `javac not found` | Install JDK and add `JAVA_HOME/bin` to your PATH |
