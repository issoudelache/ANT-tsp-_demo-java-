package com.antdemo.model.types;

/**
 * RunConfig : configuration d'un run ACO.
 */
public record RunConfig(
        int n,          // nombre de villes
        int m,          // nombre de fourmis
        int cycles,     // nombre de cycles
        double alpha,   // exposant phéromone
        double beta,    // exposant visibilité
        double p,       // persistance (évaporation = 1-p)
        double Q,       // constante de dépôt
        long seed       // seed pour reproductibilité
) {}


