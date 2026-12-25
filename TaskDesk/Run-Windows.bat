@echo off
setlocal
cd /d "%~dp0"
if exist "TaskDesk.jar" (
    java -jar "TaskDesk.jar"
    goto end
)
where javac >nul 2>&1
if errorlevel 1 (
    echo Missing javac. Please follow README.md and add javac to PATH.
    goto end
)
javac -encoding UTF-8 TicketBook.java TaskDesk.java
if errorlevel 1 goto end
java TaskDesk
:end
pause
