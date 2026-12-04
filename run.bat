@echo off
chcp 65001 >nul
cd /d "%~dp0"
if not exist out mkdir out
if not exist lib mkdir lib

echo [1/2] Dang bien dich du an QuanLyStudio...
dir /s /b src\*.java > sources.txt
javac --release 17 -encoding UTF-8 -cp "lib\*" -d out @sources.txt
del sources.txt
if errorlevel 1 (
    echo Bien dich that bai!
    pause
    exit /b 1
)

echo [2/2] Dang khoi chay ung dung QuanLyStudio...
java -Dfile.encoding=UTF-8 -cp "out;lib\*" Main
