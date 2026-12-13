@echo off
title Smart Library Management System - Build Script
color 0A

echo.
echo  ============================================================
echo    SMART LIBRARY MANAGEMENT SYSTEM - Compile ^& Run Script
echo  ============================================================
echo.

REM ── Step 1: Create output directory for compiled .class files ──
if not exist out (
    mkdir out
    echo  [OK] Created output directory: out/
)

REM ── Step 2: Check if lib folder and MySQL JAR exist ───────────
if not exist lib (
    echo  [ERROR] The 'lib' folder is missing.
    echo  Please create a 'lib' folder and place mysql-connector-j-*.jar inside it.
    echo  Download from: https://dev.mysql.com/downloads/connector/j/
    pause
    exit /b 1
)

REM ── Step 3: Compile all Java source files ─────────────────────
echo  Compiling Java files...
echo.

javac -cp "lib\*" -d out -sourcepath src ^
  src\database\DatabaseConnection.java ^
  src\model\User.java ^
  src\model\Admin.java ^
  src\model\Librarian.java ^
  src\model\Student.java ^
  src\model\Book.java ^
  src\model\IssueRecord.java ^
  src\model\Reservation.java ^
  src\model\FineRecord.java ^
  src\util\ConsoleUI.java ^
  src\util\InputValidator.java ^
  src\util\OverdueChecker.java ^
  src\service\Searchable.java ^
  src\service\AuthService.java ^
  src\service\UserService.java ^
  src\service\BookService.java ^
  src\service\IssueService.java ^
  src\service\FineService.java ^
  src\service\ReservationService.java ^
  src\service\RecommendationService.java ^
  src\service\AnalyticsService.java ^
  src\service\AuditService.java ^
  src\Main.java

REM ── Step 4: Check compilation result ─────────────────────────
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo  [ERROR] Compilation FAILED. Please fix the errors above.
    echo.
    echo  Common issues:
    echo    1. MySQL Connector JAR not placed in lib/ folder
    echo    2. Java JDK not installed or not in PATH (run: java -version)
    echo    3. Make sure you configured the DB password in:
    echo       src\database\DatabaseConnection.java
    pause
    exit /b 1
)

echo.
echo  [SUCCESS] Compilation successful!
echo.
echo  ============================================================
echo    Starting Smart Library Management System...
echo  ============================================================
echo.

REM ── Step 5: Run the application ───────────────────────────────
java -cp "out;lib\*" Main

echo.
echo  Application closed.
pause
