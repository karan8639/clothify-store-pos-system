@echo off
set "JAVA_EXE=java"
set "JAR_FILE=target/clothify_pos_system-1.0-SNAPSHOT.jar"

echo Starting SoviaAtelier Clothify POS System...
echo ------------------------------------------

"%JAVA_EXE%" -jar "%JAR_FILE%"

if %ERRORLEVEL% neq 0 (
    echo.
    echo Application failed to start.
    echo Please ensure Java 21+ is installed and check your MySQL connection.
    pause
)
