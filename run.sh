#!/bin/bash

# E-Commerce Application Build and Run Script

SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
LIB_DIR="$SCRIPT_DIR/lib"
SRC_DIR="$SCRIPT_DIR/src"

echo "🔧 E-Commerce Application Setup"
echo "=================================="
echo ""

# Check if lib directory exists
if [ ! -d "$LIB_DIR" ]; then
    echo " Error: lib directory not found at $LIB_DIR"
    exit 1
fi

# Find MySQL connector JAR
MYSQL_JAR=$(find "$LIB_DIR" -name "mysql-connector-j*.jar" | head -1)

if [ -z "$MYSQL_JAR" ]; then
    echo " Error: MySQL connector JAR not found in $LIB_DIR"
    echo "Please download mysql-connector-j from https://dev.mysql.com/downloads/connector/j/"
    exit 1
fi

echo "Found MySQL Driver: $(basename $MYSQL_JAR)"
echo ""

# Compile
echo "📝 Compiling Java files..."
cd "$SRC_DIR"
javac -cp "$MYSQL_JAR" *.java

if [ $? -eq 0 ]; then
    echo "Compilation successful"
    echo ""
    echo " Starting application..."
    echo "=================================="
    echo ""
    java -cp ".:$MYSQL_JAR" Main
else
    echo " Compilation failed"
    exit 1
fi
