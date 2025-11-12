package com.antdemo.model;

import java.util.Random;

/**
 * TspModel : génère les coordonnées aléatoires, calcule la matrice de distances et eta (1/d).
 */
public class TspModel {

    /**
     * Génère n villes avec des coordonnées aléatoires dans [0, 1) × [0, 1).
     * @param n nombre de villes
     * @param rng générateur aléatoire
     * @return matrice n×2 de coordonnées [x, y]
     */
    public static double[][] randomCoords(int n, Random rng) {
        double[][] coords = new double[n][2];
        for (int i = 0; i < n; i++) {
            coords[i][0] = rng.nextDouble();
            coords[i][1] = rng.nextDouble();
        }
        return coords;
    }

    /**
     * Calcule la matrice de distances euclidiennes à partir des coordonnées.
     * @param coords matrice n×2 de coordonnées
     * @return matrice n×n de distances (diag=0, symétrique)
     */
    public static double[][] distFrom(double[][] coords) {
        int n = coords.length;
        double[][] dist = new double[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                double dx = coords[i][0] - coords[j][0];
                double dy = coords[i][1] - coords[j][1];
                double d = Math.sqrt(dx * dx + dy * dy);
                dist[i][j] = d;
                dist[j][i] = d;
            }
        }
        return dist;
    }

    /**
     * Calcule la matrice eta = 1/d (visibilité heuristique).
     * @param dist matrice de distances
     * @return matrice n×n avec eta[i][j] = 1/dist[i][j] (diag=0)
     */
    public static double[][] etaFrom(double[][] dist) {
        int n = dist.length;
        double[][] eta = new double[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i != j && dist[i][j] > 0) {
                    eta[i][j] = 1.0 / dist[i][j];
                } else {
                    eta[i][j] = 0.0;
                }
            }
        }
        return eta;
    }

    /**
     * Calcule la longueur totale d'un tour.
     * @param tour liste des villes visitées (tour fermé, retour implicite au départ)
     * @param dist matrice de distances
     * @return longueur totale du tour
     */
    public static double tourLength(int[] tour, double[][] dist) {
        double len = 0.0;
        for (int i = 0; i < tour.length - 1; i++) {
            len += dist[tour[i]][tour[i + 1]];
        }
        // Retour à la ville de départ
        len += dist[tour[tour.length - 1]][tour[0]];
        return len;
    }
}

