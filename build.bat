@echo off
title CampusConnect - Build Script
echo ===================================================
echo  Compiling CampusConnect Java Application...
echo ===================================================

if not exist bin mkdir bin

javac -encoding UTF-8 -cp "lib/*;." -d bin src/connection/*.java src/model/*.java src/dao/*.java src/view/*.java src/main/*.java

if %ERRORLEVEL% EQU 0 (
    echo [SUCCESS] Compilation finished with 0 errors!
    echo Classes generated inside 'bin/' directory.
) else (
    echo [ERROR] Compilation failed. Please check the error messages above.
)

pause
