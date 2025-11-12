@echo off
cls
echo ========================================
echo   BENCHMARK SERIE 1 UNIQUEMENT
echo   (10-150 villes, m=50 constant)
echo ========================================
echo.
echo Mode: Parallele (12 coeurs)
echo Duree estimee: ~2-3 minutes
echo.
echo Compilation...
call gradlew.bat compileJava -x test --quiet

if %ERRORLEVEL% NEQ 0 (
    echo [ERREUR] Compilation echouee
    pause
    exit /b 1
)

echo [OK] Compilation reussie
echo.
echo Lancement de la Serie 1 en mode parallele...
echo.

call gradlew.bat -PmainClass=com.antdemo.benchmark.RunSerie1Only run --console=plain

echo.
echo ========================================
echo   TERMINE !
echo ========================================
echo.
echo Prochaine etape :
echo 1. Ouvrir l'application JavaFX (ou la relancer)
echo 2. Aller dans l'onglet Benchmarks
echo 3. Cliquer sur "Recharger CSV"
echo 4. Aller dans "Serie 1: Villes"
echo 5. Le graphique devrait montrer une courbe de 10 a 150 villes
echo.
pause

