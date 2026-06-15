@echo off
setlocal
cd /d "%~dp0"

echo Preparing Hollow Knight project for GitHub...

git config --global --add safe.directory "%CD%"
if errorlevel 1 goto error

git config user.name "parhammansouri"
git config user.email "parhammansouri@users.noreply.github.com"

git add .gitignore PROJECT_REPORT.md README.md build.bat run.bat publish-to-github.bat src test
if errorlevel 1 goto error

git diff --cached --quiet
if errorlevel 1 (
    git commit -m "Update Hollow Knight Java project"
    if errorlevel 1 goto error
)

git remote get-url origin >nul 2>&1
if errorlevel 1 (
    git remote add origin https://github.com/parhammansouri/Hollow-Knight.git
) else (
    git remote set-url origin https://github.com/parhammansouri/Hollow-Knight.git
)
if errorlevel 1 goto error

git branch -M main
git push -u origin main
if errorlevel 1 goto error

echo.
echo Published successfully:
echo https://github.com/parhammansouri/Hollow-Knight
pause
exit /b 0

:error
echo.
echo Publishing failed. Keep this window open and send its last lines.
pause
exit /b 1
