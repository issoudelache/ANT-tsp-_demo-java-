@echo off
REM Script d'exécution direct sans recompilation

echo ========================================
echo Lancement direct de l'application JavaFX
echo ========================================
echo.

REM Vérifier que les classes sont compilées
if not exist "build\classes\java\main\com\antdemo\view\App.class" (
    echo Les classes ne sont pas compilees. Compilation en cours...
    call gradlew.bat --no-daemon compileJava
    if %ERRORLEVEL% NEQ 0 (
        echo ERREUR: Impossible de compiler. Fermez IntelliJ et reessayez.
        pause
        exit /b 1
    )
)

echo Lancement de l'application...
echo.

REM Lancer directement avec java
call gradlew.bat --no-daemon run --args=""

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ========================================
    echo ERREUR lors de l'execution
    echo ========================================
    echo.
    echo Essayez:
    echo 1. Fermez IntelliJ IDEA
    echo 2. Executez: run-app.ps1 (PowerShell)
    echo 3. Ou: gradlew.bat --stop puis gradlew.bat run
    echo.
)

pause

