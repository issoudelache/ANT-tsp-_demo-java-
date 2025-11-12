package com.antdemo.model.benchmark;

import com.antdemo.model.types.RunConfig;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * ParamLock : utilitaire pour garantir qu'une seule variable varie dans une série de benchmarks.
 * Empêche toute dérive accidentelle des paramètres constants.
 */
public class ParamLock {

    /**
     * Locks : définit quels paramètres doivent rester constants.
     * Un champ null signifie "ce paramètre peut varier".
     */
    public record Locks(
            Double alpha,
            Double beta,
            Double p,
            Double Q,
            Integer cycles,
            Integer n,
            Integer m,
            Double ratio,  // ratio = m/n
            Long seed
    ) {
        /**
         * Crée un Locks avec des valeurs constantes.
         */
        public static Locks ofConstants(
                Double alpha, Double beta, Double p, Double Q,
                Integer cycles, Integer n, Integer m, Double ratio, Long seed
        ) {
            return new Locks(alpha, beta, p, Q, cycles, n, m, ratio, seed);
        }
    }

    /**
     * Vérifie qu'une série de configs isole exactement UN paramètre.
     *
     * @param seriesId Nom de la série (pour les messages d'erreur)
     * @param varName Nom de la variable qui DOIT varier
     * @param configs Liste des configurations à valider
     * @param locks Contraintes sur les paramètres constants
     * @throws IllegalStateException Si un paramètre "verrouillé" varie
     */
    public static void assertIsolated(
            String seriesId,
            String varName,
            List<RunConfig> configs,
            Locks locks
    ) {
        if (configs.isEmpty()) {
            throw new IllegalArgumentException("Liste de configs vide pour série " + seriesId);
        }

        System.out.println("🔒 ParamLock.assertIsolated() - Série: " + seriesId + ", Variable: " + varName);
        System.out.println("   Validation de " + configs.size() + " configurations...");

        // Collecter les valeurs uniques de chaque paramètre
        Set<Double> alphaSet = new HashSet<>();
        Set<Double> betaSet = new HashSet<>();
        Set<Double> pSet = new HashSet<>();
        Set<Double> qSet = new HashSet<>();
        Set<Integer> cyclesSet = new HashSet<>();
        Set<Integer> nSet = new HashSet<>();
        Set<Integer> mSet = new HashSet<>();
        Set<Double> ratioSet = new HashSet<>();
        Set<Long> seedSet = new HashSet<>();

        for (RunConfig config : configs) {
            alphaSet.add(config.alpha());
            betaSet.add(config.beta());
            pSet.add(config.p());
            qSet.add(config.Q());
            cyclesSet.add(config.cycles());
            nSet.add(config.n());
            mSet.add(config.m());
            ratioSet.add((double) config.m() / config.n());
            seedSet.add(config.seed());
        }

        // Vérifier chaque verrou
        StringBuilder violations = new StringBuilder();

        // Alpha
        if (locks.alpha() != null) {
            if (alphaSet.size() > 1) {
                violations.append(String.format("  ❌ ALPHA varie (%d valeurs) mais devrait être constant (%.2f)\n",
                        alphaSet.size(), locks.alpha()));
                violations.append(String.format("     Valeurs trouvées: %s\n", alphaSet));
            } else if (!alphaSet.isEmpty() && Math.abs(alphaSet.iterator().next() - locks.alpha()) > 1e-9) {
                violations.append(String.format("  ❌ ALPHA = %.2f mais devrait être %.2f\n",
                        alphaSet.iterator().next(), locks.alpha()));
            }
        }

        // Beta
        if (locks.beta() != null) {
            if (betaSet.size() > 1) {
                violations.append(String.format("  ❌ BETA varie (%d valeurs) mais devrait être constant (%.2f)\n",
                        betaSet.size(), locks.beta()));
                violations.append(String.format("     Valeurs trouvées: %s\n", betaSet));
            } else if (!betaSet.isEmpty() && Math.abs(betaSet.iterator().next() - locks.beta()) > 1e-9) {
                violations.append(String.format("  ❌ BETA = %.2f mais devrait être %.2f\n",
                        betaSet.iterator().next(), locks.beta()));
            }
        }

        // P (persistance)
        if (locks.p() != null) {
            if (pSet.size() > 1) {
                violations.append(String.format("  ❌ P varie (%d valeurs) mais devrait être constant (%.2f)\n",
                        pSet.size(), locks.p()));
                violations.append(String.format("     Valeurs trouvées: %s\n", pSet));
            } else if (!pSet.isEmpty() && Math.abs(pSet.iterator().next() - locks.p()) > 1e-9) {
                violations.append(String.format("  ❌ P = %.2f mais devrait être %.2f\n",
                        pSet.iterator().next(), locks.p()));
            }
        }

        // Q
        if (locks.Q() != null) {
            if (qSet.size() > 1) {
                violations.append(String.format("  ❌ Q varie (%d valeurs) mais devrait être constant (%.2f)\n",
                        qSet.size(), locks.Q()));
                violations.append(String.format("     Valeurs trouvées: %s\n", qSet));
            } else if (!qSet.isEmpty() && Math.abs(qSet.iterator().next() - locks.Q()) > 1e-9) {
                violations.append(String.format("  ❌ Q = %.2f mais devrait être %.2f\n",
                        qSet.iterator().next(), locks.Q()));
            }
        }

        // Cycles
        if (locks.cycles() != null) {
            if (cyclesSet.size() > 1) {
                violations.append(String.format("  ❌ CYCLES varie (%d valeurs) mais devrait être constant (%d)\n",
                        cyclesSet.size(), locks.cycles()));
                violations.append(String.format("     Valeurs trouvées: %s\n", cyclesSet));
            } else if (!cyclesSet.isEmpty() && !cyclesSet.iterator().next().equals(locks.cycles())) {
                violations.append(String.format("  ❌ CYCLES = %d mais devrait être %d\n",
                        cyclesSet.iterator().next(), locks.cycles()));
            }
        }

        // N (nombre de villes)
        if (locks.n() != null) {
            if (nSet.size() > 1) {
                violations.append(String.format("  ❌ N varie (%d valeurs) mais devrait être constant (%d)\n",
                        nSet.size(), locks.n()));
                violations.append(String.format("     Valeurs trouvées: %s\n", nSet));
            } else if (!nSet.isEmpty() && !nSet.iterator().next().equals(locks.n())) {
                violations.append(String.format("  ❌ N = %d mais devrait être %d\n",
                        nSet.iterator().next(), locks.n()));
            }
        }

        // M (nombre de fourmis)
        if (locks.m() != null) {
            if (mSet.size() > 1) {
                violations.append(String.format("  ❌ M varie (%d valeurs) mais devrait être constant (%d)\n",
                        mSet.size(), locks.m()));
                violations.append(String.format("     Valeurs trouvées: %s\n", mSet));
            } else if (!mSet.isEmpty() && !mSet.iterator().next().equals(locks.m())) {
                violations.append(String.format("  ❌ M = %d mais devrait être %d\n",
                        mSet.iterator().next(), locks.m()));
            }
        }

        // Ratio (m/n)
        if (locks.ratio() != null) {
            if (ratioSet.size() > 1) {
                // Le ratio peut varier légèrement à cause des arrondis, tolérance 1%
                double minRatio = ratioSet.stream().mapToDouble(Double::doubleValue).min().orElse(0);
                double maxRatio = ratioSet.stream().mapToDouble(Double::doubleValue).max().orElse(0);
                double tolerance = locks.ratio() * 0.01;  // 1% de tolérance

                if (Math.abs(maxRatio - minRatio) > tolerance) {
                    violations.append(String.format("  ❌ RATIO varie (%d valeurs) mais devrait être constant (%.4f)\n",
                            ratioSet.size(), locks.ratio()));
                    violations.append(String.format("     Valeurs trouvées: %s\n", ratioSet));
                }
            }
        }

        // Seed
        if (locks.seed() != null) {
            if (seedSet.size() > 1) {
                violations.append(String.format("  ❌ SEED varie (%d valeurs) mais devrait être constant (%d)\n",
                        seedSet.size(), locks.seed()));
                violations.append(String.format("     Valeurs trouvées: %s\n", seedSet));
            } else if (!seedSet.isEmpty() && !seedSet.iterator().next().equals(locks.seed())) {
                violations.append(String.format("  ❌ SEED = %d mais devrait être %d\n",
                        seedSet.iterator().next(), locks.seed()));
            }
        }

        // Vérifier que la variable censée varier varie effectivement
        int variableUnique = switch (varName) {
            case "n" -> nSet.size();
            case "m" -> mSet.size();
            case "cycles" -> cyclesSet.size();
            case "alpha" -> alphaSet.size();
            case "beta" -> betaSet.size();
            case "p" -> pSet.size();
            case "ratio" -> ratioSet.size();
            case "seed" -> seedSet.size();
            case "extreme_index" -> configs.size(); // Cas spécial
            default -> -1;
        };

        if (variableUnique == 1 && !varName.equals("extreme_index")) {
            violations.append(String.format("  ⚠️  WARNING: Variable '%s' ne varie pas (1 seule valeur)\n", varName));
        }

        // Si des violations ont été détectées, lever une exception
        if (violations.length() > 0) {
            String errorMsg = String.format(
                    "\n❌ VIOLATION DE L'ISOLATION PARAMÉTRIQUE !\n" +
                    "Série: %s\n" +
                    "Variable censée varier: %s\n" +
                    "Violations détectées:\n%s\n" +
                    "🔬 Principe scientifique: UNE SEULE variable doit varier par série.\n",
                    seriesId, varName, violations.toString()
            );
            throw new IllegalStateException(errorMsg);
        }

        // Afficher un résumé de la validation
        System.out.println("   ✅ Validation réussie:");
        System.out.printf("      Variable '%s': %d valeurs uniques\n", varName, variableUnique);
        if (locks.alpha() != null) System.out.printf("      alpha constant: %.2f ✓\n", locks.alpha());
        if (locks.beta() != null) System.out.printf("      beta constant: %.2f ✓\n", locks.beta());
        if (locks.p() != null) System.out.printf("      p constant: %.2f ✓\n", locks.p());
        if (locks.Q() != null) System.out.printf("      Q constant: %.2f ✓\n", locks.Q());
        if (locks.cycles() != null) System.out.printf("      cycles constant: %d ✓\n", locks.cycles());
        if (locks.n() != null) System.out.printf("      n constant: %d ✓\n", locks.n());
        if (locks.m() != null) System.out.printf("      m constant: %d ✓\n", locks.m());
        if (locks.ratio() != null) System.out.printf("      ratio constant: %.4f ✓\n", locks.ratio());
        if (locks.seed() != null) System.out.printf("      seed constant: %d ✓\n", locks.seed());
        System.out.println();
    }

