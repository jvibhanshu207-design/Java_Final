# Team Contributions — Smart Library Management System

## Project Overview

**Project Name:** Smart Library Management System  
**Technology:** Core Java, OOP, Collections, JDBC, MySQL  
**Type:** Console-Based Application  
**Semester:** 3rd Semester CSE  

---

## Team Members and Modules

### Member 1 — [Student Name] — Authentication & User Management

**Assigned Classes:**
| File | Description |
|---|---|
| `model/User.java` | Abstract base class for all system users |
| `model/Admin.java` | Admin model extending User |
| `model/Librarian.java` | Librarian model extending User |
| `model/Student.java` | Student entity (separate login table) |
| `service/AuthService.java` | Login verification for Admin, Librarian, Student |
| `service/UserService.java` | Full CRUD for librarians and student registration |
| `util/InputValidator.java` | Input validation helpers used across all menus |

**Key Responsibilities:**
- Implemented role-based login with 3-attempt limit
- Designed the User → Admin / Librarian inheritance hierarchy
- Student registration with duplicate email and ID checks
- Safe student removal (blocked if books are still issued)
- Input validation for emails, phone numbers, and required fields

**Java Concepts Demonstrated:**
- Abstract class (`User`)
- Inheritance (`Admin`, `Librarian` extend `User`)
- Encapsulation (private fields with getters/setters)
- Exception Handling (SQLException caught in all service methods)

---

### Member 2 — [Student Name] — Book Management

**Assigned Classes:**
| File | Description |
|---|---|
| `model/Book.java` | Book entity with all fields |
| `service/Searchable.java` | Interface defining search operations |
| `service/BookService.java` | Book CRUD, search, availability check |
| `util/ConsoleUI.java` | All console formatting, colors, tables, banners |

**Key Responsibilities:**
- Book add/update/remove with duplicate ISBN prevention
- Search by title, author, ISBN, category (all case-insensitive)
- Book availability check
- Designed the entire console UI: ANSI color scheme, table formatter, dashboard cards, menus
- ANSI color fallback detection for Windows terminals

**Java Concepts Demonstrated:**
- Interface (`Searchable` implemented by `BookService`)
- Polymorphism (search methods behave differently per search type)
- ArrayList (search results returned as List\<Book\>)
- HashSet concept (ISBN duplicate prevention via DB query)
- Java Streams (can be discussed for filtering/sorting book lists)

---

### Member 3 — [Student Name] — Issue, Return, Fine & Reservation

**Assigned Classes:**
| File | Description |
|---|---|
| `model/IssueRecord.java` | Issue/return transaction record |
| `model/Reservation.java` | Reservation entity with FIFO queue |
| `model/FineRecord.java` | Fine record for overdue books |
| `service/IssueService.java` | Issue and return with transactions |
| `service/FineService.java` | Fine calculation and payment |
| `service/ReservationService.java` | FIFO reservation queue management |
| `util/OverdueChecker.java` | Background thread for automatic overdue marking |

**Key Responsibilities:**
- Issue book with borrowing limit (3 books max) enforcement
- Return book with automatic fine creation if overdue
- Fine calculation: Rs. 5 × days overdue
- FIFO reservation queue: when a book is returned, the first waiting reservation is fulfilled
- Background thread runs every 60 seconds to auto-mark overdue books
- Database transactions (setAutoCommit/commit/rollback) for data safety

**Java Concepts Demonstrated:**
- Queue (FIFO reservation using LinkedList concept via `reserved_at` ordering in DB)
- HashMap (category-wise grouping for recommendations)
- Java Date-Time API (`LocalDate`, `ChronoUnit.DAYS.between`)
- Multithreading (`OverdueChecker implements Runnable`, daemon thread)
- Exception Handling (transaction rollback on failure)
- Database Transactions (ACID properties demonstrated)

---

### Member 4 — [Student Name] — Analytics, Audit Logs & Integration

**Assigned Classes:**
| File | Description |
|---|---|
| `service/RecommendationService.java` | Category-based book recommendations |
| `service/AnalyticsService.java` | Library-wide statistics dashboard |
| `service/AuditService.java` | Action logging and file export |
| `database/DatabaseConnection.java` | Singleton JDBC connection manager |
| `Main.java` | Entry point, all dashboards and menu coordination |

**Key Responsibilities:**
- Singleton pattern for database connection (`DatabaseConnection`)
- Analytics dashboard: 8 real-time statistics from the DB
- Recommendation engine: finds student's favorite category and suggests unread books
- Audit log: records every important action to `audit_logs` table
- Audit log export to `audit_log.txt` file (File Handling)
- Designed and implemented all three dashboards (Admin, Librarian, Student) in Main.java
- Integrated all 4 modules into a single working application

**Java Concepts Demonstrated:**
- Singleton Pattern (`DatabaseConnection`)
- HashMap / LinkedHashMap (`getStats()` returns `Map<String, Object>`)
- File Handling (`FileWriter`, `PrintWriter` in `AuditService.exportLogsToFile()`)
- JDBC (`PreparedStatement`, `ResultSet`, `Connection`)
- Java Streams (sorting, filtering in recommendation logic)

---

## Java Concept → Location Mapping

| Java Concept | Where Used |
|---|---|
| Abstract Class | `model/User.java` |
| Inheritance | `Admin`, `Librarian` extend `User` |
| Polymorphism | `AuthService` returns `User` subtypes; `searchByTitle` / `searchByAuthor` behave differently |
| Interface | `Searchable` implemented by `BookService` |
| Encapsulation | All model classes (private fields, public getters/setters) |
| ArrayList | All service methods return `List<Book>`, `List<Student>`, etc. |
| HashMap / LinkedHashMap | `AnalyticsService.getStats()` |
| Queue (FIFO) | `ReservationService` - `reserved_at` ordered reservations |
| Exception Handling | Every service method catches `SQLException` |
| File Handling | `AuditService.exportLogsToFile()` writes to `audit_log.txt` |
| Java Date-Time API | `LocalDate`, `LocalDateTime`, `ChronoUnit` in IssueService and FineService |
| Multithreading | `OverdueChecker implements Runnable`, started as daemon thread in `Main` |
| JDBC | `DatabaseConnection`, all service classes use `PreparedStatement` |
| MySQL | All 7 tables, `schema.sql` |
| Singleton Pattern | `DatabaseConnection` |

---

## Database Tables Owned by Each Member

| Member | Tables Primarily Used |
|---|---|
| Member 1 | `users`, `students` |
| Member 2 | `books` |
| Member 3 | `issue_records`, `reservations`, `fine_payments` |
| Member 4 | `audit_logs` (all tables for read in analytics/recommendations) |

---

## Individual Responsibilities Summary

| Responsibility | Member |
|---|---|
| Abstract User hierarchy design | Member 1 |
| Login system (all 3 roles) | Member 1 |
| Student registration & management | Member 1 |
| Input validation utilities | Member 1 |
| Book entity and CRUD | Member 2 |
| Search system (Searchable interface) | Member 2 |
| ISBN duplicate prevention | Member 2 |
| Console UI design (all formatting) | Member 2 |
| Book issue system with transaction | Member 3 |
| Book return system | Member 3 |
| Automatic fine calculation | Member 3 |
| FIFO reservation queue | Member 3 |
| Background overdue checker | Member 3 |
| DB connection singleton | Member 4 |
| Analytics dashboard | Member 4 |
| Book recommendation engine | Member 4 |
| Audit log system | Member 4 |
| Main.java (all 3 dashboards) | Member 4 |
| Project integration & coordination | Member 4 |
