package com.antdemo.controller;

import com.antdemo.model.types.BenchmarkResult;

import java.util.*;
import java.util.stream.Collectors;

/**
 * SeriesController : filtre et agrège les données de benchmark pour chaque série.
 */
public class SeriesController {

    private List<BenchmarkResult> allResults;

    public SeriesController() {
        this.allResults = new ArrayList<>();
    }

    public void setResults(List<BenchmarkResult> results) {
        this.allResults = results != null ? results : new ArrayList<>();
        System.out.println("📊 SeriesController.setResults() - " + allResults.size() + " résultats chargés");

        // Diagnostics pour chaque série
        if (!allResults.isEmpty()) {
            System.out.println("  📊 Série 1 (villes): " + getDataSerie1().size() + " résultats");
            System.out.println("  🐜 Série 2 (fourmis): " + getDataSerie2().size() + " résultats");
            System.out.println("  🔄 Série 3 (cycles): " + getDataSerie3().size() + " résultats");
            System.out.println("  α Série 4 (alpha): " + getDataSerie4().size() + " résultats");
            System.out.println("  β Série 5 (beta): " + getDataSerie5().size() + " résultats");
            System.out.println("  💧 Série 6 (persistance): " + getDataSerie6().size() + " résultats");
            System.out.println("  ⚖️ Série 7 (ratio): " + getDataSerie7().size() + " résultats");
            System.out.println("  🎲 Série 8 (repro): " + getDataSerie8GroupedByN().size() + " groupes");
            System.out.println("  🔥 Série 9 (extrêmes): " + getDataSerie9().size() + " résultats");
        }
    }

    public List<BenchmarkResult> getAllResults() {
        return allResults;
    }

    // Série 1: Variation du nombre de villes (n)
    public List<BenchmarkResult> getDataSerie1() {
        // Filtrer les résultats où seul n varie (alpha=1, beta=5, p=0.5, cycles=200)
        // Accepter SOIT m=n (mode ratio) SOIT m constant (mode fixed_m)

        // D'abord, essayer de trouver des résultats avec m constant (mode fixed_m)
        // IMPORTANT : Filtrer aussi par cycles pour éviter les confusions avec d'autres séries
        Map<Integer, Long> mCounts = allResults.stream()
                .filter(r -> Math.abs(r.alpha() - 1.0) < 0.01
                        && Math.abs(r.beta() - 5.0) < 0.01
                        && Math.abs(r.p() - 0.5) < 0.01
                        && r.cycles() == 200)  // ✅ AJOUT : cycles=200 pour série N_VILLES
                .collect(Collectors.groupingBy(BenchmarkResult::m, Collectors.counting()));

        // Trouver le m le plus fréquent (probablement le m fixe)
        Optional<Integer> mostFrequentM = mCounts.entrySet().stream()
                .max(Comparator.comparingLong(Map.Entry::getValue))
                .map(Map.Entry::getKey);

        List<BenchmarkResult> filtered;

        if (mostFrequentM.isPresent() && mCounts.get(mostFrequentM.get()) > 5) {
            // Mode fixed_m détecté : filtrer avec m constant
            int fixedM = mostFrequentM.get();
            System.out.println("📊 Série 1: Mode fixed_m détecté (m=" + fixedM + " constant, cycles=200)");
            filtered = allResults.stream()
                    .filter(r -> Math.abs(r.alpha() - 1.0) < 0.01
                            && Math.abs(r.beta() - 5.0) < 0.01
                            && Math.abs(r.p() - 0.5) < 0.01
                            && r.cycles() == 200  // ✅ AJOUT
                            && r.m() == fixedM)
                    .sorted(Comparator.comparingInt(BenchmarkResult::n))
                    .collect(Collectors.toList());
        } else {
            // Mode ratio : m=n
            System.out.println("📊 Série 1: Mode ratio détecté (m=n)");
            filtered = allResults.stream()
                    .filter(r -> Math.abs(r.alpha() - 1.0) < 0.01
                            && Math.abs(r.beta() - 5.0) < 0.01
                            && Math.abs(r.p() - 0.5) < 0.01
                            && r.cycles() == 200  // ✅ AJOUT
                            && r.n() == r.m())
                    .sorted(Comparator.comparingInt(BenchmarkResult::n))
                    .collect(Collectors.toList());
        }

        if (filtered.isEmpty() && !allResults.isEmpty()) {
            System.out.println("⚠️ Série 1: Aucun résultat après filtrage. Premiers résultats disponibles:");
            allResults.stream().limit(3).forEach(r ->
                System.out.printf("  n=%d, m=%d, cycles=%d, α=%.1f, β=%.1f, p=%.1f%n",
                    r.n(), r.m(), r.cycles(), r.alpha(), r.beta(), r.p())
            );
        }

        System.out.println("📊 Série 1: " + filtered.size() + " résultats filtrés");
        return filtered;
    }

