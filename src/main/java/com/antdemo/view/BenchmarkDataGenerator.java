package com.antdemo.view;

import com.antdemo.model.types.BenchmarkResult;
import com.antdemo.model.benchmark.CsvIO;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Générateur de données de test pour les benchmarks.
 * Exécuter cette classe pour créer un CSV avec des données fictives.
 */
public class BenchmarkDataGenerator {

    public static void main(String[] args) {
        List<BenchmarkResult> results = new ArrayList<>();
        Random rand = new Random(42);

        System.out.println("🔧 Génération de données de test pour les benchmarks...");

        // Série 1 : Variation de n
        System.out.println("📊 Série 1 : Variation du nombre de villes");
        for (int n : new int[]{20, 40, 60, 80, 100, 120}) {
            double baseTime = n * n * 0.0001; // Complexité quadratique
            double baseLen = n * 10 + rand.nextDouble() * 50;
            results.add(createResult(n, n, 30, 1.0, 5.0, 0.5, 100.0, 42,
                    baseTime + rand.nextDouble() * 0.5, baseLen, "sequential"));
        }

        // Série 2 : Variation de m
        System.out.println("🐜 Série 2 : Variation du nombre de fourmis");
        for (int m : new int[]{10, 20, 40, 60, 80, 100}) {
            double baseTime = m * 0.01;
            double baseLen = 400 - m * 0.5 + rand.nextDouble() * 20;
            results.add(createResult(40, m, 30, 1.0, 5.0, 0.5, 100.0, 42,
                    baseTime + rand.nextDouble() * 0.1, baseLen, "sequential"));
        }

        // Série 3 : Variation des cycles
        System.out.println("🔄 Série 3 : Variation du nombre de cycles");
        for (int cycles : new int[]{10, 30, 50, 100, 150, 200}) {
            double baseTime = cycles * 0.01;
            double baseLen = 450 - cycles * 0.3 + rand.nextDouble() * 15;
            results.add(createResult(40, 40, cycles, 1.0, 5.0, 0.5, 100.0, 42,
                    baseTime + rand.nextDouble() * 0.2, baseLen, "sequential"));
        }

        // Série 4 : Variation d'alpha
        System.out.println("α Série 4 : Variation d'alpha");
        for (double alpha : new double[]{0.5, 1.0, 1.5, 2.0, 2.5, 3.0}) {
            double baseLen = 400 + Math.abs(alpha - 1.5) * 30 + rand.nextDouble() * 20;
            results.add(createResult(40, 40, 30, alpha, 5.0, 0.5, 100.0, 42,
                    1.5 + rand.nextDouble() * 0.3, baseLen, "sequential"));
        }

        // Série 5 : Variation de beta
        System.out.println("β Série 5 : Variation de beta");
        for (double beta : new double[]{1.0, 3.0, 5.0, 7.0, 10.0, 12.0}) {
            double baseLen = 400 + Math.abs(beta - 5.0) * 10 + rand.nextDouble() * 20;
            results.add(createResult(40, 40, 30, 1.0, beta, 0.5, 100.0, 42,
                    1.5 + rand.nextDouble() * 0.3, baseLen, "sequential"));
        }

        // Série 6 : Variation de p
        System.out.println("💧 Série 6 : Variation de la persistance");
        for (double p : new double[]{0.2, 0.4, 0.5, 0.6, 0.8, 0.9}) {
            double baseLen = 400 + Math.abs(p - 0.5) * 40 + rand.nextDouble() * 20;
            results.add(createResult(40, 40, 30, 1.0, 5.0, p, 100.0, 42,
                    1.5 + rand.nextDouble() * 0.3, baseLen, "sequential"));
        }

        // Série 7 : Variation du ratio m/n
        System.out.println("⚖️ Série 7 : Variation du ratio m/n");
        int n7 = 100;
        for (double ratio : new double[]{0.25, 0.5, 1.0, 1.5, 2.0, 3.0}) {
            int m7 = (int) Math.round(ratio * n7);
            double baseTime = m7 * 0.005;
            double baseLen = 1000 - ratio * 50 + rand.nextDouble() * 30;
            results.add(createResult(n7, m7, 50, 1.0, 5.0, 0.5, 100.0, 42,
                    baseTime + rand.nextDouble() * 0.5, baseLen, "sequential"));
        }

        // Série 8 : Reproductibilité (même config, seeds différentes)
        System.out.println("🎲 Série 8 : Reproductibilité");
        for (int n : new int[]{20, 40, 60}) {
            double baseLen = n * 10;
            for (long seed : new long[]{42, 123, 456, 789, 1011}) {
                double variance = (rand.nextDouble() - 0.5) * 40;
                results.add(createResult(n, n, 30, 1.0, 5.0, 0.5, 100.0, seed,
                        n * n * 0.0001 + rand.nextDouble() * 0.3, baseLen + variance, "sequential"));
            }
        }

        // Série 9 : Configs extrêmes
        System.out.println("🔥 Série 9 : Configurations extrêmes");
        results.add(createResult(200, 200, 100, 1.0, 5.0, 0.5, 100.0, 42,
                450.0 + rand.nextDouble() * 50, 2000, "sequential"));
        results.add(createResult(150, 300, 50, 2.0, 10.0, 0.8, 100.0, 42,
                850.0 + rand.nextDouble() * 100, 1800, "sequential"));
        results.add(createResult(100, 500, 200, 0.5, 3.0, 0.3, 100.0, 42,
                1200.0 + rand.nextDouble() * 200, 1500, "sequential"));
        results.add(createResult(180, 180, 150, 1.5, 7.0, 0.6, 100.0, 42,
                600.0 + rand.nextDouble() * 80, 1900, "parallel"));

        // Sauvegarder
        try {
            CsvIO.save(results, Paths.get("exports/benchmarks.csv"));
            System.out.println("✅ " + results.size() + " résultats générés et sauvegardés dans exports/benchmarks.csv");
            System.out.println("🚀 Vous pouvez maintenant lancer l'application et voir les graphiques !");
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la sauvegarde : " + e.getMessage());
        }
    }

    private static BenchmarkResult createResult(int n, int m, int cycles,
                                                 double alpha, double beta, double p, double Q, long seed,
                                                 double runtimeSec, double bestLen, String mode) {
        return new BenchmarkResult(n, m, cycles, alpha, beta, p, Q, seed,
                runtimeSec, bestLen, mode);
    }
}

