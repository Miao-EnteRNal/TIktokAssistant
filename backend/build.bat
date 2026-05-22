@echo off
echo Building Drama Interactive Platform Backend...
echo.

REM Find Maven in IDEA
set IDEA_MAVEN=
for /d %%i in ("%LOCALAPPDATA%\JetBrains\IntelliJ IDEA*") do (
    if exist "%%i\plugins\maven\lib\maven3\bin\mvn.cmd" (
        set IDEA_MAVEN=%%i\plugins\maven\lib\maven3\bin\mvn.cmd
        goto :found
    )
)

:found
if defined IDEA_MAVEN (
    echo Found Maven at: %IDEA_MAVEN%
    echo Running: %IDEA_MAVEN% clean package -DskipTests
    echo.
    call "%IDEA_MAVEN%" clean package -DskipTests
) else (
    echo Maven not found in IDEA installation.
    echo Please use IDEA's Maven tool window to build the project.
    echo Steps:
    echo   1. Open View -^> Tool Windows -^> Maven
    echo   2. Expand Drama Platform -^> Lifecycle
    echo   3. Double-click 'clean'
    echo   4. Double-click 'package'
)

echo.
pause
