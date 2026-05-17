@echo off
chcp 65001 >nul
title LPG System

if not exist bin mkdir bin

echo Compiling...

javac -encoding UTF-8 -cp "lib/*" -d bin src\*.java

if %errorlevel% neq 0 (
    echo.
    echo Compilation Failed.
    pause
    exit /b
)

echo.
echo Running System...

java -cp "bin;lib/*" LoginFrame

pause