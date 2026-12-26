@echo off
cd /d "%~dp0"
javac -encoding UTF-8 -d out src\*.java
if errorlevel 1 (
    pause
    exit /b 1
)
echo Ouvrez http://localhost:8080 dans votre navigateur
java -cp out Main
pause
