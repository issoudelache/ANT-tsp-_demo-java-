package com.antdemo.model;

import com.antdemo.model.types.TourAndLen;

/**
 * BaselineNearestNeighbor : algorithme glouton du plus proche voisin.
 */
public class BaselineNearestNeighbor {

    /**
     * Calcule un tour avec l'heuristique du plus proche voisin.
     * @param dist matrice de distances
     * @param startCity ville de départ
     * @return tour et sa longueur
     */
    public static TourAndLen compute(double[][] dist, int startCity) {
        int n = dist.length;
        int[] tour = new int[n];
        boolean[] visited = new boolean[n];

        int current = startCity;
        tour[0] = current;
        visited[current] = true;

        for (int step = 1; step < n; step++) {
            int nearest = -1;
            double minDist = Double.POSITIVE_INFINITY;

            for (int j = 0; j < n; j++) {
                if (!visited[j] && dist[current][j] < minDist) {
                    minDist = dist[current][j];
                    nearest = j;
                }
            }

            tour[step] = nearest;
            visited[nearest] = true;
            current = nearest;
        }

        double length = TspModel.tourLength(tour, dist);
        return new TourAndLen(tour, length);
    }
}

