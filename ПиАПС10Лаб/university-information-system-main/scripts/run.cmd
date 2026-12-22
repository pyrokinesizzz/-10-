@echo off
cd /d "%~dp0\.."
if not exist "target\university-information-system.jar" call mvn -B -ntp package
java -jar "target\university-information-system.jar" %*
