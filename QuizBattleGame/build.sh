#!/bin/bash

# Quiz Battle Game Build Script
# This script compiles and runs the Quiz Battle Game

echo "Quiz Battle Game Build Script"
echo "============================="

# Check if Java is installed
if ! command -v javac &> /dev/null; then
    echo "Error: Java compiler (javac) not found. Please install Java 8 or higher."
    exit 1
fi

# Check if MySQL connector JAR exists
MYSQL_JAR="lib/mysql-connector-java-8.0.33.jar"
if [ ! -f "$MYSQL_JAR" ]; then
    echo "Error: MySQL Connector JAR not found at $MYSQL_JAR"
    echo "Please download MySQL Connector/J 8.0.33 and place it in the lib/ directory"
    exit 1
fi

# Create bin directory if it doesn't exist
mkdir -p bin

echo "Compiling Java source files..."

# Compile all Java files
javac -cp "$MYSQL_JAR" -d bin \
    src/models/*.java \
    src/database/*.java \
    src/gui/*.java \
    src/utils/*.java

if [ $? -eq 0 ]; then
    echo "Compilation successful!"
    echo ""
    echo "Starting Quiz Battle Game..."
    echo ""
    
    # Run the application
    java -cp "bin:$MYSQL_JAR" gui.MainGameGUI
else
    echo "Compilation failed. Please check the error messages above."
    exit 1
fi
