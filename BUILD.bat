@echo off
cd /d "%~dp0"
call gradlew.bat build
if not errorlevel 1 echo Done! Your jar is in build\libs
pause
