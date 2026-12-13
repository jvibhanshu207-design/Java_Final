#!/bin/bash
# Smart Library Management System - Linux/Mac Build Script

echo ""
echo "============================================================"
echo "  SMART LIBRARY MANAGEMENT SYSTEM - Compile & Run Script   "
echo "============================================================"
echo ""

# Create output directory
mkdir -p out
echo "[OK] Output directory ready."

# Compile
echo "Compiling..."
javac -cp "lib/*" -d out -sourcepath src \
  src/database/DatabaseConnection.java \
  src/model/User.java \
  src/model/Admin.java \
  src/model/Librarian.java \
  src/model/Student.java \
  src/model/Book.java \
  src/model/IssueRecord.java \
  src/model/Reservation.java \
  src/model/FineRecord.java \
  src/util/ConsoleUI.java \
  src/util/InputValidator.java \
  src/util/OverdueChecker.java \
  src/service/Searchable.java \
  src/service/AuthService.java \
  src/service/UserService.java \
  src/service/BookService.java \
  src/service/IssueService.java \
  src/service/FineService.java \
  src/service/ReservationService.java \
  src/service/RecommendationService.java \
  src/service/AnalyticsService.java \
  src/service/AuditService.java \
  src/Main.java

if [ $? -ne 0 ]; then
    echo "[ERROR] Compilation failed. Fix the errors above."
    exit 1
fi

echo "[SUCCESS] Compilation successful!"
echo ""
echo "Starting Smart Library Management System..."
echo ""
java -cp "out:lib/*" Main
