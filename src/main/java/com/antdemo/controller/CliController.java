package com.antdemo.controller;

import com.antdemo.model.AcoEngine;
import com.antdemo.model.TspModel;
import com.antdemo.model.benchmark.BenchmarkRunner;
import com.antdemo.model.benchmark.CsvIO;
import com.antdemo.model.types.BenchmarkResult;
import com.antdemo.model.types.CycleStats;
import com.antdemo.model.types.RunConfig;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;

/**
 * CliController : contrôleur CLI avec Picocli.
 */
@Command(name = "antdemo", mixinStandardHelpOptions = true, version = "1.0",
        description = "ACO TSP Solver - Mode CLI")
public class CliController implements Callable<Integer> {

    @Command(name = "simulate", description = "Exécute une simulation ACO")
    static class SimulateCommand implements Callable<Integer> {
        @Option(names = "--n", description = "Nombre de villes", defaultValue = "30")
        int n;

        @Option(names = "--m", description = "Nombre de fourmis", defaultValue = "30")
        int m;

        @Option(names = "--cycles", description = "Nombre de cycles", defaultValue = "20")
        int cycles;

        @Option(names = "--alpha", description = "Exposant phéromone", defaultValue = "1.0")
        double alpha;

        @Option(names = "--beta", description = "Exposant visibilité", defaultValue = "2.0")
        double beta;

        @Option(names = "--p", description = "Persistance", defaultValue = "0.5")
        double p;

        @Option(names = "--Q", description = "Constante de dépôt", defaultValue = "100.0")
        double Q;

        @Option(names = "--seed", description = "Seed aléatoire", defaultValue = "42")
        long seed;

        @Option(names = "--export", description = "Exporter vers CSV", defaultValue = "false")
        boolean export;

        @Override
        public Integer call() {
            System.out.println("=== Simulation ACO ===");
            System.out.printf("Paramètres : n=%d, m=%d, cycles=%d, alpha=%.2f, beta=%.2f, p=%.2f, Q=%.2f, seed=%d%n",
                    n, m, cycles, alpha, beta, p, Q, seed);
            System.out.println();

            Random rng = new Random(seed);
            double[][] coords = TspModel.randomCoords(n, rng);

            AcoEngine engine = new AcoEngine(coords, alpha, beta, p, Q, m, rng);

            System.out.println("Cycle | BestLenCycle | MeanLenCycle | BestLenGlobal");
            System.out.println("------|--------------|--------------|---------------");

            for (int i = 0; i < cycles; i++) {
                CycleStats stats = engine.runCycle();
                System.out.printf("%5d | %12.4f | %12.4f | %13.4f%n",
                        stats.cycle(), stats.bestLenCycle(), stats.meanLenCycle(), stats.bestLenGlobal());
            }

            System.out.println();
            System.out.printf("Meilleure longueur globale : %.4f%n", engine.getBestLenGlobal());

            if (export) {
                System.out.println("\nExport des résultats vers exports/simulation.csv...");
                try {
                    Path exportPath = Paths.get("exports", "simulation.csv");
                    BenchmarkResult result = new BenchmarkResult(
                            n, m, cycles, alpha, beta, p, Q, seed, 0.0, engine.getBestLenGlobal(), "simulate"
                    );
                    CsvIO.save(List.of(result), exportPath);
                    System.out.println("Export réussi !");
                } catch (Exception e) {
                    System.err.println("Erreur lors de l'export : " + e.getMessage());
                }
            }

            return 0;
        }
    }

    @Command(name = "bench", description = "Lance des benchmarks")
    static class BenchCommand implements Callable<Integer> {
        @Option(names = "--parallel", description = "Exécution parallèle", defaultValue = "false")
        boolean parallel;

        @Option(names = "--maxWorkers", description = "Nombre de workers", defaultValue = "-1")
        int maxWorkers;

        @Override
        public Integer call() {
            if (maxWorkers <= 0) {
                maxWorkers = Runtime.getRuntime().availableProcessors();
            }

            System.out.println("=== Benchmarks ACO ===");
            System.out.printf("Mode : %s%n", parallel ? "Parallèle (" + maxWorkers + " workers)" : "Séquentiel");
            System.out.println();

            // Créer des configurations de benchmark par défaut
            List<RunConfig> configs = createDefaultBenchmarkConfigs();

            System.out.printf("Exécution de %d configurations...%n", configs.size());
            System.out.println();

            List<BenchmarkResult> results;
            long startTime = System.currentTimeMillis();

            if (parallel) {
                results = BenchmarkRunner.runParallel(configs, maxWorkers);
            } else {
                results = BenchmarkRunner.runSequential(configs);
            }

            long endTime = System.currentTimeMillis();
            double totalTime = (endTime - startTime) / 1000.0;

            System.out.println();
            System.out.printf("Benchmarks terminés en %.2f secondes%n", totalTime);

            // Sauvegarder les résultats
            try {
                Path exportPath = Paths.get("exports", "benchmarks.csv");
                CsvIO.save(results, exportPath);
                System.out.printf("Résultats sauvegardés dans %s%n", exportPath);
            } catch (Exception e) {
                System.err.println("Erreur lors de la sauvegarde : " + e.getMessage());
            }

            return 0;
        }

        private List<RunConfig> createDefaultBenchmarkConfigs() {
            List<RunConfig> configs = new ArrayList<>();

            // Variations sur m (nombre de fourmis)
            int[] mValues = {10, 20, 30, 50};

            for (int m : mValues) {
                configs.add(new RunConfig(30, m, 50, 1.0, 2.0, 0.5, 100.0, 42L));
            }

            return configs;
        }
    }

    @Override
    public Integer call() {
        System.out.println("Utilisez 'simulate' ou 'bench' comme sous-commande.");
        System.out.println("Exemple : simulate --n 30 --m 30 --cycles 20 --seed 42");
        System.out.println("Exemple : bench --parallel --maxWorkers 8");
        return 0;
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new CliController())
                .addSubcommand("simulate", new SimulateCommand())
                .addSubcommand("bench", new BenchCommand())
                .execute(args);
        System.exit(exitCode);
    }
}

