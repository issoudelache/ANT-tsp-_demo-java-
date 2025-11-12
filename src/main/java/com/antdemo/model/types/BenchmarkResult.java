package com.antdemo.model.types;

import java.util.Locale;

/**
 * BenchmarkResult : résultat d'un benchmark (pour export CSV).
 */
public record BenchmarkResult(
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
        String mode  // "sequential" ou "parallel"
) {
    /**
     * En-tête CSV.
     */
    public static String csvHeader() {
        return "n,m,cycles,alpha,beta,p,Q,seed,runtimeSec,bestLenGlobal,mode";
    }

    /**
     * Ligne CSV.
     * IMPORTANT : Utilise Locale.US pour garantir que le point soit utilisé comme séparateur décimal.
     */
    public String toCsvRow() {
        return String.format(Locale.US, "%d,%d,%d,%.2f,%.2f,%.2f,%.2f,%d,%.6f,%.6f,%s",
                n, m, cycles, alpha, beta, p, Q, seed, runtimeSec, bestLenGlobal, mode);
    }
}


