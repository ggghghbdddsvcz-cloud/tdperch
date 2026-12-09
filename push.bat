@echo off
setlocal
cd /d "%~dp0"

set REPO_TDPERCH=https://github.com/ggghghbdddsvcz-cloud/tdperch.git

where git >nul 2>nul
if errorlevel 1 (
    echo Git is not installed or not on PATH.
    pause
    exit /b 1
)

if not exist ".git" (
    git init
)
git config user.email "ggghghbdddsvcz@gmail.com"
git config user.name "ggghghbdddsvcz-cloud"
git checkout -B main

git add -A
git commit -m "Junshin - update"

git remote remove origin >nul 2>&1
git remote add origin %REPO_TDPERCH%

echo.
echo Force-pushing to %REPO_TDPERCH% (branch main)...
git push -u origin main --force
if errorlevel 1 (
  echo.
  echo Push to tdperch FAILED. If GitHub asked for login, use a Personal Access Token as password.
  pause
  exit /b 1
)

echo.
echo Done. Check the Actions tab on GitHub for the APK build.
pause
