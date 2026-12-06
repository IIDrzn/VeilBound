@echo off
setlocal EnableExtensions DisableDelayedExpansion
title Veilbound - Minecraft Development Launcher

rem Run from the repository containing this script, or the default clone path.
set "PROJECT=%~dp0"
if not exist "%PROJECT%gradlew.bat" set "PROJECT=%USERPROFILE%\Documents\GitHub\Veilbound\"
if not exist "%PROJECT%gradlew.bat" (
    echo ERROR: Cannot locate gradlew.bat.
    echo Place this launcher in the Veilbound repository root, next to gradlew.bat.
    echo Checked the script folder and the default GitHub clone location.
    pause
    exit /b 1
)

pushd "%PROJECT%" || (
    echo ERROR: Could not open the Veilbound project directory.
    pause
    exit /b 1
)

echo ============================================================
echo  Veilbound - Minecraft Development Client
echo ============================================================
echo Project: %CD%
echo Building and launching the local source with Gradle...
echo No Git pull, reset, or clean will be performed.
echo.

call gradlew.bat runClient
set "RESULT=%ERRORLEVEL%"
popd

echo.
if not "%RESULT%"=="0" (
    echo Launch failed with exit code %RESULT%.
    echo Review the Gradle error above. If Java is the issue, check JAVA_HOME and the required JDK.
) else (
    echo Minecraft client closed successfully.
)
pause
exit /b %RESULT%
