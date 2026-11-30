@echo off
title CampusConnect - Smart Lost and Found System
echo ===================================================
echo  Starting CampusConnect GUI Desktop Application...
echo ===================================================

if not exist bin (
    echo 'bin' directory not found. Compiling first...
    call build.bat
)

java -cp "bin;lib/*;resources;." main.Main