    // Série 2: Variation du nombre de fourmis (m)
    public List<BenchmarkResult> getDataSerie2() {
        // Trouver le n le plus fréquent (c'est celui qui est constant dans la série)
        // IMPORTANT : Filtrer aussi par cycles=100 pour la série M_FOURMIS
        Map<Integer, Long> nCounts = allResults.stream()
                .filter(r -> Math.abs(r.alpha() - 1.0) < 0.01
                        && Math.abs(r.beta() - 5.0) < 0.01
                        && Math.abs(r.p() - 0.5) < 0.01
                        && r.cycles() == 100)  // ✅ AJOUT : cycles=100 pour série M_FOURMIS
                .collect(Collectors.groupingBy(BenchmarkResult::n, Collectors.counting()));

        Optional<Integer> mostFrequentN = nCounts.entrySet().stream()
                .max(Comparator.comparingLong(Map.Entry::getValue))
                .map(Map.Entry::getKey);

        if (mostFrequentN.isPresent() && nCounts.get(mostFrequentN.get()) > 3) {
            // n constant détecté
            int fixedN = mostFrequentN.get();
            System.out.println("🐜 Série 2: n constant détecté (n=" + fixedN + ", cycles=100)");
            return allResults.stream()
                    .filter(r -> Math.abs(r.alpha() - 1.0) < 0.01
                            && Math.abs(r.beta() - 5.0) < 0.01
                            && Math.abs(r.p() - 0.5) < 0.01
                            && r.cycles() == 100  // ✅ AJOUT
                            && r.n() == fixedN)
                    .sorted(Comparator.comparingInt(BenchmarkResult::m))
                    .collect(Collectors.toList());
        }

        // Fallback : tous les résultats qui matchent les constantes
        return allResults.stream()
                .filter(r -> Math.abs(r.alpha() - 1.0) < 0.01
                        && Math.abs(r.beta() - 5.0) < 0.01
                        && Math.abs(r.p() - 0.5) < 0.01
                        && r.cycles() == 100)  // ✅ AJOUT
                .sorted(Comparator.comparingInt(BenchmarkResult::m))
                .collect(Collectors.toList());
    }

    // Série 3: Variation du nombre de cycles
    public List<BenchmarkResult> getDataSerie3() {
        // Trouver les (n,m) les plus fréquents (constants dans cette série)
        Map<String, Long> nmCounts = allResults.stream()
                .filter(r -> Math.abs(r.alpha() - 1.0) < 0.01
                        && Math.abs(r.beta() - 5.0) < 0.01
                        && Math.abs(r.p() - 0.5) < 0.01)
                .collect(Collectors.groupingBy(r -> r.n() + "," + r.m(), Collectors.counting()));

        Optional<String> mostFrequentNM = nmCounts.entrySet().stream()
                .max(Comparator.comparingLong(Map.Entry::getValue))
                .map(Map.Entry::getKey);

        if (mostFrequentNM.isPresent() && nmCounts.get(mostFrequentNM.get()) > 3) {
            String[] parts = mostFrequentNM.get().split(",");
            int fixedN = Integer.parseInt(parts[0]);
            int fixedM = Integer.parseInt(parts[1]);
            System.out.println("🔄 Série 3: n=" + fixedN + " et m=" + fixedM + " constants détectés");
            return allResults.stream()
                    .filter(r -> Math.abs(r.alpha() - 1.0) < 0.01
                            && Math.abs(r.beta() - 5.0) < 0.01
                            && Math.abs(r.p() - 0.5) < 0.01
                            && r.n() == fixedN
                            && r.m() == fixedM)
                    .sorted(Comparator.comparingInt(BenchmarkResult::cycles))
                    .collect(Collectors.toList());
        }

        return allResults.stream()
                .filter(r -> Math.abs(r.alpha() - 1.0) < 0.01
                        && Math.abs(r.beta() - 5.0) < 0.01
                        && Math.abs(r.p() - 0.5) < 0.01)
                .sorted(Comparator.comparingInt(BenchmarkResult::cycles))
                .collect(Collectors.toList());
    }

