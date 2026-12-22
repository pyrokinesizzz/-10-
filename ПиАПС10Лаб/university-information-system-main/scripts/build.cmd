@echo off
cd /d "%~dp0\.."
mvn -B -ntp clean package
