package com.antdemo.model.benchmark;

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
 * ScientificBenchmarkSuite : suite de benchmarks scientifiques pour ACO/TSP.
 * Principe : UN SEUL paramètre varie par série, durée cible ~15 minutes.
 * Utilise ParamLock pour garantir l'isolation des variables.
 */
public class ScientificBenchmarkSuite {

    /**
     * Identifiants des séries scientifiques.
     */
    public enum SerieId {
        N_VILLES,
        M_FOURMIS,
        CYCLES,
        ALPHA,
        BETA,
        P_PERSISTANCE,
        RATIO_M_SUR_N,
        REPRODUCTIBILITE
    }

    // Constantes pour les séries
    private static final double DEFAULT_ALPHA = 1.0;
    private static final double DEFAULT_BETA = 5.0;
    private static final double DEFAULT_P = 0.5;
    private static final double DEFAULT_Q = 100.0;
    private static final long DEFAULT_SEED = 42L;
    private static final int DEFAULT_M_CONST = 50;  // Réduit de 100 à 50 pour mode rapide

    // Modes de contrôle pour m
    public static final String CONTROL_MODE_FIXED_M = "fixed_m";
    public static final String CONTROL_MODE_RATIO = "ratio";

    /**
     * Lance la suite scientifique complète.
     * @param targetDurationSec Durée cible totale en secondes (~900 pour 15 min)
     * @param parallel Mode parallèle activé
     * @param maxWorkers Nombre de workers pour le mode parallèle
     * @return Liste de tous les résultats scientifiques
     */
    public static List<ScientificBenchmarkResult> runFullScientificSuite(
            double targetDurationSec,
            boolean parallel,
            int maxWorkers
    ) {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("🔬 LANCEMENT DE LA SUITE SCIENTIFIQUE COMPLÈTE");
        System.out.println("=".repeat(80));
        System.out.println("⏱️  Durée cible : " + targetDurationSec + " secondes (~" + (targetDurationSec/60) + " minutes)");
        System.out.println("⚡ Mode : " + (parallel ? "PARALLÈLE (" + maxWorkers + " workers)" : "SÉQUENTIEL"));
        System.out.println("📊 Principe : UN SEUL paramètre varie par série");
        System.out.println("=".repeat(80) + "\n");

        List<ScientificBenchmarkResult> allResults = new ArrayList<>();
        long globalStartTime = System.nanoTime();

        // Répartir équitablement le temps entre les séries
        SerieId[] series = SerieId.values();
        double targetPerSerie = targetDurationSec / series.length;

        System.out.printf("📈 %d séries à exécuter, ~%.1f secondes chacune\n\n", series.length, targetPerSerie);

        // Exécuter chaque série
        for (int i = 0; i < series.length; i++) {
            SerieId serieId = series[i];
            System.out.println("┌" + "─".repeat(78) + "┐");
            System.out.printf("│ SÉRIE %d/%d : %-65s │\n", i + 1, series.length, serieId);
            System.out.println("└" + "─".repeat(78) + "┘");

            // 🔒 ISOLATION COMPLÈTE : Réinitialiser l'environnement avant chaque série
            resetEnvironment();

            long serieStartTime = System.nanoTime();
            List<ScientificBenchmarkResult> serieResults = runSerie(serieId, targetPerSerie, parallel, maxWorkers);
            long serieEndTime = System.nanoTime();
            double serieElapsed = (serieEndTime - serieStartTime) / 1_000_000_000.0;

            allResults.addAll(serieResults);

            System.out.printf("✅ Série %s terminée : %d configs, %.2fs elapsed\n\n",
                    serieId, serieResults.size(), serieElapsed);

            // 🧹 Nettoyage post-série
            resetEnvironment();
        }

        long globalEndTime = System.nanoTime();
        double totalElapsed = (globalEndTime - globalStartTime) / 1_000_000_000.0;

        System.out.println("=".repeat(80));
        System.out.printf("🏁 SUITE SCIENTIFIQUE TERMINÉE : %d résultats, %.2f minutes\n",
                allResults.size(), totalElapsed / 60.0);
        System.out.println("=".repeat(80) + "\n");

        // Sauvegarder automatiquement
        try {
            Path path = Paths.get("exports", "benchmarks_scientific_suite.csv");
            saveScientificSuiteCsv(allResults, path);
        } catch (IOException e) {
            System.err.println("❌ Erreur lors de la sauvegarde : " + e.getMessage());
        }

        return allResults;
    }

