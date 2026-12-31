@echo off
REM Compile (targets Java 8 so it runs on the installed java.exe) and run the demo.
REM Usage:  run.bat         -> demo
REM         run.bat bench   -> benchmarks
cd /d "%~dp0"
if not exist out mkdir out
javac --release 8 -Xlint:-options -d out src\*.java || exit /b 1
java -cp out Main %1
pause
