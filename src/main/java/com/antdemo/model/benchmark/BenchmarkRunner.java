package com.antdemo.model.benchmark;

import com.antdemo.model.AcoEngine;
import com.antdemo.model.TspModel;
import com.antdemo.model.types.BenchmarkResult;
import com.antdemo.model.types.CycleStats;
import com.antdemo.model.types.RunConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.*;

/**
 * BenchmarkRunner : exécute des benchmarks en séquentiel ou parallèle.
 * Une seule exécution par config pour des benchmarks rapides.
 */
public class BenchmarkRunner {

    // Nombre de répétitions pour chaque configuration (1 seule fois)
    private static final int REPETITIONS = 1;
    // Pas de warm-up pour accélérer les benchmarks
    private static final int WARMUP_RUNS = 0;

    /**
     * Exécute une liste de configurations en séquentiel.
     */
    public static List<BenchmarkResult> runSequential(List<RunConfig> configs) {
        List<BenchmarkResult> results = new ArrayList<>();

        System.out.println("🔬 Benchmark séquentiel : 1 exécution par config");

        for (int i = 0; i < configs.size(); i++) {
            RunConfig config = configs.get(i);
            BenchmarkResult result = runSingleWithRepetitions(config, "sequential");
            results.add(result);
            System.out.printf("  [Sequential %d/%d] n=%d m=%d cycles=%d -> %.3fs, bestLen=%.4f%n",
                    i + 1, configs.size(), config.n(), config.m(), config.cycles(),
                    result.runtimeSec(), result.bestLenGlobal());
        }

        return results;
    }

    /**
     * Exécute une liste de configurations en parallèle.
     */
    public static List<BenchmarkResult> runParallel(List<RunConfig> configs, int maxWorkers) {
        List<BenchmarkResult> results = new ArrayList<>();
        ExecutorService executor = Executors.newFixedThreadPool(maxWorkers);

        System.out.println("🔬 Benchmark parallèle : 1 exécution par config");

        try {
            // Créer les tâches Callable
            List<Callable<BenchmarkResult>> tasks = new ArrayList<>();
            for (RunConfig config : configs) {
                tasks.add(() -> runSingleWithRepetitions(config, "parallel"));
            }

            // Exécuter toutes les tâches et collecter les résultats
            List<Future<BenchmarkResult>> futures = executor.invokeAll(tasks);

            int idx = 1;
            for (Future<BenchmarkResult> future : futures) {
                BenchmarkResult result = future.get();
                results.add(result);
                System.out.printf("  [Parallel %d/%d] n=%d m=%d cycles=%d -> %.3fs, bestLen=%.4f%n",
                        idx++, configs.size(), result.n(), result.m(), result.cycles(),
                        result.runtimeSec(), result.bestLenGlobal());
            }
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Erreur lors de l'exécution parallèle : " + e.getMessage());
            e.printStackTrace();
        } finally {
            executor.shutdown();
        }

        return results;
    }

    /**
     * Exécute un benchmark avec répétitions multiples pour stabilité scientifique.
     * Retourne la médiane des temps d'exécution.
     */
    private static BenchmarkResult runSingleWithRepetitions(RunConfig config, String mode) {
        List<Double> times = new ArrayList<>();
        double bestLenGlobal = Double.POSITIVE_INFINITY;

        // Phase de warm-up (pour stabiliser la JVM)
        for (int w = 0; w < WARMUP_RUNS; w++) {
            runSingleRun(config);
        }

        // Phase de mesure (répétitions)
        for (int r = 0; r < REPETITIONS; r++) {
            long startTime = System.nanoTime();
            double bestLen = runSingleRun(config);
            long endTime = System.nanoTime();

            double runtimeSec = (endTime - startTime) / 1_000_000_000.0;
            times.add(runtimeSec);

            if (bestLen < bestLenGlobal) {
                bestLenGlobal = bestLen;
            }
        }

        // Calculer la médiane des temps (plus robuste que la moyenne)
        double medianTime = calculateMedian(times);

        return new BenchmarkResult(
                config.n(),
                config.m(),
                config.cycles(),
                config.alpha(),
                config.beta(),
                config.p(),
                config.Q(),
                config.seed(),
                medianTime,
                bestLenGlobal,
                mode
        );
    }

    /**
     * Exécute un seul run (utilisé pour warm-up et répétitions).
     *
     * 🔒 ISOLATION GARANTIE :
     * - Nouveau Random(seed) à chaque appel
     * - Nouvelles coordonnées générées
     * - Nouveau AcoEngine créé (pas de réutilisation)
     * - Nouvelles matrices tau et eta initialisées
     *
     * Principe : Chaque exécution part d'un état VIERGE.
     */
    private static double runSingleRun(RunConfig config) {
        // 🔒 Créer le générateur aléatoire avec le seed (NOUVEL objet)
        Random rng = new Random(config.seed());

        // 🔒 Générer les coordonnées (NOUVEAU tableau)
        double[][] coords = TspModel.randomCoords(config.n(), rng);

        // 🔒 Créer le moteur ACO (NOUVELLE instance)
        // Cela initialise de nouvelles matrices tau, eta, dist
        AcoEngine engine = new AcoEngine(
                coords,
                config.alpha(),
                config.beta(),
                config.p(),
                config.Q(),
                config.m(),
                rng
        );

        // Exécuter tous les cycles
        CycleStats lastStats = null;
        for (int i = 0; i < config.cycles(); i++) {
            lastStats = engine.runCycle();
        }

        // 🔒 L'objet engine sera automatiquement garbage collecté après cette méthode
        return (lastStats != null) ? lastStats.bestLenGlobal() : Double.POSITIVE_INFINITY;
    }

    /**
     * Calcule la médiane d'une liste de doubles.
     */
    private static double calculateMedian(List<Double> values) {
        if (values.isEmpty()) return 0.0;

        List<Double> sorted = new ArrayList<>(values);
        sorted.sort(Double::compareTo);

        int size = sorted.size();
        if (size % 2 == 0) {
            return (sorted.get(size / 2 - 1) + sorted.get(size / 2)) / 2.0;
        } else {
            return sorted.get(size / 2);
        }
    }

    /**
     * Exécute un seul benchmark (ancienne méthode, gardée pour compatibilité).
     * @deprecated Utiliser runSingleWithRepetitions pour plus de rigueur scientifique
     */
    @Deprecated
    public static BenchmarkResult runSingle(RunConfig config, String mode) {
        long startTime = System.nanoTime();

        // Créer le générateur aléatoire avec le seed
        Random rng = new Random(config.seed());

        // Générer les coordonnées
        double[][] coords = TspModel.randomCoords(config.n(), rng);

        // Créer le moteur ACO
        AcoEngine engine = new AcoEngine(
                coords,
                config.alpha(),
                config.beta(),
                config.p(),
                config.Q(),
                config.m(),
                rng
        );

        // Exécuter tous les cycles
        CycleStats lastStats = null;
        for (int i = 0; i < config.cycles(); i++) {
            lastStats = engine.runCycle();
        }

        long endTime = System.nanoTime();
        double runtimeSec = (endTime - startTime) / 1_000_000_000.0;

        double bestLenGlobal = (lastStats != null) ? lastStats.bestLenGlobal() : Double.POSITIVE_INFINITY;

        return new BenchmarkResult(
                config.n(),
                config.m(),
                config.cycles(),
                config.alpha(),
                config.beta(),
                config.p(),
                config.Q(),
                config.seed(),
                runtimeSec,
                bestLenGlobal,
                mode
        );
    }
}