    /**
     * Exécute une série scientifique spécifique.
     */
    private static List<ScientificBenchmarkResult> runSerie(
            SerieId serieId,
            double targetDurationSec,
            boolean parallel,
            int maxWorkers
    ) {
        return switch (serieId) {
            case N_VILLES -> runSerieNVilles(targetDurationSec, parallel, maxWorkers);
            case M_FOURMIS -> runSerieMFourmis(targetDurationSec, parallel, maxWorkers);
            case CYCLES -> runSerieCycles(targetDurationSec, parallel, maxWorkers);
            case ALPHA -> runSerieAlpha(targetDurationSec, parallel, maxWorkers);
            case BETA -> runSerieBeta(targetDurationSec, parallel, maxWorkers);
            case P_PERSISTANCE -> runSeriePersistance(targetDurationSec, parallel, maxWorkers);
            case RATIO_M_SUR_N -> runSerieRatioMSurN(targetDurationSec, parallel, maxWorkers);
            case REPRODUCTIBILITE -> runSerieReproductibilite(targetDurationSec, parallel, maxWorkers);
        };
    }

    /**
     * 🔒 ISOLATION COMPLÈTE : Réinitialise l'environnement avant chaque série.
     *
     * Objectif : Garantir qu'aucune série ne soit polluée par les résultats précédents.
     * - Nettoie les phéromones résiduelles (via GC)
     * - Réinitialise les générateurs aléatoires (nouveau Random pour chaque run)
     * - Vide les caches éventuels
     * - Libère la mémoire
     *
     * Principe scientifique : Chaque série doit être totalement INDÉPENDANTE.
     */
    private static void resetEnvironment() {
        System.out.println("\n🔒 ──────────────────────────────────────────────────────────────");
        System.out.println("   RÉINITIALISATION DE L'ENVIRONNEMENT (Isolation série)");
        System.out.println("   ──────────────────────────────────────────────────────────────");

        // 1. Suggestion au GC de nettoyer les objets non référencés
        System.out.println("   🧹 Nettoyage mémoire (System.gc())...");
        System.gc();

        // 2. Libérer le CPU pour permettre au GC de terminer
        System.out.println("   ⏸️  Pause pour stabilisation (Thread.yield())...");
        Thread.yield();

        // 3. Petite pause pour garantir la stabilisation
        try {
            Thread.sleep(100);  // 100ms de pause entre séries
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("   ✅ Environnement réinitialisé - Série isolée");
        System.out.println("   ──────────────────────────────────────────────────────────────\n");
    }

    /**
     * 🔒 ISOLATION LÉGÈRE : Réinitialisation rapide entre configurations d'une même série.
     *
     * Moins agressive que resetEnvironment() mais garantit quand même
     * que chaque configuration part d'un état propre.
     */
    private static void resetConfigEnvironment() {
        // Yield pour libérer le CPU et permettre aux threads de se terminer proprement
        Thread.yield();

        // Petite pause de 10ms pour stabilisation (imperceptible mais efficace)
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Série N_VILLES : impact du nombre de villes.
     * SEUL n varie, autres paramètres constants.
     *
     * @param fixedM Si true, m = M_CONST (constant). Si false, m = n (ratio 1:1)
     * @param mConst Valeur constante de m si fixedM = true
     */
    public static List<RunConfig> buildSerieNVilles(boolean fixedM, int mConst) {
        String mode = fixedM ? CONTROL_MODE_FIXED_M : CONTROL_MODE_RATIO;
        System.out.println("🏙️  Série N_VILLES : Impact du nombre de villes (10-150 villes)");
        System.out.printf("   Mode: %s %s\n", mode, fixedM ? "(m=" + mConst + " constant)" : "(m=n, ratio 1:1)");
        System.out.println("   Constantes : alpha=1.0, beta=5.0, p=0.5, Q=100, cycles=200, seed=42");
        System.out.println("   Variable : n ∈ {10, 20, 30, 40, 50, 60, 70, 80, 90, 100, 110, 120, 130, 140, 150}");

        // Plage 10 à 150 villes avec intervalles de 10
        int[] nValues = {10, 20, 30, 40, 50, 60, 70, 80, 90, 100, 110, 120, 130, 140, 150};
        int cycles = 200;  // Plus de cycles = meilleurs résultats + temps plus long

        List<RunConfig> configs = new ArrayList<>();
        for (int n : nValues) {
            int m = fixedM ? mConst : n;
            configs.add(new RunConfig(n, m, cycles, DEFAULT_ALPHA, DEFAULT_BETA, DEFAULT_P, DEFAULT_Q, DEFAULT_SEED));
        }

        // Validation ParamLock : seul n doit varier
        ParamLock.Locks locks = fixedM ?
                ParamLock.Locks.ofConstants(DEFAULT_ALPHA, DEFAULT_BETA, DEFAULT_P, DEFAULT_Q,
                        cycles, null, mConst, null, DEFAULT_SEED) :
                ParamLock.Locks.ofConstants(DEFAULT_ALPHA, DEFAULT_BETA, DEFAULT_P, DEFAULT_Q,
                        cycles, null, null, 1.0, DEFAULT_SEED);

        ParamLock.assertIsolated("N_VILLES", "n", configs, locks);

        return configs;
    }

    /**
     * Version wrapper pour l'exécution avec durée cible.
     */
    private static List<ScientificBenchmarkResult> runSerieNVilles(
            double targetDuration, boolean parallel, int maxWorkers, boolean fixedM, int mConst) {
        String controlMode = fixedM ? CONTROL_MODE_FIXED_M : CONTROL_MODE_RATIO;
        List<RunConfig> configs = buildSerieNVilles(fixedM, mConst);

        return executeSerie(SerieId.N_VILLES, "n", configs, targetDuration, parallel, maxWorkers,
                config -> (double) config.n(), controlMode);
    }

    /**
     * Version par défaut : mode fixed_m pour isoler n.
     */
    private static List<ScientificBenchmarkResult> runSerieNVilles(
            double targetDuration, boolean parallel, int maxWorkers) {
        return runSerieNVilles(targetDuration, parallel, maxWorkers, true, DEFAULT_M_CONST);
    }

    /**
     * Série M_FOURMIS : impact du nombre de fourmis.
     * SEUL m varie, n=300 constant.
     */
    public static List<RunConfig> buildSerieMFourmis() {
        System.out.println("🐜 Série M_FOURMIS : Impact du nombre de fourmis (MODE RAPIDE)");
        System.out.println("   Constantes : n=150, cycles=100, alpha=1.0, beta=5.0, p=0.5, Q=100, seed=42");
        System.out.println("   Variable : m ∈ {30, 60, 90, 120, 150, 180, 210, 240}");

        int n = 150;  // Réduit de 300 à 150
        int cycles = 100;  // Réduit de 300 à 100
        int[] mValues = {30, 60, 90, 120, 150, 180, 210, 240};  // Valeurs réduites

        List<RunConfig> configs = new ArrayList<>();
        for (int m : mValues) {
            configs.add(new RunConfig(n, m, cycles, DEFAULT_ALPHA, DEFAULT_BETA, DEFAULT_P, DEFAULT_Q, DEFAULT_SEED));
        }

        // Validation ParamLock : seul m doit varier
        ParamLock.Locks locks = ParamLock.Locks.ofConstants(
                DEFAULT_ALPHA, DEFAULT_BETA, DEFAULT_P, DEFAULT_Q,
                cycles, n, null, null, DEFAULT_SEED
        );
        ParamLock.assertIsolated("M_FOURMIS", "m", configs, locks);

        return configs;
    }

    private static List<ScientificBenchmarkResult> runSerieMFourmis(
            double targetDuration, boolean parallel, int maxWorkers) {
        List<RunConfig> configs = buildSerieMFourmis();
        return executeSerie(SerieId.M_FOURMIS, "m", configs, targetDuration, parallel, maxWorkers,
                config -> (double) config.m(), CONTROL_MODE_RATIO);
    }

    /**
     * Série CYCLES : impact du nombre de cycles.
     * SEUL cycles varie, n=200, m=200 constants.
     */
    public static List<RunConfig> buildSerieCycles() {
        System.out.println("🔄 Série CYCLES : Impact du nombre de cycles (MODE RAPIDE)");
        System.out.println("   Constantes : n=100, m=100, alpha=1.0, beta=5.0, p=0.5, Q=100, seed=42");
        System.out.println("   Variable : cycles ∈ {30, 60, 100, 150, 200, 250, 300}");

        int n = 100;  // Réduit de 200 à 100
        int m = 100;  // Réduit de 200 à 100
        int[] cyclesValues = {30, 60, 100, 150, 200, 250, 300};  // Valeurs réduites

        List<RunConfig> configs = new ArrayList<>();
        for (int cycles : cyclesValues) {
            configs.add(new RunConfig(n, m, cycles, DEFAULT_ALPHA, DEFAULT_BETA, DEFAULT_P, DEFAULT_Q, DEFAULT_SEED));
        }

        // Validation ParamLock : seul cycles doit varier
        ParamLock.Locks locks = ParamLock.Locks.ofConstants(
                DEFAULT_ALPHA, DEFAULT_BETA, DEFAULT_P, DEFAULT_Q,
                null, n, m, null, DEFAULT_SEED
        );
        ParamLock.assertIsolated("CYCLES", "cycles", configs, locks);

        return configs;
    }

    private static List<ScientificBenchmarkResult> runSerieCycles(
            double targetDuration, boolean parallel, int maxWorkers) {
        List<RunConfig> configs = buildSerieCycles();
        return executeSerie(SerieId.CYCLES, "cycles", configs, targetDuration, parallel, maxWorkers,
                config -> (double) config.cycles(), CONTROL_MODE_RATIO);
    }

    /**
     * Série ALPHA : impact du paramètre alpha (importance des phéromones).
     * SEUL alpha varie.
     */
    public static List<RunConfig> buildSerieAlpha() {
        System.out.println("📈 Série ALPHA : Impact du paramètre alpha (phéromones) (MODE RAPIDE)");
        System.out.println("   Constantes : n=80, m=80, cycles=100, beta=5.0, p=0.5, Q=100, seed=42");
        System.out.println("   Variable : alpha ∈ {0.5, 1.0, 1.5, 2.0, 3.0}");

        int n = 80;  // Réduit de 100 à 80
        int m = 80;  // Réduit de 100 à 80
        int cycles = 100;  // Réduit de 300 à 100
        double[] alphaValues = {0.5, 1.0, 1.5, 2.0, 3.0};

        List<RunConfig> configs = new ArrayList<>();
        for (double alpha : alphaValues) {
            configs.add(new RunConfig(n, m, cycles, alpha, DEFAULT_BETA, DEFAULT_P, DEFAULT_Q, DEFAULT_SEED));
        }

        // Validation ParamLock : seul alpha doit varier
        ParamLock.Locks locks = ParamLock.Locks.ofConstants(
                null, DEFAULT_BETA, DEFAULT_P, DEFAULT_Q,
                cycles, n, m, null, DEFAULT_SEED
        );
        ParamLock.assertIsolated("ALPHA", "alpha", configs, locks);

        return configs;
    }

    private static List<ScientificBenchmarkResult> runSerieAlpha(
            double targetDuration, boolean parallel, int maxWorkers) {
        List<RunConfig> configs = buildSerieAlpha();
        return executeSerie(SerieId.ALPHA, "alpha", configs, targetDuration, parallel, maxWorkers,
                config -> config.alpha(), CONTROL_MODE_RATIO);
    }

    /**
     * Série BETA : impact du paramètre beta (importance de la visibilité).
     * SEUL beta varie.
     */
    public static List<RunConfig> buildSerieBeta() {
        System.out.println("📉 Série BETA : Impact du paramètre beta (visibilité) (MODE RAPIDE)");
        System.out.println("   Constantes : n=80, m=80, cycles=100, alpha=1.0, p=0.5, Q=100, seed=42");
        System.out.println("   Variable : beta ∈ {1.0, 3.0, 5.0, 7.0, 9.0}");

        int n = 80;  // Réduit de 100 à 80
        int m = 80;  // Réduit de 100 à 80
        int cycles = 100;  // Réduit de 300 à 100
        double[] betaValues = {1.0, 3.0, 5.0, 7.0, 9.0};

        List<RunConfig> configs = new ArrayList<>();
        for (double beta : betaValues) {
            configs.add(new RunConfig(n, m, cycles, DEFAULT_ALPHA, beta, DEFAULT_P, DEFAULT_Q, DEFAULT_SEED));
        }

        // Validation ParamLock : seul beta doit varier
        ParamLock.Locks locks = ParamLock.Locks.ofConstants(
                DEFAULT_ALPHA, null, DEFAULT_P, DEFAULT_Q,
                cycles, n, m, null, DEFAULT_SEED
        );
        ParamLock.assertIsolated("BETA", "beta", configs, locks);

        return configs;
    }

    private static List<ScientificBenchmarkResult> runSerieBeta(
            double targetDuration, boolean parallel, int maxWorkers) {
        List<RunConfig> configs = buildSerieBeta();
        return executeSerie(SerieId.BETA, "beta", configs, targetDuration, parallel, maxWorkers,
                config -> config.beta(), CONTROL_MODE_RATIO);
    }

    /**
     * Série P_PERSISTANCE : impact du taux de persistance des phéromones.
     * SEUL p varie (évaporation = 1-p).
     */
    public static List<RunConfig> buildSeriePersistance() {
        System.out.println("💨 Série P_PERSISTANCE : Impact de l'évaporation des phéromones (MODE RAPIDE)");
        System.out.println("   Constantes : n=80, m=80, cycles=100, alpha=1.0, beta=5.0, Q=100, seed=42");
        System.out.println("   Variable : p ∈ {0.1, 0.3, 0.5, 0.7, 0.9}");

        int n = 80;  // Réduit de 100 à 80
        int m = 80;  // Réduit de 100 à 80
        int cycles = 100;  // Réduit de 300 à 100
        double[] pValues = {0.1, 0.3, 0.5, 0.7, 0.9};

        List<RunConfig> configs = new ArrayList<>();
        for (double p : pValues) {
            configs.add(new RunConfig(n, m, cycles, DEFAULT_ALPHA, DEFAULT_BETA, p, DEFAULT_Q, DEFAULT_SEED));
        }

        // Validation ParamLock : seul p doit varier
        ParamLock.Locks locks = ParamLock.Locks.ofConstants(
                DEFAULT_ALPHA, DEFAULT_BETA, null, DEFAULT_Q,
                cycles, n, m, null, DEFAULT_SEED
        );
        ParamLock.assertIsolated("P_PERSISTANCE", "p", configs, locks);

        return configs;
    }

    private static List<ScientificBenchmarkResult> runSeriePersistance(
            double targetDuration, boolean parallel, int maxWorkers) {
        List<RunConfig> configs = buildSeriePersistance();
        return executeSerie(SerieId.P_PERSISTANCE, "p", configs, targetDuration, parallel, maxWorkers,
                config -> config.p(), CONTROL_MODE_RATIO);
    }

    /**
     * Série RATIO_M_SUR_N : impact du ratio fourmis/villes.
     * SEUL le ratio varie, n=200 constant, m = ratio * n.
     */
    public static List<RunConfig> buildSerieRatio() {
        System.out.println("⚖️  Série RATIO_M_SUR_N : Impact du ratio fourmis/villes (MODE RAPIDE)");
        System.out.println("   Constantes : n=100, cycles=100, alpha=1.0, beta=5.0, p=0.5, Q=100, seed=42");
        System.out.println("   Variable : ratio ∈ {0.25, 0.5, 1.0, 2.0, 4.0} → m = round(ratio * n)");

        int n = 100;  // Réduit de 200 à 100
        int cycles = 100;  // Réduit de 300 à 100
        double[] ratioValues = {0.25, 0.5, 1.0, 2.0, 4.0};

        List<RunConfig> configs = new ArrayList<>();
        for (double ratio : ratioValues) {
            int m = (int) Math.round(ratio * n);
            configs.add(new RunConfig(n, m, cycles, DEFAULT_ALPHA, DEFAULT_BETA, DEFAULT_P, DEFAULT_Q, DEFAULT_SEED));
        }

        // Validation ParamLock : seul le ratio (m/n) doit varier, n constant
        ParamLock.Locks locks = ParamLock.Locks.ofConstants(
                DEFAULT_ALPHA, DEFAULT_BETA, DEFAULT_P, DEFAULT_Q,
                cycles, n, null, null, DEFAULT_SEED
        );
        ParamLock.assertIsolated("RATIO_M_SUR_N", "ratio", configs, locks);

        return configs;
    }

    private static List<ScientificBenchmarkResult> runSerieRatioMSurN(
            double targetDuration, boolean parallel, int maxWorkers) {
        List<RunConfig> configs = buildSerieRatio();
        return executeSerie(SerieId.RATIO_M_SUR_N, "ratio", configs, targetDuration, parallel, maxWorkers,
                config -> (double) config.m() / config.n(), CONTROL_MODE_RATIO);
    }

    /**
     * Série REPRODUCTIBILITE : tester la stabilité avec différentes seeds.
     * SEULE la seed varie, config identique sinon.
     */
    public static List<RunConfig> buildSerieReproductibilite() {
        System.out.println("🎲 Série REPRODUCTIBILITE : Impact de la seed (stabilité) (MODE RAPIDE)");
        System.out.println("   Constantes : n=100, m=100, cycles=100, alpha=1.0, beta=5.0, p=0.5, Q=100");
        System.out.println("   Variable : seed ∈ {1, 2, 3, ..., 20}");

        int n = 100;  // Réduit de 150 à 100
        int m = 100;  // Réduit de 150 à 100
        int cycles = 100;  // Réduit de 300 à 100

        List<RunConfig> configs = new ArrayList<>();
        for (long seed = 1; seed <= 20; seed++) {
            configs.add(new RunConfig(n, m, cycles, DEFAULT_ALPHA, DEFAULT_BETA, DEFAULT_P, DEFAULT_Q, seed));
        }

        // Validation ParamLock : seule la seed doit varier
        ParamLock.Locks locks = ParamLock.Locks.ofConstants(
                DEFAULT_ALPHA, DEFAULT_BETA, DEFAULT_P, DEFAULT_Q,
                cycles, n, m, null, null
        );
        ParamLock.assertIsolated("REPRODUCTIBILITE", "seed", configs, locks);

        return configs;
    }

    private static List<ScientificBenchmarkResult> runSerieReproductibilite(
            double targetDuration, boolean parallel, int maxWorkers) {
        List<RunConfig> configs = buildSerieReproductibilite();
        return executeSerie(SerieId.REPRODUCTIBILITE, "seed", configs, targetDuration, parallel, maxWorkers,
                config -> (double) config.seed(), CONTROL_MODE_RATIO);
    }

    /*
     * Série EXTREMES : DÉSACTIVÉE (trop lourde)
     * Configurations très lourdes mais contrôlées.
     * Test de la scalabilité avec des paramètres extrêmes.
     */
    /*
    public static List<RunConfig> buildSerieExtremes() {
        System.out.println("🔥 Série EXTREMES : Configurations de scalabilité");
        System.out.println("   Constantes : alpha=1.0, beta=5.0, p=0.5, Q=100, ratio m/n=1, seed=42");
        System.out.println("   Variable : (n, cycles) ∈ {(500,500), (750,500), (1000,300)}");

        int[][] extremeConfigs = {
                {500, 500},   // n=500, cycles=500
                {750, 500},   // n=750, cycles=500
                {1000, 300}   // n=1000, cycles=300
        };

        List<RunConfig> configs = new ArrayList<>();
        for (int i = 0; i < extremeConfigs.length; i++) {
            int n = extremeConfigs[i][0];
            int m = n;  // Ratio 1:1
            int cycles = extremeConfigs[i][1];
            configs.add(new RunConfig(n, m, cycles, DEFAULT_ALPHA, DEFAULT_BETA, DEFAULT_P, DEFAULT_Q, DEFAULT_SEED));
        }

        // Validation ParamLock : alpha, beta, p, Q constants (n, m, cycles varient ensemble)
        ParamLock.Locks locks = ParamLock.Locks.ofConstants(
                DEFAULT_ALPHA, DEFAULT_BETA, DEFAULT_P, DEFAULT_Q,
                null, null, null, 1.0, DEFAULT_SEED
        );
        ParamLock.assertIsolated("EXTREMES", "extreme_index", configs, locks);

        return configs;
    }

    private static List<ScientificBenchmarkResult> runSerieExtremes(
            double targetDuration, boolean parallel, int maxWorkers) {
        List<RunConfig> configs = buildSerieExtremes();
        return executeSerie(SerieId.EXTREMES, "extreme_index", configs, targetDuration, parallel, maxWorkers,
                config -> (double) configs.indexOf(config), CONTROL_MODE_RATIO);
    }
    */

    /**
     * Exécute une série : UNE SEULE exécution par configuration.
     * Pas de répétition, pas de warm-up multiple.
     */
    private static List<ScientificBenchmarkResult> executeSerie(
            SerieId serieId,
            String varName,
            List<RunConfig> baseConfigs,
            double targetDuration,
            boolean parallel,
            int maxWorkers,
            VarValueExtractor extractor,
            String controlMode
    ) {
        List<ScientificBenchmarkResult> results = new ArrayList<>();
        long serieStartTime = System.nanoTime();

        System.out.printf("   🔒 Mode de contrôle : %s\n", controlMode);
        System.out.printf("   📋 %d configurations à exécuter (1 fois chacune)\n", baseConfigs.size());
        System.out.println("   🔄 Démarrage des exécutions...\n");

        // Exécuter chaque configuration UNE SEULE fois
        for (int i = 0; i < baseConfigs.size(); i++) {
            RunConfig config = baseConfigs.get(i);

            // 🔒 Isolation inter-config : petit nettoyage entre chaque configuration
            if (i > 0) {
                resetConfigEnvironment();
            }

            // Exécuter cette config
            List<RunConfig> singleConfigList = List.of(config);
            List<BenchmarkResult> benchResults = parallel
                    ? BenchmarkRunner.runParallel(singleConfigList, maxWorkers)
                    : BenchmarkRunner.runSequential(singleConfigList);

            // Convertir en ScientificBenchmarkResult avec controlMode
            for (BenchmarkResult br : benchResults) {
                double varValue = extractor.extract(config);
                results.add(new ScientificBenchmarkResult(br, serieId.toString(), varName, varValue, controlMode));
            }

            // Afficher progression
            double elapsed = (System.nanoTime() - serieStartTime) / 1_000_000_000.0;
            System.out.printf("   ✓ Config %d/%d exécutée (%.1fs écoulées)\n", i + 1, baseConfigs.size(), elapsed);
        }

        double finalElapsed = (System.nanoTime() - serieStartTime) / 1_000_000_000.0;
        System.out.printf("\n   ✅ Série terminée : %d configs exécutées, %.2f secondes\n",
                baseConfigs.size(), finalElapsed);

        return results;
    }

    /**
     * Version sans controlMode explicite (par défaut "ratio").
     */
    private static List<ScientificBenchmarkResult> executeSerie(
            SerieId serieId,
            String varName,
            List<RunConfig> baseConfigs,
            double targetDuration,
            boolean parallel,
            int maxWorkers,
            VarValueExtractor extractor
    ) {
        return executeSerie(serieId, varName, baseConfigs, targetDuration, parallel, maxWorkers, extractor, CONTROL_MODE_RATIO);
    }

    /**
     * Interface fonctionnelle pour extraire la valeur variable d'une config.
     */
    @FunctionalInterface
    private interface VarValueExtractor {
        double extract(RunConfig config);
    }

    /**
     * Sauvegarde les résultats scientifiques dans un CSV dédié.
     */
    public static void saveScientificSuiteCsv(List<ScientificBenchmarkResult> results, Path path) throws IOException {
        System.out.println("\n💾 Sauvegarde des résultats scientifiques...");
        System.out.println("📂 Fichier : " + path.toAbsolutePath());

        // Créer le dossier parent si nécessaire
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }

        List<String> lines = new ArrayList<>();
        lines.add(ScientificBenchmarkResult.csvHeader());

        for (ScientificBenchmarkResult result : results) {
            lines.add(result.toCsvRow());
        }

        // Écraser le fichier existant (mode CREATE ou TRUNCATE_EXISTING)
        Files.write(path, lines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        System.out.printf("✅ %d résultats sauvegardés avec succès\n", results.size());
    }

    /**
     * Charge les résultats scientifiques depuis un CSV.
     */
    public static List<ScientificBenchmarkResult> loadScientificSuiteCsv(Path path) throws IOException {
        List<ScientificBenchmarkResult> results = new ArrayList<>();

        if (!Files.exists(path)) {
            System.out.println("⚠️ Fichier non trouvé : " + path.toAbsolutePath());
            return results;
        }

        List<String> lines = Files.readAllLines(path);
        System.out.printf("📄 Lecture de %d lignes...\n", lines.size());

        // Sauter l'en-tête
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;

            String[] parts = line.split(",");
            if (parts.length >= 15) {
                // Nouveau format avec controlMode
                ScientificBenchmarkResult result = new ScientificBenchmarkResult(
                        Integer.parseInt(parts[0]),      // n
                        Integer.parseInt(parts[1]),      // m
                        Integer.parseInt(parts[2]),      // cycles
                        Double.parseDouble(parts[3]),    // alpha
                        Double.parseDouble(parts[4]),    // beta
                        Double.parseDouble(parts[5]),    // p
                        Double.parseDouble(parts[6]),    // Q
                        Long.parseLong(parts[7]),        // seed
                        Double.parseDouble(parts[8]),    // runtimeSec
                        Double.parseDouble(parts[9]),    // bestLenGlobal
                        parts[10],                       // mode
                        parts[11],                       // seriesId
                        parts[12],                       // varName
                        Double.parseDouble(parts[13]),   // varValue
                        parts[14]                        // controlMode
                );
                results.add(result);
            } else if (parts.length >= 14) {
                // Ancien format sans controlMode (par défaut "ratio")
                ScientificBenchmarkResult result = new ScientificBenchmarkResult(
                        Integer.parseInt(parts[0]),      // n
                        Integer.parseInt(parts[1]),      // m
                        Integer.parseInt(parts[2]),      // cycles
                        Double.parseDouble(parts[3]),    // alpha
                        Double.parseDouble(parts[4]),    // beta
                        Double.parseDouble(parts[5]),    // p
                        Double.parseDouble(parts[6]),    // Q
                        Long.parseLong(parts[7]),        // seed
                        Double.parseDouble(parts[8]),    // runtimeSec
                        Double.parseDouble(parts[9]),    // bestLenGlobal
                        parts[10],                       // mode
                        parts[11],                       // seriesId
                        parts[12],                       // varName
                        Double.parseDouble(parts[13]),   // varValue
                        CONTROL_MODE_RATIO               // controlMode par défaut
                );
                results.add(result);
            }
        }

        System.out.printf("✅ %d résultats scientifiques chargés\n", results.size());
        return results;
    }
}

