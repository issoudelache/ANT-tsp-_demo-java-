# Ant Colony Optimization - TSP Solver (Java)

Application de résolution du problème du voyageur de commerce (TSP) utilisant l'algorithme d'optimisation par colonies de fourmis (ACO).

## Prérequis

- Java 21 ou supérieur
- Gradle 8.x (inclus via Gradle Wrapper)

## Structure du Projet

```
src/main/java/com/antdemo/
├── model/              # Modèle (algorithme ACO)
│   ├── TspModel.java
│   ├── Ant.java
│   ├── AcoEngine.java
│   ├── BaselineNearestNeighbor.java
│   ├── types/
│   └── benchmark/
├── controller/         # Contrôleurs
│   ├── UiController.java
│   └── CliController.java
└── view/              # Interface JavaFX
    ├── App.java
    ├── AnimatedSimulationView.java
    └── BenchmarksView.java
```

## Compilation

```bash
# Windows
gradlew.bat build

# Linux/Mac
./gradlew build
```

## Exécution

### Mode Interface Graphique (JavaFX)

```bash
# Windows
gradlew.bat run

# Linux/Mac
./gradlew run
```

Ou depuis IntelliJ IDEA :
1. Ouvrez le projet
2. Cliquez sur la flèche verte à côté de la classe `App.java`
3. Ou utilisez le menu : Run > Run 'App.main()'

**Note importante pour IntelliJ :** Si vous obtenez l'erreur "JavaFX runtime components are missing" :
1. Fermez complètement IntelliJ
2. Supprimez le dossier `.idea` et le fichier `.iml`
3. Rouvrez le projet et laissez Gradle le reconfigurer
4. Ou utilisez : File > Invalidate Caches > Invalidate and Restart

### Mode Ligne de Commande (CLI)

#### Simulation simple
```bash
# Windows
gradlew.bat runCli -PcliArgs="simulate --n 30 --m 30 --cycles 20 --seed 42"

# Linux/Mac
./gradlew runCli -PcliArgs="simulate --n 30 --m 30 --cycles 20 --seed 42"
```

Paramètres :
- `--n` : Nombre de villes
- `--m` : Nombre de fourmis
- `--cycles` : Nombre de cycles ACO
- `--alpha` : Poids des phéromones (défaut: 1.0)
- `--beta` : Poids de la visibilité (défaut: 2.0)
- `--p` : Taux de persistance des phéromones (défaut: 0.5)
- `--Q` : Quantité de phéromones déposées (défaut: 100.0)
- `--seed` : Graine aléatoire pour reproductibilité

#### Benchmarks
```bash
# Séquentiel
gradlew.bat runCli -PcliArgs="bench"

# Parallèle
gradlew.bat runCli -PcliArgs="bench --parallel --maxWorkers 8"
```

Les résultats sont sauvegardés dans `exports/benchmarks.csv`.

## Tests

```bash
# Windows
gradlew.bat test

# Linux/Mac
./gradlew test
```

Les tests couvrent :
- Calcul des distances (symétrie, diagonale nulle)
- Génération de tours valides
- Mise à jour des phéromones
- Algorithme nearest neighbor baseline

## Fonctionnalités

### Interface Graphique

#### Onglet "Simulation ACO"
- Configuration des paramètres (n, m, cycles, α, β, ρ, Q, seed)
- Visualisation animée des fourmis et des phéromones
- Affichage du meilleur tour trouvé
- Graphique de convergence (meilleure longueur / longueur moyenne)
- Contrôles : Initialiser, 1 cycle animé, Exécuter N cycles, Pause
- Slider de vitesse d'animation

#### Onglet "Benchmarks"
- Chargement des résultats depuis `exports/benchmarks.csv`
- Lancement de benchmarks (séquentiel/parallèle)
- Tableau des résultats
- Graphique de comparaison des temps d'exécution

### Algorithme ACO

L'implémentation suit la variante **Ant-Cycle** :
1. Initialisation des phéromones à 1.0
2. Pour chaque cycle :
   - Chaque fourmi construit une tournée probabiliste
   - Évaporation : `τ *= ρ`
   - Dépôt : `Δτ = Q / L` sur les arêtes du tour
   - Mise à jour du meilleur tour global
3. Retourne les statistiques du cycle

### Export de Données

Les benchmarks génèrent un fichier CSV avec les colonnes :
- Configuration (n, m, cycles, α, β, ρ, Q, seed)
- Temps d'exécution (secondes)
- Meilleure longueur trouvée
- Mode (séquentiel/parallèle)

## Dépendances

- **JavaFX 21** : Interface graphique
- **Picocli 4.7.5** : Parsing des arguments CLI
- **JUnit 5** : Tests unitaires
- **SLF4J 2.0.9** : Logging

## Troubleshooting

### "JavaFX runtime components are missing"

**Solution 1 - IntelliJ IDEA :**
```
File > Invalidate Caches > Invalidate and Restart
```

**Solution 2 - Gradle :**
```bash
# Forcer le rafraîchissement
gradlew.bat --refresh-dependencies build
```

**Solution 3 - Configuration manuelle IntelliJ :**
1. File > Project Structure > Libraries
2. Vérifier que JavaFX est présent
3. Run > Edit Configurations
4. Ajouter VM options : `--module-path "chemin/vers/javafx-sdk/lib" --add-modules javafx.controls,javafx.graphics`

### "Unable to delete directory build/"

IntelliJ a verrouillé des fichiers. Solution :
1. Fermez complètement IntelliJ
2. Supprimez manuellement le dossier `build/`
3. Rouvrez IntelliJ

### Tests ne passent pas

Vérifiez que vous utilisez Java 21 :
```bash
java -version
```

## Architecture MVC

- **Model** : `AcoEngine`, `Ant`, `TspModel` - Logique métier
- **View** : `App`, `AnimatedSimulationView`, `BenchmarksView` - Interface JavaFX
- **Controller** : `UiController`, `CliController` - Coordination

## Performances

Le mode parallèle utilise `ExecutorService` avec un pool de threads pour exécuter plusieurs configurations de benchmarks simultanément. Sur une machine multi-cœurs, cela accélère significativement les benchmarks.

## Licence

Projet universitaire - L3 Informatique

