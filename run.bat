@echo off
rem Builds and launches Urbanis on Windows.
rem
rem Usage: run.bat [map]
rem   map: path of a .tmx map, relative to the assets folder (for example maps\my_map.tmx).
rem        Without it, the game opens its default map.

setlocal
rem Gradle must run from the project folder, wherever the script is called from.
cd /d "%~dp0"

if not defined JAVA_HOME (
    where java >nul 2>nul
    if errorlevel 1 (
        echo Java was not found. Install a JDK 21 ^(for example from https://adoptium.net^) and try again.
        set "EXIT_CODE=1"
        goto end
    )
)

set "MAP=%~1"
if not "%MAP%"=="" goto check_map
echo The first launch can take a few minutes: Gradle downloads what the game needs.
call gradlew.bat lwjgl3:run
set "EXIT_CODE=%ERRORLEVEL%"
goto end

:check_map
rem LibGDX paths use slashes on every system, so backslashes typed on Windows are converted.
set "MAP=%MAP:\=/%"
rem The game reads maps from the assets folder, so "assets/maps/x.tmx" is accepted as "maps/x.tmx".
if /i "%MAP:~0,7%"=="assets/" set "MAP=%MAP:~7%"

if not exist "assets\%MAP:/=\%" (
    echo Map not found: assets\%MAP:/=\%
    echo Available maps:
    dir /b assets\maps\*.tmx
    set "EXIT_CODE=1"
    goto end
)

echo The first launch can take a few minutes: Gradle downloads what the game needs.
rem The inner quotes keep a map name with spaces in one piece: Gradle splits --args on spaces.
call gradlew.bat lwjgl3:run --args="'%MAP%'"
set "EXIT_CODE=%ERRORLEVEL%"

:end
rem Keeps the window open when the script is started with a double click, so errors stay readable.
pause
exit /b %EXIT_CODE%
