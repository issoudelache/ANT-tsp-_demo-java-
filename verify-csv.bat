@echo off
echo ========================================
echo   VERIFICATION CSV BENCHMARKS
echo ========================================
echo.

if exist exports\benchmarks_scientific_suite.csv (
    echo [OK] Fichier trouve : exports\benchmarks_scientific_suite.csv
    echo.

    for /f %%i in ('find /c /v "" ^< exports\benchmarks_scientific_suite.csv') do set lines=%%i
    echo Nombre de lignes : %lines%

    echo.
    echo --- SERIE 1 (N_VILLES) ---
    findstr /C:"N_VILLES" exports\benchmarks_scientific_suite.csv | find /c /v ""

    echo.
    echo --- SERIE 2 (M_FOURMIS) ---
    findstr /C:"M_FOURMIS" exports\benchmarks_scientific_suite.csv | find /c /v ""

    echo.
    echo --- SERIE 3 (CYCLES) ---
    findstr /C:"CYCLES" exports\benchmarks_scientific_suite.csv | find /c /v ""

    echo.
    echo --- Premiers resultats Série 1 ---
    findstr /C:"N_VILLES" exports\benchmarks_scientific_suite.csv | more +0

) else (
    echo [ERREUR] Fichier non trouve : exports\benchmarks_scientific_suite.csv
    echo.
    echo Lancez les benchmarks d'abord !
)

echo.
echo ========================================
pause

