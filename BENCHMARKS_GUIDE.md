# 📊 Guide des Benchmarks ACO TSP

## Vue d'ensemble

Le système de benchmarks exécute **9 séries de tests scientifiques** pour analyser le comportement de l'algorithme ACO (Ant Colony Optimization) sur le problème du TSP.

## 🚀 Comment lancer les benchmarks

### Depuis l'interface graphique

1. Lancez l'application : `.\lancer-app.bat` ou depuis IntelliJ
2. Allez dans l'onglet **"📊 Benchmarks"**
3. Choisissez le mode d'exécution :
   - **🔹 Séquentiel (1 cœur)** : Plus lent mais prévisible
   - **⚡ Parallèle (N cœurs)** : Plus rapide, utilise tous vos cœurs CPU
4. Ajustez le nombre de workers si mode parallèle
5. Cliquez sur **"🚀 Lancer TOUS les Benchmarks (9 Séries)"**

### Suivi en temps réel

Pendant l'exécution, vous verrez dans le **terminal** :
- ✅ Nombre de configurations générées par série
- 📊 Progression série par série
- ⏱️ Temps d'exécution de chaque benchmark individuel
- 🏆 Meilleure longueur trouvée par série
- 📈 Temps total et statistiques finales

## 📋 Les 9 séries de tests

### Série 1 : Nombre de villes (n)
- **Paramètre variable** : n ∈ {20, 40, 60, 80, 100}
- **Objectif** : Observer la complexité en fonction de la taille du problème
- **Configurations** : 5

### Série 2 : Nombre de fourmis (m)
- **Paramètre variable** : m ∈ {10, 20, 40, 80}
- **Objectif** : Analyser l'impact du nombre d'agents sur la qualité
- **Configurations** : 4

### Série 3 : Nombre de cycles
- **Paramètre variable** : cycles ∈ {10, 30, 50, 100, 200}
- **Objectif** : Étudier la convergence de l'algorithme
- **Configurations** : 5

### Série 4 : Alpha (α)
- **Paramètre variable** : α ∈ {0.5, 1.0, 1.5, 2.0, 3.0}
- **Objectif** : Influence de la phéromone
- **Configurations** : 5

### Série 5 : Beta (β)
- **Paramètre variable** : β ∈ {1.0, 3.0, 5.0, 8.0, 10.0}
- **Objectif** : Influence de la visibilité (heuristique)
- **Configurations** : 5

### Série 6 : Persistance (p)
- **Paramètre variable** : p ∈ {0.3, 0.5, 0.7, 0.9}
- **Objectif** : Balance entre mémoire et oubli
- **Configurations** : 4

### Série 7 : Ratio m/n
- **Paramètre variable** : ratio ∈ {0.25, 0.5, 1.0, 2.0, 3.0}
- **Objectif** : Relation optimale fourmis/villes
- **Configurations** : 5

### Série 8 : Reproductibilité
- **Paramètre variable** : seed ∈ {42, 123, 456, 789, 1011}
- **Objectif** : Stabilité de l'algorithme avec différents seeds
- **Configurations** : 15 (3 tailles × 5 seeds)

### Série 9 : Configurations extrêmes
- **Objectif** : Tester les limites de l'algorithme
- **Configurations** : 3 configs lourdes

## 📊 Résultats et fichier CSV

### Emplacement
Les résultats sont sauvegardés dans : `exports/benchmarks.csv`

### Structure du CSV
```
n,m,cycles,alpha,beta,p,Q,seed,runtime_sec,best_len_global,mode
20,20,30,1.0,5.0,0.5,100.0,42,0.145,245.67,sequential
40,40,30,1.0,5.0,0.5,100.0,42,0.523,478.92,parallel
...
```

### Colonnes
- **n** : Nombre de villes
- **m** : Nombre de fourmis
- **cycles** : Nombre de cycles d'optimisation
- **alpha** : Paramètre d'influence de la phéromone
- **beta** : Paramètre d'influence de l'heuristique
- **p** : Taux de persistance de la phéromone
- **Q** : Quantité de phéromone déposée
- **seed** : Graine aléatoire (reproductibilité)
- **runtime_sec** : Temps d'exécution en secondes
- **best_len_global** : Meilleure longueur de tour trouvée
- **mode** : Mode d'exécution (sequential/parallel)

## 📈 Visualisation des résultats

Après exécution des benchmarks :

1. Cliquez sur **"📂 Recharger CSV"** pour charger les résultats
2. Naviguez dans les 9 onglets de séries pour voir :
   - 📊 Graphiques temps vs paramètre
   - 🎯 Graphiques qualité vs paramètre
   - 📋 Analyses automatiques (optimums, tendances, etc.)

## ⚡ Performance

### Temps d'exécution estimé
- **Mode séquentiel** : ~10-30 minutes (selon votre machine)
- **Mode parallèle (8 cœurs)** : ~3-8 minutes

### Optimisations
- Le mode parallèle divise le temps par le nombre de cœurs
- Les benchmarks sont exécutés série par série pour un meilleur suivi
- Les résultats sont sauvegardés au fur et à mesure

## 🔧 Configuration par défaut

Tous les benchmarks utilisent :
- **Q** = 100.0 (quantité de phéromone)
- **Seed** = 42 (sauf Série 8 qui varie)
- Génération aléatoire des villes dans [0, 1] × [0, 1]

## ⚠️ Notes importantes

1. **N'interrompez pas** l'exécution en cours (perte de progression)
2. Les résultats sont **ajoutés** au CSV existant (mode append)
3. Pour recommencer à zéro, supprimez `exports/benchmarks.csv`
4. Le terminal affiche la progression détaillée en temps réel

## 📞 Compatibilité

Le format CSV est **compatible avec la version Python** du projet pour permettre des comparaisons croisées.

