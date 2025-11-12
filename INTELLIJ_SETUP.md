# Configuration IntelliJ IDEA pour JavaFX

## Problème : "JavaFX runtime components are missing"

### Solution 1 : Invalidate Caches (Recommandée)

1. **Fermez tous les fichiers ouverts**
2. Dans IntelliJ : `File` > `Invalidate Caches...`
3. Cochez toutes les options :
   - ☑ Clear file system cache and Local History
   - ☑ Clear VCS Log caches and indexes
   - ☑ Clear downloaded shared indexes
4. Cliquez sur `Invalidate and Restart`
5. Attendez que l'indexation se termine
6. Réessayez de lancer l'application

### Solution 2 : Reconfiguration Gradle

1. **Fermez IntelliJ complètement**
2. Supprimez les fichiers suivants :
   - `.idea/` (dossier)
   - `*.iml` (tous les fichiers .iml)
   - `build/` (dossier)
3. Ouvrez une invite de commande dans le dossier du projet
4. Exécutez :
   ```
   gradlew.bat clean
   gradlew.bat build
   ```
5. Rouvrez IntelliJ et importez le projet comme projet Gradle

### Solution 3 : Configuration manuelle de JavaFX

Si les solutions précédentes ne fonctionnent pas :

1. **Vérifier le SDK du projet**
   - `File` > `Project Structure` (Ctrl+Alt+Shift+S)
   - `Project` > Vérifier que le SDK est Java 21
   - Si non, cliquez sur `Edit` et sélectionnez Java 21

2. **Vérifier la configuration Gradle**
   - `File` > `Settings` (Ctrl+Alt+S)
   - `Build, Execution, Deployment` > `Build Tools` > `Gradle`
   - `Gradle JVM` : Sélectionnez "Project SDK" ou Java 21
   - Cliquez sur `OK` et reconstruisez le projet

3. **Configurer la VM pour l'exécution**
   - `Run` > `Edit Configurations...`
   - Sélectionnez la configuration `App`
   - Dans `VM options`, ajoutez :
     ```
     --module-path "C:\Users\elias\.gradle\caches\modules-2\files-2.1\org.openjfx" --add-modules javafx.controls,javafx.graphics,javafx.fxml
     ```
   - Ajustez le chemin selon votre installation

### Solution 4 : Utiliser les scripts batch

Au lieu de lancer depuis IntelliJ, utilisez les scripts :

```batch
REM Lancer l'interface graphique
run-app.bat

REM Lancer le mode CLI (simulation)
run-cli.bat simulate --n 30 --m 30 --cycles 20 --seed 42

REM Lancer les benchmarks
run-cli.bat bench --parallel
```

### Solution 5 : Ligne de commande directe

```batch
REM Compiler
gradlew.bat build

REM Lancer l'application JavaFX
gradlew.bat run

REM Si problème de verrouillage des fichiers
gradlew.bat --stop
gradlew.bat run
```

## Vérifications supplémentaires

### Vérifier Java
```batch
java -version
```
Doit afficher Java 21.

### Vérifier Gradle
```batch
gradlew.bat --version
```

### Forcer le rafraîchissement des dépendances
```batch
gradlew.bat --refresh-dependencies build
```

### En cas de fichiers verrouillés
1. Fermez IntelliJ
2. Ouvrez le Gestionnaire des tâches (Ctrl+Shift+Esc)
3. Recherchez les processus Java et terminez-les
4. Supprimez manuellement le dossier `build\`
5. Rouvrez IntelliJ

## Configuration recommandée pour IntelliJ IDEA

### Désactiver la compilation automatique (si problèmes)
1. `File` > `Settings` > `Build, Execution, Deployment` > `Compiler`
2. Décochez `Build project automatically`

### Utiliser le runner Gradle au lieu du runner IntelliJ
1. `File` > `Settings` > `Build, Execution, Deployment` > `Build Tools` > `Gradle`
2. `Build and run using`: Sélectionnez `Gradle (Default)`
3. `Run tests using`: Sélectionnez `Gradle (Default)`

### Augmenter la mémoire heap d'IntelliJ (si lent)
1. `Help` > `Change Memory Settings`
2. Augmentez à 2048 Mo ou plus

## Dépannage avancé

### Si JavaFX n'est pas téléchargé
```batch
REM Forcer le téléchargement
gradlew.bat --refresh-dependencies clean build
```

### Vérifier les dépendances JavaFX
```batch
gradlew.bat dependencies | findstr javafx
```

Vous devriez voir :
- javafx-controls-21-win.jar
- javafx-graphics-21-win.jar
- javafx-fxml-21-win.jar

### Si tout échoue : Installation manuelle de JavaFX

1. Téléchargez JavaFX SDK 21 depuis https://gluonhq.com/products/javafx/
2. Extrayez dans `C:\javafx-sdk-21`
3. Dans IntelliJ :
   - `File` > `Project Structure` > `Libraries`
   - Cliquez sur `+` > `Java`
   - Sélectionnez `C:\javafx-sdk-21\lib`
4. Dans `Run` > `Edit Configurations` > `VM options` :
   ```
   --module-path "C:\javafx-sdk-21\lib" --add-modules javafx.controls,javafx.graphics,javafx.fxml
   ```

## Contact / Support

Si les problèmes persistent :
1. Vérifiez le README.md pour les commandes de base
2. Consultez la documentation JavaFX : https://openjfx.io/
3. Vérifiez les logs Gradle : `gradlew.bat run --stacktrace`

