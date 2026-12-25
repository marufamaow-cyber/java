@echo off
setlocal
cd /d "%~dp0"
if exist "FolderLens.jar" (
    java -jar "FolderLens.jar"
    goto end
)
where javac >nul 2>&1
if errorlevel 1 (
    echo Missing javac. Please follow README.md and add javac to PATH.
    goto end
)
javac -encoding UTF-8 FolderLens.java
if errorlevel 1 goto end
java FolderLens
:end
pause
