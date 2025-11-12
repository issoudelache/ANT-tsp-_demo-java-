package com.antdemo.view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

/**
 * App : Application JavaFX principale avec 2 onglets.
 */
public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("🐜 ACO TSP Solver - Ant Colony Optimization");

        // Créer les onglets
        TabPane tabPane = new TabPane();

        Tab simulationTab = new Tab("🎨 Simulation ACO");
        simulationTab.setClosable(false);
        AnimatedSimulationView simulationView = new AnimatedSimulationView();
        simulationTab.setContent(simulationView.getRoot());

        Tab benchmarksTab = new Tab("📊 Benchmarks");
        benchmarksTab.setClosable(false);
        BenchmarksView benchmarksView = new BenchmarksView();
        benchmarksTab.setContent(benchmarksView.getRoot());

        tabPane.getTabs().addAll(simulationTab, benchmarksTab);

        Scene scene = new Scene(tabPane, 1100, 700);

        // Appliquer le CSS moderne
        try {
            scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        } catch (Exception e) {
            System.err.println("CSS non trouvé : " + e.getMessage());
        }

        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(650);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

