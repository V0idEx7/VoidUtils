@echo off
setlocal
cd /d "%~dp0"
echo ==========================================
echo          VoidUtils - Fabric 26.4
echo ==========================================

where java >nul 2>nul
if errorlevel 1 (
  echo ERROR: Java was not found. Install Java 25 or newer and add it to PATH.
  pause
  exit /b 1
)
java -version

where gradle >nul 2>nul
if errorlevel 1 (
  echo ERROR: Gradle was not found.
  echo Install Gradle 9.8 or newer and add it to PATH.
  pause
  exit /b 1
)

call gradle --version
if errorlevel 1 (
  echo ERROR: Gradle could not start.
  pause
  exit /b 1
)

call gradle clean build
if errorlevel 1 (
  echo.
  echo BUILD FAILED. Check the Gradle error output above.
  pause
  exit /b 1
)

echo.
echo BUILD COMPLETE:
echo %CD%\build\libs\voidutils-1.0.0.jar
explorer "%CD%\build\libs"
pause
