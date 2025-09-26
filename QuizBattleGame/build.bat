@echo off
REM Quiz Battle Game Build Script for Windows
REM This script compiles and runs the Quiz Battle Game

echo Quiz Battle Game Build Script
echo =============================

REM Check if Java is installed
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo Error: Java not found. Please install Java 8 or higher.
    pause
    exit /b 1
)

REM Check if MySQL connector JAR exists
if not exist "lib\mysql-connector-java-8.0.33.jar" (
    echo Error: MySQL Connector JAR not found at lib\mysql-connector-java-8.0.33.jar
    echo Please download MySQL Connector/J 8.0.33 and place it in the lib\ directory
    pause
    exit /b 1
)

REM Create bin directory if it doesn't exist
if not exist "bin" mkdir bin

echo Compiling Java source files...

REM Compile all Java files
javac -cp "lib\mysql-connector-java-8.0.33.jar" -d bin src\models\*.java src\database\*.java src\gui\*.java src\utils\*.java

if %errorlevel% equ 0 (
    echo Compilation successful!
    echo.
    echo Starting Quiz Battle Game...
    echo.
    
    REM Run the application
    java -cp "bin;lib\mysql-connector-java-8.0.33.jar" gui.MainGameGUI
) else (
    echo Compilation failed. Please check the error messages above.
    pause
    exit /b 1
)

pause