    /**
     * Version simplifiée sans Locks explicite - utilise les constantes par défaut.
     */
    public static void assertIsolated(String seriesId, String varName, List<RunConfig> configs) {
        // Cette version sera appelée avec des locks construits dynamiquement
        // basés sur la première config de la liste
        if (configs.isEmpty()) {
            throw new IllegalArgumentException("Liste de configs vide pour série " + seriesId);
        }

        // Construire les locks automatiquement selon varName
        RunConfig first = configs.get(0);
        Locks locks = switch (varName) {
            case "n" -> Locks.ofConstants(
                    first.alpha(), first.beta(), first.p(), first.Q(),
                    first.cycles(), null, null, null, null
            );
            case "m" -> Locks.ofConstants(
                    first.alpha(), first.beta(), first.p(), first.Q(),
                    first.cycles(), first.n(), null, null, null
            );
            case "cycles" -> Locks.ofConstants(
                    first.alpha(), first.beta(), first.p(), first.Q(),
                    null, first.n(), first.m(), null, null
            );
            case "alpha" -> Locks.ofConstants(
                    null, first.beta(), first.p(), first.Q(),
                    first.cycles(), first.n(), first.m(), null, null
            );
            case "beta" -> Locks.ofConstants(
                    first.alpha(), null, first.p(), first.Q(),
                    first.cycles(), first.n(), first.m(), null, null
            );
            case "p" -> Locks.ofConstants(
                    first.alpha(), first.beta(), null, first.Q(),
                    first.cycles(), first.n(), first.m(), null, null
            );
            case "ratio" -> Locks.ofConstants(
                    first.alpha(), first.beta(), first.p(), first.Q(),
                    first.cycles(), first.n(), null, null, null
            );
            case "seed" -> Locks.ofConstants(
                    first.alpha(), first.beta(), first.p(), first.Q(),
                    first.cycles(), first.n(), first.m(), null, null
            );
            case "extreme_index" -> Locks.ofConstants(
                    first.alpha(), first.beta(), first.p(), first.Q(),
                    null, null, null, null, null
            );
            default -> throw new IllegalArgumentException("Variable inconnue: " + varName);
        };

        assertIsolated(seriesId, varName, configs, locks);
    }
}

