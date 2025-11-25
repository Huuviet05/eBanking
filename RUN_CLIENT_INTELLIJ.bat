@echo off
echo.
echo ========================================
echo   FIX: Chay Client bang Maven cua IntelliJ
echo ========================================
echo.

cd /d "%~dp0eBanking-Client"

echo Dang compile...
call "%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.9\maven\bin\mvn.cmd" clean compile

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo Loi: Maven khong tim thay!
    echo.
    echo Hay chay lenh nay trong Terminal cua IntelliJ:
    echo    cd eBanking-Client
    echo    mvn javafx:run
    echo.
    pause
    exit /b 1
)

echo.
echo Dang chay JavaFX Client...
echo ========================================
call "%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.9\maven\bin\mvn.cmd" javafx:run

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo Loi: Khong the chay!
    echo.
    echo Solution: Mo Terminal trong IntelliJ (Alt+F12) va chay:
    echo    cd eBanking-Client
    echo    mvn javafx:run
    echo.
)

pause
