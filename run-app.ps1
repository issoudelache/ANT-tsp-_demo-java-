# Script PowerShell pour forcer la compilation et l'exécution
# Gère les verrous de fichiers automatiquement

Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "Ant Colony Optimization - TSP Solver" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host ""

# Arrêter les processus Java (sauf celui en cours)
Write-Host "[1/5] Recherche de processus Java à arrêter..." -ForegroundColor Yellow
$currentPID = $PID
Get-Process java -ErrorAction SilentlyContinue | Where-Object { $_.Id -ne $currentPID } | ForEach-Object {
    Write-Host "  - Arrêt du processus Java (PID: $($_.Id))" -ForegroundColor Gray
    Stop-Process -Id $_.Id -Force -ErrorAction SilentlyContinue
}
Start-Sleep -Seconds 2

# Arrêter le daemon Gradle
Write-Host "[2/5] Arrêt du daemon Gradle..." -ForegroundColor Yellow
& .\gradlew.bat --stop 2>$null
Start-Sleep -Seconds 1

# Supprimer le dossier build de force
Write-Host "[3/5] Nettoyage du dossier build..." -ForegroundColor Yellow
if (Test-Path "build") {
    try {
        Remove-Item -Path "build" -Recurse -Force -ErrorAction Stop
        Write-Host "  ✓ Dossier build supprimé" -ForegroundColor Green
    } catch {
        Write-Host "  ⚠ Impossible de supprimer le dossier build (il sera recréé)" -ForegroundColor Yellow
    }
}

# Compiler
Write-Host "[4/5] Compilation du projet..." -ForegroundColor Yellow
$compileResult = & .\gradlew.bat --no-daemon compileJava 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "❌ ERREUR DE COMPILATION" -ForegroundColor Red
    Write-Host $compileResult
    Write-Host ""
    Write-Host "Solutions possibles:" -ForegroundColor Yellow
    Write-Host "1. Fermez IntelliJ IDEA complètement" -ForegroundColor White
    Write-Host "2. Redémarrez votre ordinateur" -ForegroundColor White
    Write-Host "3. Consultez INTELLIJ_SETUP.md pour plus d'aide" -ForegroundColor White
    Read-Host "Appuyez sur Entrée pour quitter"
    exit 1
}
Write-Host "  ✓ Compilation réussie" -ForegroundColor Green

# Lancer l'application
Write-Host "[5/5] Lancement de l'application JavaFX..." -ForegroundColor Yellow
Write-Host ""
Write-Host "🚀 Démarrage de l'interface graphique..." -ForegroundColor Cyan
Write-Host "   (La fenêtre va s'ouvrir dans quelques secondes)" -ForegroundColor Gray
Write-Host ""

& .\gradlew.bat --no-daemon run

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "❌ ERREUR D'EXÉCUTION" -ForegroundColor Red
    Write-Host ""
    Write-Host "Si vous voyez 'JavaFX runtime components are missing':" -ForegroundColor Yellow
    Write-Host "1. Vérifiez que Java 21 est installé: java -version" -ForegroundColor White
    Write-Host "2. Consultez INTELLIJ_SETUP.md pour la configuration" -ForegroundColor White
    Write-Host "3. Essayez: gradlew.bat --refresh-dependencies build" -ForegroundColor White
    Write-Host ""
    Read-Host "Appuyez sur Entrée pour quitter"
    exit 1
}

Write-Host ""
Write-Host "✅ Application fermée avec succès" -ForegroundColor Green
Read-Host "Appuyez sur Entrée pour quitter"