    // Série 4: Variation d'alpha
    public List<BenchmarkResult> getDataSerie4() {
        // Filtrer par beta et p constants, puis trouver le (n,m,cycles) le plus fréquent
        List<BenchmarkResult> candidates = allResults.stream()
                .filter(r -> Math.abs(r.beta() - 5.0) < 0.01
                        && Math.abs(r.p() - 0.5) < 0.01)
                .collect(Collectors.toList());

        if (!candidates.isEmpty()) {
            Map<String, Long> configCounts = candidates.stream()
                    .collect(Collectors.groupingBy(r -> r.n() + "," + r.m() + "," + r.cycles(), Collectors.counting()));

            Optional<String> mostFrequent = configCounts.entrySet().stream()
                    .max(Comparator.comparingLong(Map.Entry::getValue))
                    .map(Map.Entry::getKey);

            if (mostFrequent.isPresent()) {
                String[] parts = mostFrequent.get().split(",");
                int n = Integer.parseInt(parts[0]);
                int m = Integer.parseInt(parts[1]);
                int cycles = Integer.parseInt(parts[2]);
                return candidates.stream()
                        .filter(r -> r.n() == n && r.m() == m && r.cycles() == cycles)
                        .sorted(Comparator.comparingDouble(BenchmarkResult::alpha))
                        .collect(Collectors.toList());
            }
        }

        return candidates.stream()
                .sorted(Comparator.comparingDouble(BenchmarkResult::alpha))
                .collect(Collectors.toList());
    }

    // Série 5: Variation de beta
    public List<BenchmarkResult> getDataSerie5() {
        List<BenchmarkResult> candidates = allResults.stream()
                .filter(r -> Math.abs(r.alpha() - 1.0) < 0.01
                        && Math.abs(r.p() - 0.5) < 0.01)
                .collect(Collectors.toList());

        if (!candidates.isEmpty()) {
            Map<String, Long> configCounts = candidates.stream()
                    .collect(Collectors.groupingBy(r -> r.n() + "," + r.m() + "," + r.cycles(), Collectors.counting()));

            Optional<String> mostFrequent = configCounts.entrySet().stream()
                    .max(Comparator.comparingLong(Map.Entry::getValue))
                    .map(Map.Entry::getKey);

            if (mostFrequent.isPresent()) {
                String[] parts = mostFrequent.get().split(",");
                int n = Integer.parseInt(parts[0]);
                int m = Integer.parseInt(parts[1]);
                int cycles = Integer.parseInt(parts[2]);
                return candidates.stream()
                        .filter(r -> r.n() == n && r.m() == m && r.cycles() == cycles)
                        .sorted(Comparator.comparingDouble(BenchmarkResult::beta))
                        .collect(Collectors.toList());
            }
        }

        return candidates.stream()
                .sorted(Comparator.comparingDouble(BenchmarkResult::beta))
                .collect(Collectors.toList());
    }

    // Série 6: Variation de p (persistance)
    public List<BenchmarkResult> getDataSerie6() {
        List<BenchmarkResult> candidates = allResults.stream()
                .filter(r -> Math.abs(r.alpha() - 1.0) < 0.01
                        && Math.abs(r.beta() - 5.0) < 0.01)
                .collect(Collectors.toList());

        if (!candidates.isEmpty()) {
            Map<String, Long> configCounts = candidates.stream()
                    .collect(Collectors.groupingBy(r -> r.n() + "," + r.m() + "," + r.cycles(), Collectors.counting()));

            Optional<String> mostFrequent = configCounts.entrySet().stream()
                    .max(Comparator.comparingLong(Map.Entry::getValue))
                    .map(Map.Entry::getKey);

            if (mostFrequent.isPresent()) {
                String[] parts = mostFrequent.get().split(",");
                int n = Integer.parseInt(parts[0]);
                int m = Integer.parseInt(parts[1]);
                int cycles = Integer.parseInt(parts[2]);
                return candidates.stream()
                        .filter(r -> r.n() == n && r.m() == m && r.cycles() == cycles)
                        .sorted(Comparator.comparingDouble(BenchmarkResult::p))
                        .collect(Collectors.toList());
            }
        }

        return candidates.stream()
                .sorted(Comparator.comparingDouble(BenchmarkResult::p))
                .collect(Collectors.toList());
    }

