package com.antdemo.model.types;

import java.util.Locale;

/**
 * ScientificBenchmarkResult : extension de BenchmarkResult avec métadonnées scientifiques.
 * Ajoute : seriesId, varName, varValue, controlMode pour traçabilité scientifique.
 */
public record ScientificBenchmarkResult(
        int n,
        int m,
        int cycles,
        double alpha,
        double beta,
        double p,
        double Q,
        long seed,
        double runtimeSec,
        double bestLenGlobal,
        String mode,
        String seriesId,     // ex: "N_VILLES", "M_FOURMIS"
        String varName,      // ex: "n", "m", "alpha"
        double varValue,     // valeur du paramètre varié
        String controlMode   // ex: "fixed_m", "ratio"
) {
    /**
     * Constructeur depuis BenchmarkResult (avec controlMode par défaut "ratio").
     */
    public ScientificBenchmarkResult(BenchmarkResult base, String seriesId, String varName, double varValue) {
        this(base.n(), base.m(), base.cycles(), base.alpha(), base.beta(), base.p(), base.Q(),
             base.seed(), base.runtimeSec(), base.bestLenGlobal(), base.mode(),
             seriesId, varName, varValue, "ratio");
    }

    /**
     * Constructeur depuis BenchmarkResult avec controlMode explicite.
     */
    public ScientificBenchmarkResult(BenchmarkResult base, String seriesId, String varName, double varValue, String controlMode) {
        this(base.n(), base.m(), base.cycles(), base.alpha(), base.beta(), base.p(), base.Q(),
             base.seed(), base.runtimeSec(), base.bestLenGlobal(), base.mode(),
             seriesId, varName, varValue, controlMode);
    }

    /**
     * En-tête CSV étendu.
     */
    public static String csvHeader() {
        return "n,m,cycles,alpha,beta,p,Q,seed,runtimeSec,bestLenGlobal,mode,seriesId,varName,varValue,controlMode";
    }

    /**
     * Ligne CSV étendue.
     */
    public String toCsvRow() {
        return String.format(Locale.US, "%d,%d,%d,%.2f,%.2f,%.2f,%.2f,%d,%.6f,%.6f,%s,%s,%s,%.6f,%s",
                n, m, cycles, alpha, beta, p, Q, seed, runtimeSec, bestLenGlobal, mode,
                seriesId, varName, varValue, controlMode);
    }
}

