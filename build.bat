@echo off
title Build IronPulse Gym Management System
echo ========================================================
echo   Compiling IronPulse Gym Management System (Java 21)
echo ========================================================

set JAVAC_CMD=javac
if exist "C:\Program Files\Java\jdk-21.0.12\bin\javac.exe" (
    set JAVAC_CMD="C:\Program Files\Java\jdk-21.0.12\bin\javac.exe"
)

if not exist "bin" mkdir "bin"

echo Compiling Java source files...
dir /s /b src\*.java > sources.txt
%JAVAC_CMD% -encoding UTF-8 -d bin --module-path "lib" --add-modules javafx.controls,javafx.fxml @sources.txt
del sources.txt

if not exist "bin\resources" mkdir "bin\resources"
copy /Y "src\resources\styles.css" "bin\resources\styles.css" >nul

echo Build complete. Classes are in bin\
pause
