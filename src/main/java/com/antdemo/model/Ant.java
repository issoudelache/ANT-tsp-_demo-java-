package com.antdemo.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Ant : construit un tour probabiliste basé sur les phéromones (tau) et la visibilité (eta).
 */
public class Ant {

    /**
     * Construit un tour probabiliste pour une fourmi.
     * @param start ville de départ
     * @param tau matrice de phéromones
     * @param eta matrice de visibilité (1/distance)
     * @param alpha exposant des phéromones
     * @param beta exposant de la visibilité
     * @param rng générateur aléatoire
     * @return liste des villes visitées (tour fermé, retour implicite au départ)
     */
    public static List<Integer> buildProbabilisticTour(
            int start,
            double[][] tau,
            double[][] eta,
            double alpha,
            double beta,
            Random rng) {

        int n = tau.length;
        List<Integer> tour = new ArrayList<>();
        boolean[] visited = new boolean[n];

        int current = start;
        tour.add(current);
        visited[current] = true;

        for (int step = 1; step < n; step++) {
            int next = selectNextCity(current, visited, tau, eta, alpha, beta, rng);
            tour.add(next);
            visited[next] = true;
            current = next;
        }

        return tour;
    }

    /**
     * Sélectionne la prochaine ville selon la règle de transition probabiliste.
     */
    private static int selectNextCity(
            int current,
            boolean[] visited,
            double[][] tau,
            double[][] eta,
            double alpha,
            double beta,
            Random rng) {

        int n = tau.length;
        double[] probabilities = new double[n];
        double sum = 0.0;

        // Calcul des probabilités pour chaque ville non visitée
        for (int j = 0; j < n; j++) {
            if (!visited[j]) {
                double tauVal = Math.pow(tau[current][j], alpha);
                double etaVal = Math.pow(eta[current][j], beta);
                probabilities[j] = tauVal * etaVal;
                sum += probabilities[j];
            }
        }

        // Si toutes les probabilités sont nulles, sélection uniforme
        if (sum == 0.0) {
            List<Integer> candidates = new ArrayList<>();
            for (int j = 0; j < n; j++) {
                if (!visited[j]) {
                    candidates.add(j);
                }
            }
            return candidates.get(rng.nextInt(candidates.size()));
        }

        // Roulette wheel selection (cumsum)
        double[] cumsum = new double[n];
        double cumulative = 0.0;
        for (int j = 0; j < n; j++) {
            if (!visited[j]) {
                cumulative += probabilities[j] / sum;
            }
            cumsum[j] = cumulative;
        }

        double r = rng.nextDouble();
        for (int j = 0; j < n; j++) {
            if (!visited[j] && r <= cumsum[j]) {
                return j;
            }
        }

        // Fallback (ne devrait jamais arriver)
        for (int j = 0; j < n; j++) {
            if (!visited[j]) {
                return j;
            }
        }

        throw new IllegalStateException("Aucune ville disponible");
    }
}

