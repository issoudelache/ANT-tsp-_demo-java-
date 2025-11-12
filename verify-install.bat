@echo off
echo ========================================
echo Verification de l'installation Java
echo ========================================
echo.

echo Verification de la version Java...
java -version 2>nul
if %errorlevel% neq 0 (
    echo [ERREUR] Java n'est pas installe ou pas dans le PATH
    echo.
    echo Veuillez installer Java 17 en suivant INSTALL_JAVA.md
    pause
    exit /b 1
)

echo.
echo ========================================
echo Test de compilation du projet
echo ========================================
echo.

gradlew compileJava --no-daemon

if %errorlevel% equ 0 (
    echo.
    echo ========================================
    echo [SUCCES] Compilation reussie !
    echo ========================================
    echo.
    echo Vous pouvez maintenant :
    echo   - Lancer l'UI : gradlew run
    echo   - Lancer les tests : gradlew test
    echo   - Mode CLI : gradlew runCli -PcliArgs="simulate --n 30 --m 30 --cycles 20"
    echo.
) else (
    echo.
    echo ========================================
    echo [ERREUR] Echec de la compilation
    echo ========================================
    echo.
    echo Verifiez que vous avez Java 17 ou superieur :
    echo   java -version
    echo.
)

pause

