@echo off
REM Simple VPN Build Script for Windows
setlocal enabledelayedexpansion

echo Building Simple VPN...

REM Create build directory
if not exist build mkdir build

REM Build Java application
echo Building Java application...
call gradlew.bat clean build
if %ERRORLEVEL% neq 0 (
    echo Java build failed!
    exit /b 1
)

REM Create executable JAR
echo Creating executable JAR...
call gradlew.bat shadowJar
if %ERRORLEVEL% neq 0 (
    echo JAR creation failed!
    exit /b 1
)

echo Build complete!
echo.
echo To run the Java application:
echo   gradlew.bat run
echo.
echo To run the executable JAR:
echo   java -jar build\libs\vpn-client.jar
echo.
echo Note: C++ backend requires Linux/WSL2 for compilation