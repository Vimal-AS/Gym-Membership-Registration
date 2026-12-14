@echo off
title Run Test Suite
echo ========================================================
echo   Running IronPulse Automated Verification Suite
echo ========================================================

set JAVA_CMD=java
if exist "C:\Program Files\Java\jdk-21.0.12\bin\java.exe" (
    set JAVA_CMD="C:\Program Files\Java\jdk-21.0.12\bin\java.exe"
)

%JAVA_CMD% --module-path "lib" --add-modules javafx.controls,javafx.fxml -cp "bin" com.gym.test.GymSystemTest
pause
