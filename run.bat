@echo off
REM CHESSSI Chess Game Launch Script (Windows)

echo ================================
echo    CHESSSI - Chess Game
echo ================================
echo.
echo Starting application...
echo.

REM Check if Maven is installed
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo Maven not found. Using Maven Wrapper...
    if exist "mvnw.cmd" (
        call mvnw.cmd clean javafx:run
    ) else (
        echo Error: Maven Wrapper not found!
        pause
        exit /b 1
    )
) else (
    mvn clean javafx:run
)

pause
