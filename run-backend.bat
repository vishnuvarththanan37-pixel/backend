@echo off
REM Batch script to set JAVA_HOME and run Spring Boot application

echo === Ocean View Resort - Backend Setup ===
echo.

REM Try common Java locations
set JAVA_HOME=

if exist "C:\Program Files\Java\jdk-21" (
    set JAVA_HOME=C:\Program Files\Java\jdk-21
    goto :found
)
if exist "C:\Program Files\Java\jdk-21.0.10" (
    set JAVA_HOME=C:\Program Files\Java\jdk-21.0.10
    goto :found
)
if exist "C:\Program Files\Java\jdk-17" (
    set JAVA_HOME=C:\Program Files\Java\jdk-17
    goto :found
)
if exist "C:\Program Files\Java\jdk-11" (
    set JAVA_HOME=C:\Program Files\Java\jdk-11
    goto :found
)

echo Java installation not found in common locations.
echo Please set JAVA_HOME manually:
echo   set JAVA_HOME=C:\Program Files\Java\jdk-21
echo   mvn spring-boot:run
pause
exit /b 1

:found
echo Found Java at: %JAVA_HOME%
echo.
echo Java version:
"%JAVA_HOME%\bin\java.exe" -version
echo.
echo Starting Spring Boot application...
echo.

mvn spring-boot:run

pause

