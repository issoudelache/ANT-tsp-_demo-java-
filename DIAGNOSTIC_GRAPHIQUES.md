# 🔍 Guide de Diagnostic des Graphiques

## Problème : Les graphiques ne s'affichent pas

### Étapes de diagnostic

1. **Lancez l'application**
   ```cmd
   .\gradlew run --console=plain
   ```

2. **Allez dans l'onglet Benchmarks**

3. **Cliquez sur "Lancer TOUS les Benchmarks"**
   - Mode parallèle recommandé pour plus de rapidité

4. **Observez le terminal pendant l'exécution**
   
   Vous devriez voir :
   ```
   ================================================================================
   🚀 DÉMARRAGE DES BENCHMARKS - 9 SÉRIES COMPLÈTES
   ================================================================================
   📊 Série 1: 5 configurations générées
   📊 Série 2: 4 configurations générées
   ...
   ```

5. **À la fin de l'exécution, vérifiez le terminal**
   
   Vous devriez voir :
   ```
   💾 CsvIO.save() - Sauvegarde vers: C:\...\exports\benchmarks.csv
   📊 " + results.size() + " lignes de données à écrire
   ✅ Sauvegarde terminée avec succès
   ```

6. **Les données se rechargent automatiquement**
   
   Dans le terminal, vous verrez :
   ```
   📂 CsvIO.load() - Tentative de lecture: C:\...\exports\benchmarks.csv
   ✓ Fichier trouvé, lecture en cours...
   📄 XX lignes lues (dont 1 ligne d'en-tête)
   ✅ XX résultats chargés avec succès
   
   📊 SeriesController.setResults() - XX résultats chargés
     📊 Série 1 (villes): X résultats
     🐜 Série 2 (fourmis): X résultats
     ...
   ```

7. **Naviguez dans les onglets de séries**
   
   Pour chaque série, le terminal affichera :
   ```
   🔄 Serie1VillesView.refresh() appelée
     📊 Données récupérées: X résultats
     ✅ Graphique de temps mis à jour avec X points
     ✅ Graphique de qualité mis à jour avec X points
   ```

## Si aucune donnée n'est affichée

### Cause possible 1 : Aucun résultat ne matche les filtres

Dans le terminal, vous verrez :
```
⚠️ Série 1: Aucun résultat après filtrage. Premiers résultats disponibles:
  n=20, m=20, cycles=30, α=1.0, β=5.0, p=0.5
  ...
```

**Solution** : Les filtres sont corrects, les benchmarks devraient matcher.

### Cause possible 2 : Le CSV n'a pas été créé

Dans le terminal, vous verrez :
```
⚠️ Fichier non trouvé: C:\...\exports\benchmarks.csv
```

**Solution** : Lancez les benchmarks depuis l'onglet Benchmarks.

### Cause possible 3 : Erreur de chargement

Dans le terminal, vous verrez :
```
❌ Erreur lors du chargement du CSV : ...
```

**Solution** : Vérifiez que le fichier `exports/benchmarks.csv` n'est pas corrompu.

## Test manuel : Charger un CSV existant

1. **Cliquez sur "Recharger CSV"**

2. **Observez le terminal** :
   ```
   📂 CsvIO.load() - Tentative de lecture: ...
   ✓ Fichier trouvé, lecture en cours...
   📄 XX lignes lues
   ✅ XX résultats chargés avec succès
   ```

3. **Les graphiques doivent se mettre à jour automatiquement**

## Vérification du fichier CSV

1. **Ouvrez le fichier** : `exports/benchmarks.csv`

2. **Vérifiez la première ligne (en-tête)** :
   ```
   n,m,cycles,alpha,beta,p,Q,seed,runtime_sec,best_len_global,mode
   ```

3. **Vérifiez qu'il y a des données** :
   ```
   20,20,30,1.0,5.0,0.5,100.0,42,0.145,245.67,parallel
   40,40,30,1.0,5.0,0.5,100.0,42,0.523,478.92,parallel
   ```

## Logs attendus pour un fonctionnement normal

### Au démarrage de l'app
```
ℹ️ Aucun CSV trouvé au démarrage (normal si première exécution)
```
OU
```
📊 Chargement initial: XX résultats depuis ...
```

### Après lancement des benchmarks
```
═══════════════════════════════════════════════════════════════════════════════
🎉 BENCHMARKS TERMINÉS
═══════════════════════════════════════════════════════════════════════════════
⏱️  Temps total d'exécution: XXX.XX secondes
📊 Total de configurations exécutées: XX
...

💾 CsvIO.save() - Sauvegarde vers: ...
✅ Sauvegarde terminée avec succès

📂 CsvIO.load() - Tentative de lecture: ...
✅ XX résultats chargés avec succès

📊 SeriesController.setResults() - XX résultats chargés
  📊 Série 1 (villes): 5 résultats
  🐜 Série 2 (fourmis): 4 résultats
  🔄 Série 3 (cycles): 5 résultats
  α Série 4 (alpha): 5 résultats
  β Série 5 (beta): 5 résultats
  💧 Série 6 (persistance): 4 résultats
  ⚖️ Série 7 (ratio): 5 résultats
  🎲 Série 8 (repro): X groupes
  🔥 Série 9 (extrêmes): 10 résultats
```

### Quand vous changez d'onglet de série
```
🔄 Serie1VillesView.refresh() appelée
  📊 Données récupérées: 5 résultats
  ✅ Graphique de temps mis à jour avec 5 points
  ✅ Graphique de qualité mis à jour avec 5 points
```

## Si tout fonctionne correctement

Vous devriez voir dans chaque onglet de série :
- ✅ Un label avec les KPIs (nombre de tests, temps min/max, etc.)
- ✅ Un graphique de temps d'exécution avec des points
- ✅ Un graphique de qualité avec des points

## Contact / Aide

Si le problème persiste après avoir vérifié tous ces points :
1. Copiez les logs du terminal
2. Vérifiez que le fichier CSV existe et contient des données
3. Vérifiez que les paramètres dans le CSV matchent les filtres des séries

