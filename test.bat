@echo off
title CampusConnect - Automated Test Suite
echo ===================================================
echo  Running CampusConnect Headless Verification Tests...
echo ===================================================

if not exist bin (
    echo 'bin' directory not found. Compiling first...
    call build.bat
)

java -cp "bin;lib/*;resources;." main.TestHarness
pause
