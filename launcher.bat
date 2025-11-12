@echo off
echo ========================================
echo   Lanceur ACO TSP Solver
echo ========================================
echo.
echo Choisissez une option :
echo.
echo   1. Lancer l'interface graphique (JavaFX)
echo   2. Mode CLI - Simulation
echo   3. Mode CLI - Benchmarks sequentiel
echo   4. Mode CLI - Benchmarks parallele
echo   5. Executer les tests
echo   6. Quitter
echo.
set /p choice="Votre choix (1-6) : "

if "%choice%"=="1" (
    echo.
    echo Lancement de l'interface graphique...
    gradlew run
) else if "%choice%"=="2" (
    echo.
    echo Lancement simulation CLI (n=30, m=30, cycles=20, seed=42)...
    gradlew runCli -PcliArgs="simulate --n 30 --m 30 --cycles 20 --seed 42"
) else if "%choice%"=="3" (
    echo.
    echo Lancement benchmarks sequentiel...
    gradlew runCli -PcliArgs="bench"
) else if "%choice%"=="4" (
    echo.
    echo Lancement benchmarks parallele...
    gradlew runCli -PcliArgs="bench --parallel --maxWorkers 8"
) else if "%choice%"=="5" (
    echo.
    echo Execution des tests...
    gradlew test
) else if "%choice%"=="6" (
    echo Au revoir !
    exit /b 0
) else (
    echo Choix invalide !
    pause
    exit /b 1
)

echo.
pause

