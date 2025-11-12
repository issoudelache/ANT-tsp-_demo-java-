package com.antdemo.controller;

import com.antdemo.model.AcoEngine;
import com.antdemo.model.TspModel;
import com.antdemo.model.types.CycleStats;
import javafx.concurrent.Task;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

/**
 * UiController : coordonne le modèle et la vue JavaFX.
 */
public class UiController {

    private AcoEngine engine;
    private double[][] coords;
    private Random rng;

    /**
     * Initialise un nouveau problème TSP.
     */
    public void initialize(int n, int m, double alpha, double beta, double p, double Q, long seed) {
        rng = new Random(seed);
        coords = TspModel.randomCoords(n, rng);
        engine = new AcoEngine(coords, alpha, beta, p, Q, m, rng);
    }

    /**
     * Exécute un seul cycle ACO (tâche de fond).
     */
    public Task<CycleStats> runOneCycleTask() {
        return new Task<>() {
            @Override
            protected CycleStats call() {
                if (engine == null) {
                    throw new IllegalStateException("Le moteur n'est pas initialisé");
                }
                return engine.runCycle();
            }
        };
    }

    /**
     * Exécute N cycles ACO (tâche de fond avec progression).
     */
    public Task<List<CycleStats>> runMultipleCyclesTask(int numCycles, Consumer<CycleStats> progressCallback) {
        return new Task<>() {
            @Override
            protected List<CycleStats> call() {
                if (engine == null) {
                    throw new IllegalStateException("Le moteur n'est pas initialisé");
                }

                List<CycleStats> allStats = new ArrayList<>();

                for (int i = 0; i < numCycles; i++) {
                    CycleStats stats = engine.runCycle();
                    allStats.add(stats);

                    // Mise à jour de la progression
                    updateProgress(i + 1, numCycles);
                    updateMessage(String.format("Cycle %d/%d - Best: %.4f",
                            i + 1, numCycles, stats.bestLenGlobal()));

                    // Callback pour mise à jour en temps réel
                    if (progressCallback != null) {
                        javafx.application.Platform.runLater(() -> progressCallback.accept(stats));
                    }
                }

                return allStats;
            }
        };
    }

    /**
     * Retourne le moteur ACO actuel.
     */
    public AcoEngine getEngine() {
        return engine;
    }

    /**
     * Retourne les coordonnées actuelles.
     */
    public double[][] getCoords() {
        return coords;
    }
}

