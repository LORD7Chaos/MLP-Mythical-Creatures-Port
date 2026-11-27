@echo off
cd /d "%~dp0"
git rev-parse --git-dir >nul 2>&1 || git init -b main || exit /b 1
git rev-parse --verify HEAD >nul 2>&1
if errorlevel 1 (
 git add . || exit /b 1
 git commit -m "Initial commit" || exit /b 1
 git tag 1.0.0-alpha || exit /b 1
)
echo Git repository ready.
pause
