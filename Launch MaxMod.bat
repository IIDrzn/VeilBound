@echo off
setlocal
pushd "%~dp0" || exit /b 1
rem Prefer the Java 25 toolchain installed alongside the project.
for /d %%D in ("%CD%\.toolchain\jdk-25*") do (
    if exist "%%~fD\bin\java.exe" set "JAVA_HOME=%%~fD"
)
set "JAVA_TOOL_OPTIONS=%JAVA_TOOL_OPTIONS% -Djavax.net.ssl.trustStore=NONE -Djavax.net.ssl.trustStoreType=Windows-ROOT"
set "GRADLE_USER_HOME=%CD%\.gradle-user-home"
set "GRADLE_OPTS=%GRADLE_OPTS% -Dorg.gradle.native=false"
set "MAXMOD_GRADLE=%CD%\gradlew.bat"
set "MAXMOD_MODE="

rem Reuse the locally cached Gradle installation when available.
for /d %%D in ("%GRADLE_USER_HOME%\wrapper\dists\gradle-9.2.1-bin\*" "%CD%\..\CraftGhould\.gradle-user-home\wrapper\dists\gradle-9.2.1-bin\*") do (
    if exist "%%~fD\gradle-9.2.1\bin\gradle.bat" (
        set "MAXMOD_GRADLE=%%~fD\gradle-9.2.1\bin\gradle.bat"
        set "MAXMOD_MODE=--offline"
    )
)

call "%MAXMOD_GRADLE%" %MAXMOD_MODE% --console=plain runClient %*
set "MAXMOD_EXIT=%ERRORLEVEL%"
popd
if not "%MAXMOD_EXIT%"=="0" (
    echo.
    echo Veil Bound could not start. Review the error above.
    pause
)
exit /b %MAXMOD_EXIT%