    // Série 7: Variation du ratio m/n
    public List<BenchmarkResult> getDataSerie7() {
        return allResults.stream()
                .filter(r -> Math.abs(r.alpha() - 1.0) < 0.01
                        && Math.abs(r.beta() - 5.0) < 0.01
                        && Math.abs(r.p() - 0.5) < 0.01
                        && r.n() > 0)
                .sorted(Comparator.comparingDouble(r -> (double) r.m() / r.n()))
                .collect(Collectors.toList());
    }

    // Série 8: Reproductibilité (même config, seeds différentes)
    public Map<Integer, List<BenchmarkResult>> getDataSerie8GroupedByN() {
        return allResults.stream()
                .filter(r -> Math.abs(r.alpha() - 1.0) < 0.01
                        && Math.abs(r.beta() - 5.0) < 0.01
                        && Math.abs(r.p() - 0.5) < 0.01)
                .collect(Collectors.groupingBy(BenchmarkResult::n));
    }

    // Série 9: Configs extrêmes (top 10 plus coûteuses)
    public List<BenchmarkResult> getDataSerie9() {
        return allResults.stream()
                .sorted(Comparator.comparingDouble(BenchmarkResult::runtimeSec).reversed())
                .limit(10)
                .collect(Collectors.toList());
    }

    // KPI généraux
    public int getNbTests() {
        return allResults.size();
    }

    public double getRuntimeMin() {
        return allResults.stream()
                .mapToDouble(BenchmarkResult::runtimeSec)
                .min()
                .orElse(0.0);
    }

    public double getRuntimeMax() {
        return allResults.stream()
                .mapToDouble(BenchmarkResult::runtimeSec)
                .max()
                .orElse(0.0);
    }

    public double getRuntimeMean() {
        return allResults.stream()
                .mapToDouble(BenchmarkResult::runtimeSec)
                .average()
                .orElse(0.0);
    }

    public double getBestLenMin() {
        return allResults.stream()
                .mapToDouble(BenchmarkResult::bestLenGlobal)
                .min()
                .orElse(0.0);
    }

    public double getBestLenMax() {
        return allResults.stream()
                .mapToDouble(BenchmarkResult::bestLenGlobal)
                .max()
                .orElse(0.0);
    }

    // Calcul de l'exposant de complexité pour série 1
    public double calculateComplexityExponent(List<BenchmarkResult> data) {
        if (data.size() < 2) return 0.0;

        // Régression linéaire sur log(time) = a + x*log(n)
        double sumLogN = 0, sumLogT = 0, sumLogNLogT = 0, sumLogNSquared = 0;
        int count = 0;

        for (BenchmarkResult r : data) {
            if (r.n() > 0 && r.runtimeSec() > 0) {
                double logN = Math.log(r.n());
                double logT = Math.log(r.runtimeSec());
                sumLogN += logN;
                sumLogT += logT;
                sumLogNLogT += logN * logT;
                sumLogNSquared += logN * logN;
                count++;
            }
        }

        if (count < 2) return 0.0;

        // Calcul de la pente (exposant)
        double slope = (count * sumLogNLogT - sumLogN * sumLogT) / (count * sumLogNSquared - sumLogN * sumLogN);
        return slope;
    }

    // Statistiques pour série 8
    public static class ReproStats {
        public double mean;
        public double stdDev;
        public double min;
        public double max;

        public ReproStats(List<Double> values) {
            if (values.isEmpty()) {
                mean = stdDev = min = max = 0.0;
                return;
            }
            mean = values.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            min = values.stream().mapToDouble(Double::doubleValue).min().orElse(0.0);
            max = values.stream().mapToDouble(Double::doubleValue).max().orElse(0.0);

            double variance = values.stream()
                    .mapToDouble(v -> Math.pow(v - mean, 2))
                    .average()
                    .orElse(0.0);
            stdDev = Math.sqrt(variance);
        }
    }

    public Map<Integer, ReproStats> getReproStats() {
        Map<Integer, List<BenchmarkResult>> grouped = getDataSerie8GroupedByN();
        Map<Integer, ReproStats> stats = new HashMap<>();

        grouped.forEach((n, results) -> {
            List<Double> bestLengths = results.stream()
                    .map(BenchmarkResult::bestLenGlobal)
                    .collect(Collectors.toList());
            stats.put(n, new ReproStats(bestLengths));
        });

        return stats;
    }
}

