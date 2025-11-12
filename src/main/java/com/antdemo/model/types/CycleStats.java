package com.antdemo.model.types;

/**
 * CycleStats : statistiques d'un cycle ACO.
 */
public record CycleStats(
        int cycle,
        double bestLenCycle,
        double meanLenCycle,
        double bestLenGlobal
) {}


