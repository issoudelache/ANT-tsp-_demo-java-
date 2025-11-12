@echo off
echo ====================================
echo Ant Colony Optimization - TSP Solver
echo ====================================
echo.

REM Fermer IntelliJ si ouvert (optionnel)
echo [1/3] Verification de l'environnement...
java -version
echo.

REM Nettoyer et compiler
echo [2/3] Compilation du projet...
call gradlew.bat --no-daemon compileJava
if %ERRORLEVEL% NEQ 0 (
    echo Erreur de compilation!
    pause
    exit /b %ERRORLEVEL%
)
echo.

REM Lancer l'application
echo [3/3] Lancement de l'application JavaFX...
call gradlew.bat --no-daemon run
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ==========================================
    echo ERREUR: Impossible de lancer l'application
    echo ==========================================
    echo.
    echo Solutions possibles:
    echo 1. Fermez IntelliJ IDEA completement
    echo 2. Supprimez le dossier 'build' manuellement
    echo 3. Executez: gradlew.bat clean build run
    echo.
    pause
    exit /b %ERRORLEVEL%
)

pause

