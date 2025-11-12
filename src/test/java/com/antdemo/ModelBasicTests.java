package com.antdemo;

import com.antdemo.model.*;
import com.antdemo.model.types.CycleStats;
import com.antdemo.model.types.TourAndLen;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ModelBasicTests : tests unitaires pour le modèle ACO.
 */
class ModelBasicTests {

    @Test
    void testDistanceMatrixProperties() {
        // Générer des coordonnées aléatoires
        Random rng = new Random(42);
        double[][] coords = TspModel.randomCoords(10, rng);
        double[][] dist = TspModel.distFrom(coords);

        int n = dist.length;

        // Vérifier la diagonale = 0
        for (int i = 0; i < n; i++) {
            assertEquals(0.0, dist[i][i], 1e-9, "La diagonale doit être 0");
        }

        // Vérifier la symétrie
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                assertEquals(dist[i][j], dist[j][i], 1e-9, "La matrice doit être symétrique");
            }
        }

        // Vérifier la positivité (hors diagonale)
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i != j) {
                    assertTrue(dist[i][j] > 0, "Les distances doivent être positives");
                }
            }
        }
    }

    @Test
    void testEtaMatrixProperties() {
        Random rng = new Random(42);
        double[][] coords = TspModel.randomCoords(10, rng);
        double[][] dist = TspModel.distFrom(coords);
        double[][] eta = TspModel.etaFrom(dist);

        int n = eta.length;

        // Vérifier la diagonale = 0
        for (int i = 0; i < n; i++) {
            assertEquals(0.0, eta[i][i], 1e-9, "La diagonale de eta doit être 0");
        }

        // Vérifier eta = 1/dist
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i != j) {
                    assertEquals(1.0 / dist[i][j], eta[i][j], 1e-9, "eta doit être l'inverse de dist");
                }
            }
        }
    }

    @Test
    void testProbabilisticTourIsValid() {
        Random rng = new Random(42);
        int n = 20;
        double[][] coords = TspModel.randomCoords(n, rng);
        double[][] dist = TspModel.distFrom(coords);
        double[][] eta = TspModel.etaFrom(dist);

        // Initialiser tau à 1.0
        double[][] tau = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i != j) {
                    tau[i][j] = 1.0;
                }
            }
        }

        // Construire un tour
        List<Integer> tour = Ant.buildProbabilisticTour(0, tau, eta, 1.0, 2.0, rng);

        // Vérifier la taille
        assertEquals(n, tour.size(), "Le tour doit contenir toutes les villes");

        // Vérifier que chaque ville est visitée exactement une fois
        Set<Integer> visited = new HashSet<>(tour);
        assertEquals(n, visited.size(), "Chaque ville doit être visitée exactement une fois");

        // Vérifier que toutes les villes de 0 à n-1 sont présentes
        for (int i = 0; i < n; i++) {
            assertTrue(visited.contains(i), "La ville " + i + " doit être visitée");
        }
    }

    @Test
    void testTourLength() {
        // Tour simple : 0 -> 1 -> 2 -> 0
        double[][] coords = {
                {0.0, 0.0},
                {1.0, 0.0},
                {1.0, 1.0}
        };

        double[][] dist = TspModel.distFrom(coords);
        int[] tour = {0, 1, 2};

        // 0->1: distance = 1.0
        // 1->2: distance = sqrt((1-1)^2 + (1-0)^2) = 1.0
        // 2->0: distance = sqrt((1-0)^2 + (1-0)^2) = sqrt(2)
        double expectedLength = 1.0 + 1.0 + Math.sqrt(2.0);  // 0->1 + 1->2 + 2->0
        double actualLength = TspModel.tourLength(tour, dist);

        assertEquals(expectedLength, actualLength, 1e-9, "La longueur du tour est incorrecte");
    }

    @Test
    void testAcoEngineCycleUpdates() {
        Random rng = new Random(42);
        int n = 15;
        double[][] coords = TspModel.randomCoords(n, rng);

        AcoEngine engine = new AcoEngine(coords, 1.0, 2.0, 0.5, 100.0, 10, rng);

        // Exécuter un cycle
        CycleStats stats = engine.runCycle();

        // Vérifier les statistiques
        assertEquals(1, stats.cycle(), "Le premier cycle doit être 1");
        assertTrue(Double.isFinite(stats.bestLenCycle()), "bestLenCycle doit être fini");
        assertTrue(Double.isFinite(stats.meanLenCycle()), "meanLenCycle doit être fini");
        assertTrue(Double.isFinite(stats.bestLenGlobal()), "bestLenGlobal doit être fini");
        assertTrue(stats.bestLenGlobal() > 0, "bestLenGlobal doit être positif");

        // Vérifier que tau est symétrique
        double[][] tau = engine.getTau();
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                assertEquals(tau[i][j], tau[j][i], 1e-9, "Tau doit être symétrique");
            }
        }

        // Vérifier que tau est non-négatif
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                assertTrue(tau[i][j] >= 0, "Tau doit être non-négatif");
            }
        }
    }

    @Test
    void testAcoEngineConvergence() {
        Random rng = new Random(42);
        int n = 10;
        double[][] coords = TspModel.randomCoords(n, rng);

        AcoEngine engine = new AcoEngine(coords, 1.0, 2.0, 0.5, 100.0, 20, rng);

        double previousBest = Double.POSITIVE_INFINITY;

        // Exécuter plusieurs cycles et vérifier que le meilleur global ne se dégrade pas
        for (int i = 0; i < 50; i++) {
            CycleStats stats = engine.runCycle();

            assertTrue(stats.bestLenGlobal() <= previousBest,
                    "Le meilleur global ne doit jamais se dégrader");

            previousBest = stats.bestLenGlobal();
        }

        // Vérifier qu'on a trouvé un tour valide
        assertNotNull(engine.getBestTourGlobal(), "Un meilleur tour doit être trouvé");
        assertEquals(n, engine.getBestTourGlobal().length, "Le meilleur tour doit contenir toutes les villes");
    }

    @Test
    void testNearestNeighborProducesValidTour() {
        Random rng = new Random(42);
        int n = 15;
        double[][] coords = TspModel.randomCoords(n, rng);
        double[][] dist = TspModel.distFrom(coords);

        TourAndLen result = BaselineNearestNeighbor.compute(dist, 0);

        // Vérifier la taille
        assertEquals(n, result.tour().length, "Le tour doit contenir toutes les villes");

        // Vérifier que chaque ville est visitée exactement une fois
        Set<Integer> visited = new HashSet<>();
        for (int city : result.tour()) {
            visited.add(city);
        }
        assertEquals(n, visited.size(), "Chaque ville doit être visitée exactement une fois");

        // Vérifier la longueur
        double calculatedLength = TspModel.tourLength(result.tour(), dist);
        assertEquals(calculatedLength, result.length(), 1e-9, "La longueur calculée doit correspondre");
    }

    @Test
    void testReproducibility() {
        // Deux runs avec le même seed doivent produire les mêmes résultats
        long seed = 123456L;

        Random rng1 = new Random(seed);
        double[][] coords1 = TspModel.randomCoords(20, rng1);
        AcoEngine engine1 = new AcoEngine(coords1, 1.0, 2.0, 0.5, 100.0, 15, rng1);

        Random rng2 = new Random(seed);
        double[][] coords2 = TspModel.randomCoords(20, rng2);
        AcoEngine engine2 = new AcoEngine(coords2, 1.0, 2.0, 0.5, 100.0, 15, rng2);

        // Exécuter le même nombre de cycles
        for (int i = 0; i < 10; i++) {
            CycleStats stats1 = engine1.runCycle();
            CycleStats stats2 = engine2.runCycle();

            assertEquals(stats1.bestLenGlobal(), stats2.bestLenGlobal(), 1e-9,
                    "Les résultats doivent être identiques avec le même seed");
        }
    }
}

