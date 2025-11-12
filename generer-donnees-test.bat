@echo off
REM Script pour générer des données de test pour les benchmarks

echo.
echo ========================================
echo   Generation de Donnees de Test
echo ========================================
echo.

echo [ETAPE 1/2] Compilation du generateur...
call gradlew.bat --no-daemon compileJava

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERREUR: Echec de la compilation
    pause
    exit /b 1
)

echo.
echo [ETAPE 2/2] Execution du generateur...
call gradlew.bat --no-daemon run --args="com.antdemo.view.BenchmarkDataGenerator"

echo.
echo ========================================
echo   Generation Terminee !
echo ========================================
echo.
echo Le fichier exports/benchmarks.csv contient maintenant des donnees de test.
echo Vous pouvez lancer l'application pour voir les graphiques.
echo.

pause

