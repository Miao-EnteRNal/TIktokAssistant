@echo off
echo Pushing Drama Interactive Platform to GitHub...
echo.

echo Current commits to push:
git log --oneline origin/main..HEAD

echo.
echo Attempting to push...
echo.

REM Try multiple times with different configurations
echo Attempt 1: Standard push
git push origin main
if %ERRORLEVEL% EQU 0 (
    echo SUCCESS! Push completed.
    goto :done
)

echo Failed. Attempt 2: With increased buffer
git config --global http.postBuffer 524288000
git push origin main
if %ERRORLEVEL% EQU 0 (
    echo SUCCESS! Push completed.
    goto :done
)

echo Failed. Attempt 3: With HTTP/1.1
git config --global http.version HTTP/1.1
git push origin main
if %ERRORLEVEL% EQU 0 (
    echo SUCCESS! Push completed.
    goto :done
)

echo.
echo All attempts failed.
echo.
echo This may be due to:
echo   1. Network connectivity issues
echo   2. Firewall blocking GitHub
echo   3. Need VPN/proxy configuration
echo.
echo SOLUTIONS:
echo.
echo Solution 1: Configure proxy (if you have one)
echo   git config --global http.proxy http://127.0.0.1:YOUR_PROXY_PORT
echo   git config --global https.proxy https://127.0.0.1:YOUR_PROXY_PORT
echo   git push origin main
echo.
echo Solution 2: Use GitHub Desktop
echo   1. Open GitHub Desktop
echo   2. Add local repository: D:\DY
echo   3. Click "Push origin" button
echo.
echo Solution 3: Push via GitHub web interface
echo   1. Manually create files on GitHub
echo   2. Or upload using drag-and-drop
echo.
echo Current status:
git status

:done
echo.
pause