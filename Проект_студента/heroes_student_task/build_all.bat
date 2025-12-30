@echo off
chcp 65001 >nul
echo ========================================
echo HEROES PROJECT: FULL BUILD SCRIPT
echo ========================================
echo.

REM Configuration
set PROJECT_DIR=%~dp0
set GAME_DIR=%PROJECT_DIR%..\..\готовая_игра\heroes
set JARS_DIR=%GAME_DIR%\jars
set JAR_NAME=obf.jar
set LIB_PATH=libs\heroes_task_lib-1.0-SNAPSHOT.jar

echo [1/6] Checking prerequisites...
if not exist "%LIB_PATH%" (
    echo ERROR: Library not found at %LIB_PATH%
    echo Please make sure heroes_task_lib-1.0-SNAPSHOT.jar is in libs folder
    pause
    exit /b 1
)

echo [2/6] Cleaning previous build...
if exist bin rmdir /s /q bin
if exist %JAR_NAME% del %JAR_NAME%
mkdir bin

echo [3/6] Compiling Java files...
javac -cp "%LIB_PATH%" -d bin src\programs\*.java

if %errorlevel% neq 0 (
    echo ERROR: Compilation failed!
    pause
    exit /b 1
)

echo ✓ Compiled: 
dir /b bin\programs\*.class

echo [4/6] Creating JAR file...
"C:\Program Files\Java\jdk-21\bin\jar.exe" cf %JAR_NAME% -C bin .

if %errorlevel% neq 0 (
    echo ERROR: Failed to create JAR!
    pause
    exit /b 1
)

echo ✓ JAR created: %JAR_NAME% (%JAR_SIZE% bytes)
for %%F in (%JAR_NAME%) do set JAR_SIZE=%%~zF

echo [5/6] Creating game directories...
if not exist "%JARS_DIR%" mkdir "%JARS_DIR%"

echo [6/6] Deploying to game...
copy %JAR_NAME% "%JARS_DIR%\%JAR_NAME%" /Y >nul

if %errorlevel% equ 0 (
    echo ✓ Successfully deployed to:
    echo   %JARS_DIR%\%JAR_NAME%
    
    echo.
    echo ========================================
    echo BUILD SUCCESSFUL!
    echo ========================================
    echo.
    echo To test your implementations:
    echo 1. Navigate to: %GAME_DIR%
    echo 2. Run: java -jar "Heroes Battle-1.0.0.jar"
    echo 3. In game: 
    echo    - Click "Start New Game"
    echo    - Click "Generate Preset" (tests GeneratePresetImpl)
    echo    - Create army and start battle
    echo.
)
pause