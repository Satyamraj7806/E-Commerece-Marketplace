#!/bin/bash

# E-Commerce Marketplace - Build Script
# Compiles Java source files and prepares for deployment

echo "=========================================="
echo " E-Commerce Marketplace Build System"
echo "=========================================="
echo ""

# Check if Java is installed
if ! command -v javac &> /dev/null; then
    echo "ERROR: Java compiler (javac) not found!"
    echo "Please install Java JDK 11 or higher"
    exit 1
fi

echo "[1/4] Checking Java version..."
javac -version
echo ""

# Create bin directory
echo "[2/4] Creating build directory..."
mkdir -p bin
mkdir -p lib
echo "✓ Directory structure ready"
echo ""

# Check for required libraries
echo "[3/4] Checking dependencies..."
if [ ! -f "lib/mysql-connector-java-8.0.33.jar" ]; then
    echo "WARNING: MySQL JDBC driver not found"
    echo "Download from: https://dev.mysql.com/downloads/connector/j/"
    echo "Place in: lib/mysql-connector-java-8.0.33.jar"
fi

if [ ! -f "lib/json-20210307.jar" ]; then
    echo "WARNING: JSON library not found"
    echo "Download from: https://github.com/stleary/JSON-java"
    echo "Place in: lib/json-20210307.jar"
fi
echo ""

# Compile Java files
echo "[4/4] Compiling Java source code..."
echo "Source: src/"
echo "Output: bin/"
echo ""

javac -encoding UTF-8 -cp "lib/*:src/" -d bin/ src/*.java

if [ $? -eq 0 ]; then
    echo ""
    echo "=========================================="
    echo " ✓ BUILD SUCCESSFUL"
    echo "=========================================="
    echo ""
    echo "Next steps:"
    echo "1. Start MySQL: sudo service mysql start"
    echo "2. Load database: mysql -u root -p < database_schema.sql"
    echo "3. Run application: ./run.sh"
    echo ""
else
    echo ""
    echo "=========================================="
    echo " ✗ BUILD FAILED"
    echo "=========================================="
    exit 1
fi
