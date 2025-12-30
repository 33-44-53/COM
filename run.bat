@echo off
echo ========================================
echo NFA to DFA Converter
echo ========================================

echo Compiling Java files...
javac -d bin -sourcepath src\main\java src\main\java\automata\*.java

if %errorlevel% neq 0 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo Compilation successful!
echo.
echo Choose an option:
echo 1. Run GUI Application
echo 2. Run Algorithm Test
echo 3. Exit
echo.
set /p choice="Enter your choice (1-3): "

if "%choice%"=="1" (
    echo.
    echo Starting GUI Application...
    java -cp bin automata.MainUI
) else if "%choice%"=="2" (
    echo.
    echo Running Algorithm Test...
    java -cp bin automata.AutomataTest
) else if "%choice%"=="3" (
    echo Goodbye!
    exit /b 0
) else (
    echo Invalid choice. Starting GUI Application by default...
    java -cp bin automata.MainUI
)

echo.
pause