@echo off
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > sources.txt
javac -cp "lib/*" -d out @sources.txt && echo Build successful.
del sources.txt
