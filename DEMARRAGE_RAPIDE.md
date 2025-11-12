# 🚀 Démarrage Rapide - ACO TSP Solver

## ✅ Lancement de l'application

### Option 1 : Via le script batch (Recommandé)
```cmd
.\lancer-app.bat
```

### Option 2 : Via Gradle directement
```cmd
.\gradlew run
```

### Option 3 : Depuis IntelliJ IDEA
1. Ouvrez le fichier `src/main/java/com/antdemo/view/App.java`
2. Cliquez sur la flèche verte ▶️ à côté de `public static void main`
3. Ou utilisez le raccourci : **Shift + F10**

## 📊 Utilisation des Benchmarks

### 1. Lancer tous les benchmarks (9 séries complètes)

1. Allez dans l'onglet **"📊 Benchmarks"**
2. Choisissez le mode :
   - **🔹 Séquentiel** : Plus lent, utilise 1 seul cœur
   - **⚡ Parallèle** : Rapide, utilise tous vos cœurs CPU
3. Cliquez sur **"🚀 Lancer TOUS les Benchmarks (9 Séries)"**

### 2. Suivre la progression

**Dans le terminal**, vous verrez en temps réel :
```
================================================================================
🚀 DÉMARRAGE DES BENCHMARKS - 9 SÉRIES COMPLÈTES
================================================================================
📊 Série 1: 5 configurations générées
📊 Série 2: 4 configurations générées
...

╔═══════════════════════════════════════════════════════════════════════════════╗
║ 📊 SÉRIE 1 - 5 configurations                                                
╚═══════════════════════════════════════════════════════════════════════════════╝

  [Parallel] n=20 m=20 cycles=30 -> 0.145s, bestLen=245.6734
  [Parallel] n=40 m=40 cycles=30 -> 0.523s, bestLen=478.9201
  ...

✅ Série 1 terminée en 2.34 secondes
   Meilleure longueur trouvée: 245.6734

...

═══════════════════════════════════════════════════════════════════════════════
🎉 BENCHMARKS TERMINÉS
═══════════════════════════════════════════════════════════════════════════════
⏱️  Temps total d'exécution: 127.45 secondes (2.12 minutes)
📊 Total de configurations exécutées: 51
⚡ Mode: Parallèle (8 workers)
🏆 Meilleure longueur globale: 245.6734
📈 Temps moyen par configuration: 2.499 secondes
═══════════════════════════════════════════════════════════════════════════════
```

### 3. Visualiser les résultats

Après l'exécution :
1. Les données sont automatiquement rechargées
2. Naviguez dans les 9 onglets de séries pour voir :
   - 📊 Graphiques de performance
   - 🎯 Analyses de qualité
   - 📈 Tendances et optimums

Ou cliquez sur **"📂 Recharger CSV"** pour forcer le rechargement.

## 📁 Fichiers générés

### exports/benchmarks.csv
Contient tous les résultats au format CSV :
```csv
n,m,cycles,alpha,beta,p,Q,seed,runtime_sec,best_len_global,mode
20,20,30,1.0,5.0,0.5,100.0,42,0.145,245.67,parallel
40,40,30,1.0,5.0,0.5,100.0,42,0.523,478.92,parallel
```

**💡 Astuce** : Ce fichier est compatible avec la version Python du projet.

## 🎨 Simulation interactive

### Onglet "Simulation ACO"

1. Configurez les paramètres :
   - **Nombre de villes** (5-1000)
   - **Nombre de fourmis**
   - **Alpha** (influence phéromone)
   - **Beta** (influence heuristique)
   - **Rho** (évaporation)
   - **Q** (quantité de phéromone)
   - **Nombre de cycles**

2. Cliquez sur **"Init"** pour générer un nouveau problème

3. Options d'exécution :
   - **"1 cycle"** : Exécute un seul cycle (pour voir étape par étape)
   - **"Exécuter N cycles"** : Lance l'optimisation complète avec animation

4. Observez :
   - 🐜 Les fourmis se déplacer en temps réel
   - 📊 Le graphique de convergence
   - 🎯 Le meilleur tour trouvé

## ⚙️ Paramètres recommandés

### Pour débuter (rapide)
- **Villes** : 20-30
- **Fourmis** : 20-30
- **Cycles** : 30-50
- **Mode** : Séquentiel

### Pour des résultats de qualité
- **Villes** : 50-100
- **Fourmis** : 50-100
- **Cycles** : 100-200
- **Mode** : Parallèle

### Pour les tests extrêmes
- **Villes** : 200+
- **Fourmis** : 200+
- **Cycles** : 200+
- **Mode** : Parallèle (requis)

## 🐛 Résolution de problèmes

### L'application ne démarre pas
1. Fermez IntelliJ complètement
2. Relancez : `.\lancer-app.bat`

### Erreur "fichier verrouillé"
1. Arrêtez Gradle : `.\gradlew --stop`
2. Fermez IntelliJ
3. Relancez l'application

### Le CSV ne se charge pas
- Vérifiez que le fichier existe : `exports/benchmarks.csv`
- Lancez d'abord les benchmarks pour générer les données
- Le chemin complet s'affiche dans le terminal lors du chargement

### Les benchmarks sont trop lents
- Passez en **mode Parallèle**
- Réduisez les configurations (modifiez les séries)
- Augmentez le nombre de workers

## 📚 Documentation complète

- **BENCHMARKS_GUIDE.md** : Guide détaillé des 9 séries de tests
- **README.md** : Documentation complète du projet
- **IMPLEMENTATION_COMPLETE.md** : Détails techniques de l'implémentation

## 🎯 Premiers pas

1. **Testez la simulation** :
   ```
   Lancez l'app → Onglet "Simulation" → Init → Exécuter N cycles
   ```

2. **Lancez un benchmark léger** :
   ```
   Onglet "Benchmarks" → Mode Séquentiel → Lancer TOUS les Benchmarks
   ```

3. **Explorez les résultats** :
   ```
   Naviguez dans les 9 onglets de séries pour voir les analyses
   ```

## ⚡ Raccourcis clavier IntelliJ

- **Shift + F10** : Exécuter l'application
- **Ctrl + F5** : Recompiler et relancer
- **Shift + F9** : Déboguer
- **Alt + Shift + F10** : Choisir la configuration d'exécution

## 💻 Ligne de commande

### Compiler
```cmd
.\gradlew build
```

### Exécuter les tests
```cmd
.\gradlew test
```

### Nettoyer le projet
```cmd
.\gradlew clean
```

### Mode CLI (optionnel)
```cmd
.\gradlew runCli -PcliArgs="simulate --n 30 --m 30 --cycles 20"
```

Bonne optimisation ! 🐜🎯

