@echo off
title Complaint Registration and Tracking System - Java OOP
cls
echo ======================================================================
echo    Complaint Registration and Tracking System (Java 17 OOP)
echo ======================================================================
echo.
echo  1. Launch Web Application (Starts local server and opens browser)
echo  2. Compile and Run Java Swing GUI Application (ComplaintGUI.java)
echo  3. Compile and Run Native Java Console Program (Main.java)
echo  4. Recompile Java Source Files
echo  5. Exit
echo.
set /p choice="Enter option (1-5): "

if "%choice%"=="1" goto run_web
if "%choice%"=="2" goto run_gui
if "%choice%"=="3" goto run_java
if "%choice%"=="4" goto compile_java
if "%choice%"=="5" goto end

:run_web
echo.
echo Starting local web server...
start "" "http://localhost:3000"
node local_server.js
pause
goto end

:run_gui
echo.
if not exist "bin\ComplaintGUI.class" (
    echo Compiling Java source files...
    if not exist "bin" mkdir "bin"
    javac -d bin src\*.java
)
echo Launching Java Swing GUI Application...
start "" javaw -cp bin ComplaintGUI
goto end

:run_java
echo.
if not exist "bin\Main.class" (
    echo Compiling Java source files...
    if not exist "bin" mkdir "bin"
    javac -d bin src\*.java
)
echo Running Java Application...
echo.
java -cp bin Main --cli
pause
goto end

:compile_java
echo.
echo Compiling all Java files in src\ to bin\...
if not exist "bin" mkdir "bin"
javac -d bin src\*.java
if %ERRORLEVEL% EQU 0 (
    echo Compilation successful!
) else (
    echo Compilation failed.
)
pause
goto end

:end
