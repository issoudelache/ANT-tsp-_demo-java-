@echo off
REM Script pour lancer le mode CLI de l'application ACO-TSP

if "%1"=="" (
    echo Usage: run-cli.bat [simulate^|bench] [options]
    echo.
    echo Exemples:
    echo   run-cli.bat simulate --n 30 --m 30 --cycles 20 --seed 42
    echo   run-cli.bat bench
    echo   run-cli.bat bench --parallel --maxWorkers 8
    exit /b 1
)

REM Construire les arguments
set CLI_ARGS=%*

echo Lancement du mode CLI avec: %CLI_ARGS%
call gradlew.bat --no-daemon runCli -PcliArgs="%CLI_ARGS%"

pause

