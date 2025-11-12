package com.antdemo.model;

import com.antdemo.model.types.CycleStats;

import java.util.List;
import java.util.Random;

/**
 * AcoEngine : moteur ACO avec gestion de l'état (tau, meilleurs tours, etc.).
 */
public class AcoEngine {

    private final double[][] coords;
    private final double[][] dist;
    private final double[][] eta;
    private final double[][] tau;

    private final int n;
    private final double alpha;
    private final double beta;
    private final double p;  // persistance
    private final double Q;
    private final int m;     // nombre de fourmis

    private int[] bestTourGlobal;
    private double bestLenGlobal;

    private final Random rng;
    private int currentCycle;

    /**
     * Constructeur du moteur ACO.
     */
    public AcoEngine(
            double[][] coords,
            double alpha,
            double beta,
            double p,
            double Q,
            int m,
            Random rng) {

        this.coords = coords;
        this.n = coords.length;
        this.alpha = alpha;
        this.beta = beta;
        this.p = p;
        this.Q = Q;
        this.m = m;
        this.rng = rng;

        this.dist = TspModel.distFrom(coords);
        this.eta = TspModel.etaFrom(dist);

        // Initialisation de tau à 1.0 partout (sauf diagonale = 0)
        this.tau = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i != j) {
                    tau[i][j] = 1.0;
                }
            }
        }

        this.bestLenGlobal = Double.POSITIVE_INFINITY;
        this.currentCycle = 0;
    }

    /**
     * Exécute un cycle ACO complet.
     * @return statistiques du cycle
     */
    public CycleStats runCycle() {
        currentCycle++;

        // 1. Construire les tours de toutes les fourmis
        int[][] tours = new int[m][];
        double[] lengths = new double[m];

        double sumLengths = 0.0;
        double bestLenCycle = Double.POSITIVE_INFINITY;
        int bestIdxCycle = -1;

        for (int k = 0; k < m; k++) {
            int startCity = k % n;
            List<Integer> tourList = Ant.buildProbabilisticTour(startCity, tau, eta, alpha, beta, rng);

            tours[k] = tourList.stream().mapToInt(Integer::intValue).toArray();
            lengths[k] = TspModel.tourLength(tours[k], dist);

            sumLengths += lengths[k];

            if (lengths[k] < bestLenCycle) {
                bestLenCycle = lengths[k];
                bestIdxCycle = k;
            }
        }

        double meanLenCycle = sumLengths / m;

        // 2. Mettre à jour le meilleur tour global
        if (bestLenCycle < bestLenGlobal) {
            bestLenGlobal = bestLenCycle;
            bestTourGlobal = tours[bestIdxCycle].clone();
        }

        // 3. Évaporation des phéromones
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                tau[i][j] *= p;
            }
        }

        // 4. Dépôt de phéromones (Ant-Cycle)
        for (int k = 0; k < m; k++) {
            double deposit = Q / lengths[k];
            int[] tour = tours[k];

            for (int i = 0; i < tour.length; i++) {
                int from = tour[i];
                int to = tour[(i + 1) % tour.length];
                tau[from][to] += deposit;
                tau[to][from] += deposit;  // symétrique
            }
        }

        return new CycleStats(currentCycle, bestLenCycle, meanLenCycle, bestLenGlobal);
    }

    // Getters

    public double[][] getCoords() {
        return coords;
    }

    public double[][] getDist() {
        return dist;
    }

    public double[][] getTau() {
        return tau;
    }

    public int[] getBestTourGlobal() {
        return bestTourGlobal;
    }

    public double getBestLenGlobal() {
        return bestLenGlobal;
    }

    public int getCurrentCycle() {
        return currentCycle;
    }

    public int getN() {
        return n;
    }
}

