@echo off
setlocal
cd /d "%~dp0"
if exist "SplitMate.jar" (
    java -jar "SplitMate.jar"
    goto end
)
where javac >nul 2>&1
if errorlevel 1 (
    echo Missing javac. Please follow README.md and add javac to PATH.
    goto end
)
javac -encoding UTF-8 SplitMate.java
if errorlevel 1 goto end
java SplitMate
:end
pause
