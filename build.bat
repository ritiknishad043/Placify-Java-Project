@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
if exist sources.txt del sources.txt
for /r src %%f in (*.java) do (
    set "p=%%f"
    set "p=!p:\=/!"
    echo "!p!">> sources.txt
)
javac -cp "lib/*" -d out @sources.txt && echo Build successful.
del sources.txt