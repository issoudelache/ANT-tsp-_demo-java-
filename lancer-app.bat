@echo off
REM Script de lancement pour ACO TSP JavaFX Application
REM Ce script évite les problèmes de verrouillage de fichiers

echo.
echo ========================================
echo   ACO TSP Solver - Application JavaFX
echo ========================================
echo.

REM Vérifier si IntelliJ est en cours d'exécution
tasklist /FI "IMAGENAME eq idea64.exe" 2>NUL | find /I /N "idea64.exe">NUL
if "%ERRORLEVEL%"=="0" (
    echo [AVERTISSEMENT] IntelliJ IDEA est en cours d'execution.
    echo.
    echo Pour eviter les conflits de fichiers verrouillaes, vous avez 2 options:
    echo.
    echo   1. Lancez l'application DEPUIS IntelliJ:
    echo      - Ouvrez App.java
    echo      - Cliquez sur la fleche verte a cote de main^(^)
    echo.
    echo   2. Fermez IntelliJ et relancez ce script
    echo.
    echo Appuyez sur une touche pour continuer quand meme...
    pause >nul
)

echo Tentative de lancement...
echo.

REM Arrêter les daemons Gradle existants
echo [ETAPE 1/4] Arret des processus Gradle...
call gradlew.bat --stop >nul 2>&1

REM Attendre un peu
timeout /t 2 /nobreak >nul

REM Supprimer le dossier build pour éviter les verrouillages
echo [ETAPE 2/4] Suppression du dossier build...
if exist build (
    rmdir /s /q build 2>nul
    if exist build (
        echo [AVERTISSEMENT] Impossible de supprimer completement le dossier build.
        echo Certains fichiers sont peut-etre verrouillaes.
    ) else (
        echo Dossier build supprime avec succes.
    )
) else (
    echo Dossier build deja absent.
)

REM Lancer l'application sans daemon pour éviter les verrouillages
echo [ETAPE 3/4] Lancement de l'application JavaFX...
echo.
call gradlew.bat --no-daemon run

echo.
echo [ETAPE 4/4] Application terminee.
echo.

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ========================================
    echo   ERREUR lors du lancement
    echo ========================================
    echo.
    echo Solutions:
    echo   - Fermez IntelliJ IDEA completement
    echo   - Reessayez ce script
    echo   - Ou lancez depuis IntelliJ (App.java ^> Run)
    echo.
) else (
    echo Application fermee normalement.
)

pause

