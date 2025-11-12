package com.antdemo.benchmark;

import com.antdemo.model.benchmark.BenchmarkRunner;
import com.antdemo.model.benchmark.ScientificBenchmarkSuite;
import com.antdemo.model.types.BenchmarkResult;
import com.antdemo.model.types.RunConfig;
import com.antdemo.model.types.ScientificBenchmarkResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Lanceur pour exécuter uniquement la Série 1 (Villes) et l'ajouter au CSV.
 */
public class RunSerie1Only {

    public static void main(String[] args) {
        System.out.println("=".repeat(80));
        System.out.println("🏙️  LANCEMENT SÉRIE 1 UNIQUEMENT : Impact du nombre de villes");
        System.out.println("=".repeat(80));

        // Détecter le nombre de cœurs
        int maxWorkers = Runtime.getRuntime().availableProcessors();
        boolean parallel = maxWorkers > 1;

        System.out.println("💻 Machine : " + maxWorkers + " cœurs CPU");
        System.out.println("⚡ Mode : " + (parallel ? "PARALLÈLE" : "SÉQUENTIEL"));
        System.out.println();

        long startTime = System.nanoTime();

        // Construire les configs de la série 1
        List<RunConfig> configs = ScientificBenchmarkSuite.buildSerieNVilles(true, 50);

        System.out.println("📋 " + configs.size() + " configurations à exécuter\n");

        // Exécuter
        List<BenchmarkResult> benchResults = parallel
                ? BenchmarkRunner.runParallel(configs, maxWorkers)
                : BenchmarkRunner.runSequential(configs);

        // Convertir en ScientificBenchmarkResult
        List<ScientificBenchmarkResult> results = new ArrayList<>();
        for (int i = 0; i < benchResults.size(); i++) {
            BenchmarkResult br = benchResults.get(i);
            RunConfig cfg = configs.get(i);
            double varValue = cfg.n();
            String controlMode = "fixed_m";
            results.add(new ScientificBenchmarkResult(
                    br, "N_VILLES", "n", varValue, controlMode
            ));
        }

        long endTime = System.nanoTime();
        double elapsed = (endTime - startTime) / 1_000_000_000.0;

        System.out.println();
        System.out.println("=".repeat(80));
        System.out.printf("✅ SÉRIE 1 TERMINÉE : %d résultats en %.2f secondes (%.2f minutes)\n",
                results.size(), elapsed, elapsed / 60.0);
        System.out.println("=".repeat(80));

        // Sauvegarder dans le CSV
        try {
            saveToCsv(results);
            System.out.println("💾 Résultats sauvegardés dans exports/benchmarks_scientific_suite.csv");
            System.out.println();
            System.out.println("👉 Rechargez le CSV dans l'application pour voir les nouveaux graphiques !");
        } catch (IOException e) {
            System.err.println("❌ Erreur lors de la sauvegarde : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void saveToCsv(List<ScientificBenchmarkResult> results) throws IOException {
        Path path = Paths.get("exports", "benchmarks_scientific_suite.csv");

        // Créer le dossier si nécessaire
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }

        List<String> existingLines = new ArrayList<>();

        // Lire les lignes existantes (sauf celles de N_VILLES)
        if (Files.exists(path)) {
            existingLines = Files.readAllLines(path);
            // Garder l'en-tête
            if (!existingLines.isEmpty()) {
                String header = existingLines.get(0);
                existingLines.clear();
                existingLines.add(header);

                // Lire le fichier et garder tout sauf N_VILLES
                List<String> allLines = Files.readAllLines(path);
                for (int i = 1; i < allLines.size(); i++) {
                    String line = allLines.get(i);
                    if (!line.contains("N_VILLES")) {
                        existingLines.add(line);
                    }
                }
            }
        } else {
            // Nouveau fichier : ajouter l'en-tête
            existingLines.add(ScientificBenchmarkResult.csvHeader());
        }

        // Ajouter les nouveaux résultats
        for (ScientificBenchmarkResult result : results) {
            existingLines.add(result.toCsvRow());
        }

        // Écraser le fichier
        Files.write(path, existingLines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }
}

