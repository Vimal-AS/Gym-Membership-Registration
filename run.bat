@echo off
title IronPulse Gym Management System
echo ========================================================
echo   Launching IronPulse Gym Management System (Java 21)
echo ========================================================

REM Look for Java 21
set JAVA_CMD=java
if exist "C:\Program Files\Java\jdk-21.0.12\bin\java.exe" (
    set JAVA_CMD="C:\Program Files\Java\jdk-21.0.12\bin\java.exe"
)

REM Build if bin directory does not exist
if not exist "bin\com\gym\Launcher.class" (
    echo Compiling sources first...
    call build.bat
)

REM Launch using module-path for JavaFX
%JAVA_CMD% --module-path "lib" --add-modules javafx.controls,javafx.fxml -cp "bin" com.gym.Launcher

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo Application exited with code %ERRORLEVEL%.
    pause
)
